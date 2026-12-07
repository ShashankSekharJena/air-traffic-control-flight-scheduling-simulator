import java.util.List;

/**
 * Console-based test suite for verifying FlightManager functionality.
 */
public class FlightManagerTest {

    private static int passedCount = 0;

    public static void main(String[] args) {
        System.out.println("Running FlightManagerTest...\n");

        testDisplayEmptyList();
        testSuccessfulRegistrationAndTotalCount();
        testDuplicateFlightRejection();
        testCaseInsensitiveSearch();
        testSearchNonexistentFlight();
        testUpdateFlightStatus();
        testInvalidStatusHandling();
        testProtectionAgainstExternalModification();

        System.out.println("\nAll " + passedCount + " FlightManager test cases passed!");
    }

    private static void testDisplayEmptyList() {
        FlightManager manager = new FlightManager();
        assertTrue(manager.getTotalFlights() == 0, "Initial total flights should be 0");
        System.out.println("[Test 1] Displaying empty flight list:");
        manager.displayAllFlights();
        passedCount++;
    }

    private static void testSuccessfulRegistrationAndTotalCount() {
        FlightManager manager = new FlightManager();
        Flight f1 = new Flight("AI101", "Air India", "Delhi", "Mumbai", "LANDING");
        Flight f2 = new Flight("EK202", "Emirates", "Dubai", "Bengaluru", "TAKEOFF");

        assertTrue(manager.registerFlight(f1), "First flight registration should succeed");
        assertTrue(manager.registerFlight(f2), "Second flight registration should succeed");
        assertTrue(manager.getTotalFlights() == 2, "Total flights should be 2");

        System.out.println("\n[Test 2] Displaying 2 registered flights:");
        manager.displayAllFlights();
        passedCount++;
    }

    private static void testDuplicateFlightRejection() {
        FlightManager manager = new FlightManager();
        Flight f1 = new Flight("6E505", "IndiGo", "Chennai", "Hyderabad", "LANDING");
        Flight duplicateExact = new Flight("6E505", "IndiGo", "Pune", "Goa", "TAKEOFF");
        Flight duplicateLower = new Flight("6e505", "IndiGo", "Pune", "Goa", "TAKEOFF");

        assertTrue(manager.registerFlight(f1), "Initial registration should succeed");
        assertTrue(!manager.registerFlight(duplicateExact), "Exact duplicate ID should be rejected");
        assertTrue(!manager.registerFlight(duplicateLower), "Case-insensitive duplicate ID should be rejected");
        assertTrue(manager.getTotalFlights() == 1, "Total flights should remain 1 after duplicate rejections");
        passedCount++;
    }

    private static void testCaseInsensitiveSearch() {
        FlightManager manager = new FlightManager();
        Flight f1 = new Flight("AI101", "Air India", "Delhi", "Mumbai", "LANDING");
        manager.registerFlight(f1);

        Flight foundLower = manager.searchFlight("ai101");
        Flight foundMixed = manager.searchFlight("  aI101 ");

        assertTrue(foundLower == f1, "Search should return the exact same Flight object reference");
        assertTrue(foundMixed == f1, "Search should trim whitespace and ignore case");
        passedCount++;
    }

    private static void testSearchNonexistentFlight() {
        FlightManager manager = new FlightManager();
        manager.registerFlight(new Flight("AI101", "Air India", "Delhi", "Mumbai", "LANDING"));

        assertTrue(manager.searchFlight("XX999") == null, "Nonexistent flight should return null");
        assertTrue(manager.searchFlight("   ") == null, "Blank search ID should return null");
        assertTrue(manager.searchFlight(null) == null, "Null search ID should return null");
        passedCount++;
    }

    private static void testUpdateFlightStatus() {
        FlightManager manager = new FlightManager();
        Flight f1 = new Flight("UK811", "Vistara", "Delhi", "Pune", "TAKEOFF");
        manager.registerFlight(f1);

        boolean updated = manager.updateFlightStatus("uk811", "waiting_takeoff");
        assertTrue(updated, "Updating existing flight status should return true");
        assertTrue("WAITING_TAKEOFF".equals(f1.getFlightStatus()),
                "Flight status should be updated to WAITING_TAKEOFF");

        boolean missingUpdated = manager.updateFlightStatus("NOPE1", "LANDED");
        assertTrue(!missingUpdated, "Updating nonexistent flight should return false");
        passedCount++;
    }

    private static void testInvalidStatusHandling() {
        FlightManager manager = new FlightManager();
        Flight f1 = new Flight("SG401", "SpiceJet", "Jaipur", "Mumbai", "LANDING");
        manager.registerFlight(f1);

        boolean threwBlank = false;
        try {
            manager.updateFlightStatus("SG401", "   ");
        } catch (IllegalArgumentException e) {
            threwBlank = true;
        }
        assertTrue(threwBlank, "Blank status should throw IllegalArgumentException");

        boolean threwNull = false;
        try {
            manager.updateFlightStatus("SG401", null);
        } catch (IllegalArgumentException e) {
            threwNull = true;
        }
        assertTrue(threwNull, "Null status should throw IllegalArgumentException");
        assertTrue("REGISTERED".equals(f1.getFlightStatus()),
                "Status should remain unchanged after failed update");
        passedCount++;
    }

    private static void testProtectionAgainstExternalModification() {
        FlightManager manager = new FlightManager();
        Flight f1 = new Flight("AI101", "Air India", "Delhi", "Mumbai", "LANDING");
        manager.registerFlight(f1);

        List<Flight> readOnlyList = manager.getAllFlights();
        assertTrue(readOnlyList.size() == 1, "Read-only view should contain 1 flight");

        boolean threwOnAdd = false;
        try {
            readOnlyList.add(new Flight("EK202", "Emirates", "Dubai", "Delhi", "LANDING"));
        } catch (UnsupportedOperationException e) {
            threwOnAdd = true;
        }
        assertTrue(threwOnAdd, "External add() on getAllFlights() must throw UnsupportedOperationException");

        boolean threwOnClear = false;
        try {
            readOnlyList.clear();
        } catch (UnsupportedOperationException e) {
            threwOnClear = true;
        }
        assertTrue(threwOnClear, "External clear() on getAllFlights() must throw UnsupportedOperationException");
        assertTrue(manager.getTotalFlights() == 1, "Internal LinkedList size must remain 1");
        passedCount++;
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("Test failed: " + message);
        }
    }
}
