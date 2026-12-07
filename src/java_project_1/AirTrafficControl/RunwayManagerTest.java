/**
 * Independent console test suite for verifying Runway and RunwayManager behaviour.
 */
public class RunwayManagerTest {

    private static int passedCount = 0;

    public static void main(String[] args) {
        System.out.println("Running RunwayManagerTest...\n");

        testAllThreeRunwaysInitiallyAvailable();
        testFirstFlightAllocatedToRwy01();
        testSecondFlightAllocatedToRwy02();
        testThirdFlightAllocatedToRwy03();
        testFourthFlightRejectedWhenFull();
        testReleaseRunwayMakesItAvailableAgain();
        testInvalidRunwayIdHandling();
        testNullFlightRejection();
        testDuplicateFlightAllocationPrevention();
        testOriginalFlightReferencePreserved();

        System.out.println("\nAll " + passedCount + " RunwayManagerTest cases passed!");
    }

    private static void testAllThreeRunwaysInitiallyAvailable() {
        RunwayManager manager = new RunwayManager();

        assertTrue(manager.getTotalRunways() == 3, "Total runways should be 3");
        assertTrue(manager.getAvailableRunways() == 3, "All 3 runways should initially be available");
        assertTrue(manager.getRunwayById("RWY-01").isAvailable(), "RWY-01 should be available");
        assertTrue(manager.getRunwayById("RWY-02").isAvailable(), "RWY-02 should be available");
        assertTrue(manager.getRunwayById("RWY-03").isAvailable(), "RWY-03 should be available");

        System.out.println("[Test 1] Initial runway status:");
        manager.displayRunwayStatus();
        passedCount++;
    }

    private static void testFirstFlightAllocatedToRwy01() {
        RunwayManager manager = new RunwayManager();
        Flight f1 = new Flight("AI101", "Air India", "Delhi", "Mumbai", "LANDING");

        assertTrue(manager.allocateRunway(f1), "First allocation should succeed");
        assertTrue(!manager.getRunwayById("RWY-01").isAvailable(), "RWY-01 should now be occupied");
        assertTrue(manager.getRunwayById("RWY-01").getAssignedFlight() == f1,
                "RWY-01 must hold f1");
        assertTrue(manager.getAvailableRunways() == 2, "Available runways should now be 2");
        passedCount++;
    }

    private static void testSecondFlightAllocatedToRwy02() {
        RunwayManager manager = new RunwayManager();
        Flight f1 = new Flight("AI101", "Air India", "Delhi", "Mumbai", "LANDING");
        Flight f2 = new Flight("EK202", "Emirates", "Mumbai", "Dubai", "TAKEOFF");

        manager.allocateRunway(f1);
        assertTrue(manager.allocateRunway(f2), "Second allocation should succeed");
        assertTrue(!manager.getRunwayById("RWY-02").isAvailable(), "RWY-02 should now be occupied");
        assertTrue(manager.getRunwayById("RWY-02").getAssignedFlight() == f2,
                "RWY-02 must hold f2");
        assertTrue(manager.getAvailableRunways() == 1, "Available runways should now be 1");
        passedCount++;
    }

    private static void testThirdFlightAllocatedToRwy03() {
        RunwayManager manager = new RunwayManager();
        Flight f1 = new Flight("AI101", "Air India", "Delhi", "Mumbai", "LANDING");
        Flight f2 = new Flight("EK202", "Emirates", "Mumbai", "Dubai", "TAKEOFF");
        Flight f3 = new Flight("6E303", "IndiGo", "Kolkata", "Mumbai", "LANDING");

        manager.allocateRunway(f1);
        manager.allocateRunway(f2);
        assertTrue(manager.allocateRunway(f3), "Third allocation should succeed");
        assertTrue(!manager.getRunwayById("RWY-03").isAvailable(), "RWY-03 should now be occupied");
        assertTrue(manager.getRunwayById("RWY-03").getAssignedFlight() == f3,
                "RWY-03 must hold f3");
        assertTrue(manager.getAvailableRunways() == 0, "Available runways should now be 0");
        assertTrue(manager.findAvailableRunway() == null, "findAvailableRunway should return null when full");

        System.out.println("\n[Test 4] All runways occupied:");
        manager.displayRunwayStatus();
        passedCount++;
    }

    private static void testFourthFlightRejectedWhenFull() {
        RunwayManager manager = new RunwayManager();
        manager.allocateRunway(new Flight("AI101", "Air India", "Delhi", "Mumbai", "LANDING"));
        manager.allocateRunway(new Flight("EK202", "Emirates", "Mumbai", "Dubai", "TAKEOFF"));
        manager.allocateRunway(new Flight("6E303", "IndiGo", "Kolkata", "Mumbai", "LANDING"));

        Flight f4 = new Flight("UK404", "Vistara", "Pune", "Mumbai", "LANDING");
        assertTrue(!manager.allocateRunway(f4), "Fourth flight must be rejected when all runways are occupied");
        assertTrue(manager.getAvailableRunways() == 0, "Available runways must remain 0");
        passedCount++;
    }

