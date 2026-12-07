/**
 * Console-based test suite for verifying EmergencyQueue PriorityQueue ordering,
 * FIFO tie-breaking, validation rules, and Flight reference preservation.
 */
public class EmergencyQueueTest {

    private static int passedCount = 0;

    public static void main(String[] args) {
        System.out.println("Running EmergencyQueueTest...\n");

        testEmptyQueueBehaviour();
        testHigherPriorityProcessedFirst();
        testEqualPriorityFollowsInsertionOrder();
        testTakeoffFlightRejected();
        testNormalLandingPriorityZeroRejected();
        testNullRequestRejected();
        testDuplicateRequestRejected();
        testOriginalFlightReferencePreserved();

        System.out.println("\nAll " + passedCount + " EmergencyQueueTest cases passed!");
    }

    private static void testEmptyQueueBehaviour() {
        EmergencyQueue emergencyQueue = new EmergencyQueue();

        assertTrue(emergencyQueue.isEmpty(), "New emergency queue should be empty");
        assertTrue(emergencyQueue.getQueueSize() == 0, "New emergency queue size should be 0");
        assertTrue(emergencyQueue.processNextEmergency() == null,
                "Processing empty emergency queue should return null");

        System.out.println("[Test 1] Empty emergency queue display:");
        emergencyQueue.displayEmergencyQueue();
        passedCount++;
    }

    private static void testHigherPriorityProcessedFirst() {
        EmergencyQueue emergencyQueue = new EmergencyQueue();

        Flight low = new Flight("AI101", "Air India", "Delhi", "Mumbai", "LANDING", 1, "REGISTERED");
        Flight high = new Flight("EK202", "Emirates", "Dubai", "Mumbai", "LANDING", 10, "REGISTERED");
        Flight medium = new Flight("6E303", "IndiGo", "Kolkata", "Mumbai", "LANDING", 5, "REGISTERED");

        assertTrue(emergencyQueue.addEmergency(low), "Adding priority 1 should succeed");
        assertTrue(emergencyQueue.addEmergency(high), "Adding priority 10 should succeed");
        assertTrue(emergencyQueue.addEmergency(medium), "Adding priority 5 should succeed");

        assertTrue(emergencyQueue.getQueueSize() == 3, "Emergency queue size should be 3");

        System.out.println("\n[Test 2] Emergency queue sorted by priority:");
        emergencyQueue.displayEmergencyQueue();

        assertTrue(emergencyQueue.processNextEmergency() == high, "Priority 10 must be processed first");
        assertTrue(emergencyQueue.processNextEmergency() == medium, "Priority 5 must be processed second");
        assertTrue(emergencyQueue.processNextEmergency() == low, "Priority 1 must be processed third");
        assertTrue(emergencyQueue.isEmpty(), "Queue should be empty after processing all");
        passedCount++;
    }

    private static void testEqualPriorityFollowsInsertionOrder() {
        EmergencyQueue emergencyQueue = new EmergencyQueue();

        Flight first = new Flight("AI111", "Air India", "Pune", "Mumbai", "LANDING", 7, "REGISTERED");
        Flight second = new Flight("UK222", "Vistara", "Goa", "Mumbai", "LANDING", 7, "REGISTERED");
        Flight third = new Flight("SG333", "SpiceJet", "Jaipur", "Mumbai", "LANDING", 7, "REGISTERED");
        Flight lower = new Flight("6E444", "IndiGo", "Kochi", "Mumbai", "LANDING", 3, "REGISTERED");

        emergencyQueue.addEmergency(first);
        emergencyQueue.addEmergency(lower);
        emergencyQueue.addEmergency(second);
        emergencyQueue.addEmergency(third);

        System.out.println("\n[Test 3] Equal-priority tie-breaker display:");
        emergencyQueue.displayEmergencyQueue();

        assertTrue(emergencyQueue.processNextEmergency() == first, "First inserted priority-7 must come first");
        assertTrue(emergencyQueue.processNextEmergency() == second, "Second inserted priority-7 must come second");
        assertTrue(emergencyQueue.processNextEmergency() == third, "Third inserted priority-7 must come third");
        assertTrue(emergencyQueue.processNextEmergency() == lower, "Lower priority-3 must come last");
        passedCount++;
    }

    private static void testTakeoffFlightRejected() {
        EmergencyQueue emergencyQueue = new EmergencyQueue();
        Flight takeoff = new Flight("EK501", "Emirates", "Mumbai", "Dubai", "TAKEOFF", 8, "REGISTERED");

        boolean threw = false;
        try {
            emergencyQueue.addEmergency(takeoff);
        } catch (IllegalArgumentException e) {
            threw = true;
        }
        assertTrue(threw, "EmergencyQueue must reject TAKEOFF flights");
        assertTrue(emergencyQueue.isEmpty(), "EmergencyQueue must remain empty");
        passedCount++;
    }

    private static void testNormalLandingPriorityZeroRejected() {
        EmergencyQueue emergencyQueue = new EmergencyQueue();
        Flight normalLanding = new Flight("AI101", "Air India", "Delhi", "Mumbai", "LANDING");

        boolean threw = false;
        try {
            emergencyQueue.addEmergency(normalLanding);
        } catch (IllegalArgumentException e) {
            threw = true;
        }
        assertTrue(threw, "EmergencyQueue must reject landing flights with priority 0");
        assertTrue(emergencyQueue.isEmpty(), "EmergencyQueue must remain empty");
        passedCount++;
    }

    private static void testNullRequestRejected() {
        EmergencyQueue emergencyQueue = new EmergencyQueue();

        boolean threw = false;
        try {
            emergencyQueue.addEmergency(null);
        } catch (IllegalArgumentException e) {
            threw = true;
        }
        assertTrue(threw, "EmergencyQueue must reject null requests");
        passedCount++;
    }

    private static void testDuplicateRequestRejected() {
        EmergencyQueue emergencyQueue = new EmergencyQueue();
        Flight f1 = new Flight("AI101", "Air India", "Delhi", "Mumbai", "LANDING", 9, "REGISTERED");

        assertTrue(emergencyQueue.addEmergency(f1), "First emergency request should succeed");
        assertTrue(!emergencyQueue.addEmergency(f1), "Duplicate emergency request must return false");
        assertTrue(emergencyQueue.getQueueSize() == 1, "Queue size must remain 1");
        passedCount++;
    }

    private static void testOriginalFlightReferencePreserved() {
        FlightManager manager = new FlightManager();
        EmergencyQueue emergencyQueue = new EmergencyQueue();

        Flight flight = new Flight("AI999", "Air India", "London", "Delhi", "LANDING");
        manager.registerFlight(flight);

        // Fetch original reference from FlightManager and assign emergency priority
        Flight registered = manager.searchFlight("AI999");
        registered.setPriority(10);
        assertTrue(emergencyQueue.addEmergency(registered), "Adding registered emergency flight should succeed");

        // Status change must be reflected in FlightManager
        assertTrue("EMERGENCY".equals(manager.searchFlight("AI999").getFlightStatus()),
                "FlightManager record should show EMERGENCY status");

        Flight processed = emergencyQueue.processNextEmergency();
        assertTrue(processed == flight, "Processed flight must be the exact original Flight object reference");
        passedCount++;
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("Test failed: " + message);
        }
    }
}