    private static void testReleaseRunwayMakesItAvailableAgain() {
        RunwayManager manager = new RunwayManager();
        Flight f1 = new Flight("AI101", "Air India", "Delhi", "Mumbai", "LANDING");
        Flight f2 = new Flight("EK202", "Emirates", "Mumbai", "Dubai", "TAKEOFF");
        Flight f3 = new Flight("6E303", "IndiGo", "Kolkata", "Mumbai", "LANDING");
        Flight f4 = new Flight("UK404", "Vistara", "Pune", "Mumbai", "LANDING");

        manager.allocateRunway(f1);
        manager.allocateRunway(f2);
        manager.allocateRunway(f3);

        // Release RWY-02 (case-insensitive check)
        assertTrue(manager.releaseRunway("rwy-02"), "Releasing occupied RWY-02 should return true");
        assertTrue(manager.getRunwayById("RWY-02").isAvailable(), "RWY-02 should be available after release");
        assertTrue(manager.getRunwayById("RWY-02").getAssignedFlight() == null,
                "Released runway should have null assignedFlight");
        assertTrue(manager.getAvailableRunways() == 1, "Available runways should increase to 1");

        // Releasing an already available runway should return false
        assertTrue(!manager.releaseRunway("RWY-02"),
                "Releasing an already available runway should return false");

        // Now f4 can be allocated to RWY-02
        assertTrue(manager.allocateRunway(f4), "f4 should now be allocated to the newly freed RWY-02");
        assertTrue(manager.getRunwayById("RWY-02").getAssignedFlight() == f4,
                "RWY-02 should now hold f4");

        System.out.println("\n[Test 6] After releasing RWY-02 and allocating UK404:");
        manager.displayRunwayStatus();
        passedCount++;
    }

    private static void testInvalidRunwayIdHandling() {
        RunwayManager manager = new RunwayManager();

        assertTrue(manager.getRunwayById("RWY-99") == null, "Nonexistent runway ID should return null");
        assertTrue(manager.getRunwayById("   ") == null, "Blank runway ID should return null");
        assertTrue(manager.getRunwayById(null) == null, "Null runway ID should return null");

        assertTrue(!manager.releaseRunway("RWY-99"), "Releasing nonexistent runway should return false");
        assertTrue(!manager.releaseRunway(""), "Releasing blank runway ID should return false");
        assertTrue(!manager.releaseRunway(null), "Releasing null runway ID should return false");
        passedCount++;
    }

    private static void testNullFlightRejection() {
        RunwayManager manager = new RunwayManager();

        boolean threwManager = false;
        try {
            manager.allocateRunway(null);
        } catch (IllegalArgumentException e) {
            threwManager = true;
        }
        assertTrue(threwManager, "RunwayManager.allocateRunway(null) must throw IllegalArgumentException");

        Runway singleRunway = new Runway("RWY-01");
        boolean threwRunway = false;
        try {
            singleRunway.assignFlight(null);
        } catch (IllegalArgumentException e) {
            threwRunway = true;
        }
        assertTrue(threwRunway, "Runway.assignFlight(null) must throw IllegalArgumentException");
        assertTrue(manager.getAvailableRunways() == 3, "Available runways must remain 3");
        passedCount++;
    }

    private static void testDuplicateFlightAllocationPrevention() {
        RunwayManager manager = new RunwayManager();
        Flight f1 = new Flight("AI101", "Air India", "Delhi", "Mumbai", "LANDING");
        Flight duplicateIdFlight = new Flight("ai101", "Air India", "Delhi", "Mumbai", "LANDING");

        assertTrue(manager.allocateRunway(f1), "First allocation of AI101 should succeed");
        assertTrue(!manager.allocateRunway(f1), "Same Flight object cannot occupy a second runway");
        assertTrue(!manager.allocateRunway(duplicateIdFlight),
                "Flight with duplicate ID cannot occupy a second runway");
        assertTrue(manager.getAvailableRunways() == 2, "Only 1 runway should be occupied");
        passedCount++;
    }

    private static void testOriginalFlightReferencePreserved() {
        RunwayManager manager = new RunwayManager();
        Flight original = new Flight("SG707", "SpiceJet", "Goa", "Mumbai", "LANDING");

        assertTrue(manager.allocateRunway(original), "Allocation should succeed");
        Flight assigned = manager.getRunwayById("RWY-01").getAssignedFlight();

        assertTrue(assigned == original,
                "Runway must store the exact original Flight object reference (==)");
        passedCount++;
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("Test failed: " + message);
        }
    }
}
