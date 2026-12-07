/**
 * Console-based test suite for verifying LandingQueue and TakeoffQueue
 * integrated with FlightManager and Flight.
 */
public class QueueTest {

    private static int passedCount = 0;

    public static void main(String[] args) {
        System.out.println("Running QueueTest...\n");

        testEmptyQueueBehaviour();
        testLandingQueueFIFOAndSize();
        testTakeoffQueueFIFOAndSize();
        testLandingQueueRejectsTakeoff();
        testTakeoffQueueRejectsLanding();
        testNullInputHandling();
        testDuplicateQueueRequestRejection();
        testOriginalFlightReferencesPreserved();

        System.out.println("\nAll " + passedCount + " QueueTest cases passed!");
    }

    private static void testEmptyQueueBehaviour() {
        LandingQueue landingQueue = new LandingQueue();
        TakeoffQueue takeoffQueue = new TakeoffQueue();

        assertTrue(landingQueue.isEmpty(), "New landing queue should be empty");
        assertTrue(landingQueue.getQueueSize() == 0, "New landing queue size should be 0");
        assertTrue(landingQueue.processNextLanding() == null,
                "Processing empty landing queue should return null");

        assertTrue(takeoffQueue.isEmpty(), "New takeoff queue should be empty");
        assertTrue(takeoffQueue.getQueueSize() == 0, "New takeoff queue size should be 0");
        assertTrue(takeoffQueue.processNextTakeoff() == null,
                "Processing empty takeoff queue should return null");

        System.out.println("[Test 1] Empty queue display:");
        landingQueue.displayLandingQueue();
        takeoffQueue.displayTakeoffQueue();
        passedCount++;
    }

    private static void testLandingQueueFIFOAndSize() {
        FlightManager manager = new FlightManager();
        LandingQueue landingQueue = new LandingQueue();

        Flight l1 = new Flight("AI101", "Air India", "Delhi", "Mumbai", "LANDING");
        Flight l2 = new Flight("6E202", "IndiGo", "Kolkata", "Mumbai", "LANDING");
        Flight l3 = new Flight("UK303", "Vistara", "Bengaluru", "Mumbai", "LANDING");

        manager.registerFlight(l1);
        manager.registerFlight(l2);
        manager.registerFlight(l3);

        assertTrue(landingQueue.addLandingRequest(l1), "Adding AI101 should succeed");
        assertTrue(landingQueue.addLandingRequest(l2), "Adding 6E202 should succeed");
        assertTrue(landingQueue.addLandingRequest(l3), "Adding UK303 should succeed");

        assertTrue(!landingQueue.isEmpty(), "Landing queue should not be empty");
        assertTrue(landingQueue.getQueueSize() == 3, "Landing queue size should be 3");

        System.out.println("\n[Test 2] Landing queue with 3 flights:");
        landingQueue.displayLandingQueue();

        // FIFO verification: AI101 -> 6E202 -> UK303
        assertTrue(landingQueue.processNextLanding() == l1, "First out must be AI101");
        assertTrue(landingQueue.getQueueSize() == 2, "Size after 1st poll should be 2");
        assertTrue(landingQueue.processNextLanding() == l2, "Second out must be 6E202");
        assertTrue(landingQueue.processNextLanding() == l3, "Third out must be UK303");
        assertTrue(landingQueue.isEmpty(), "Landing queue should be empty after polling all");
        assertTrue(landingQueue.processNextLanding() == null, "Polling empty queue should return null");
        passedCount++;
    }

    private static void testTakeoffQueueFIFOAndSize() {
        FlightManager manager = new FlightManager();
        TakeoffQueue takeoffQueue = new TakeoffQueue();

        Flight t1 = new Flight("EK501", "Emirates", "Mumbai", "Dubai", "TAKEOFF");
        Flight t2 = new Flight("LH761", "Lufthansa", "Mumbai", "Frankfurt", "TAKEOFF");
        Flight t3 = new Flight("SQ423", "Singapore Airlines", "Mumbai", "Singapore", "TAKEOFF");

        manager.registerFlight(t1);
        manager.registerFlight(t2);
        manager.registerFlight(t3);

        assertTrue(takeoffQueue.addTakeoffRequest(t1), "Adding EK501 should succeed");
        assertTrue(takeoffQueue.addTakeoffRequest(t2), "Adding LH761 should succeed");
        assertTrue(takeoffQueue.addTakeoffRequest(t3), "Adding SQ423 should succeed");

        assertTrue(!takeoffQueue.isEmpty(), "Takeoff queue should not be empty");
        assertTrue(takeoffQueue.getQueueSize() == 3, "Takeoff queue size should be 3");

        System.out.println("\n[Test 3] Takeoff queue with 3 flights:");
        takeoffQueue.displayTakeoffQueue();

        // FIFO verification: EK501 -> LH761 -> SQ423
        assertTrue(takeoffQueue.processNextTakeoff() == t1, "First out must be EK501");
        assertTrue(takeoffQueue.getQueueSize() == 2, "Size after 1st poll should be 2");
        assertTrue(takeoffQueue.processNextTakeoff() == t2, "Second out must be LH761");
        assertTrue(takeoffQueue.processNextTakeoff() == t3, "Third out must be SQ423");
        assertTrue(takeoffQueue.isEmpty(), "Takeoff queue should be empty after polling all");
        passedCount++;
    }

    private static void testLandingQueueRejectsTakeoff() {
        LandingQueue landingQueue = new LandingQueue();
        Flight takeoffFlight = new Flight("EK501", "Emirates", "Mumbai", "Dubai", "TAKEOFF");

        boolean threw = false;
        try {
            landingQueue.addLandingRequest(takeoffFlight);
        } catch (IllegalArgumentException e) {
            threw = true;
        }
        assertTrue(threw, "LandingQueue must reject a TAKEOFF flight");
        assertTrue(landingQueue.isEmpty(), "LandingQueue must remain empty after rejected request");
        passedCount++;
    }

    private static void testTakeoffQueueRejectsLanding() {
        TakeoffQueue takeoffQueue = new TakeoffQueue();
        Flight landingFlight = new Flight("AI101", "Air India", "Delhi", "Mumbai", "LANDING");

        boolean threw = false;
        try {
            takeoffQueue.addTakeoffRequest(landingFlight);
        } catch (IllegalArgumentException e) {
            threw = true;
        }
        assertTrue(threw, "TakeoffQueue must reject a LANDING flight");
        assertTrue(takeoffQueue.isEmpty(), "TakeoffQueue must remain empty after rejected request");
        passedCount++;
    }

    private static void testNullInputHandling() {
        LandingQueue landingQueue = new LandingQueue();
        TakeoffQueue takeoffQueue = new TakeoffQueue();

        boolean threwLanding = false;
        try {
            landingQueue.addLandingRequest(null);
        } catch (IllegalArgumentException e) {
            threwLanding = true;
        }
        assertTrue(threwLanding, "LandingQueue must reject null input");

        boolean threwTakeoff = false;
        try {
            takeoffQueue.addTakeoffRequest(null);
        } catch (IllegalArgumentException e) {
            threwTakeoff = true;
        }
        assertTrue(threwTakeoff, "TakeoffQueue must reject null input");
        passedCount++;
    }

    private static void testDuplicateQueueRequestRejection() {
        LandingQueue landingQueue = new LandingQueue();
        TakeoffQueue takeoffQueue = new TakeoffQueue();

        Flight l1 = new Flight("AI101", "Air India", "Delhi", "Mumbai", "LANDING");
        Flight t1 = new Flight("EK501", "Emirates", "Mumbai", "Dubai", "TAKEOFF");

        assertTrue(landingQueue.addLandingRequest(l1), "First landing request should succeed");
        assertTrue(!landingQueue.addLandingRequest(l1), "Duplicate landing request should return false");
        assertTrue(landingQueue.getQueueSize() == 1, "Landing queue size should remain 1");

        assertTrue(takeoffQueue.addTakeoffRequest(t1), "First takeoff request should succeed");
        assertTrue(!takeoffQueue.addTakeoffRequest(t1), "Duplicate takeoff request should return false");
        assertTrue(takeoffQueue.getQueueSize() == 1, "Takeoff queue size should remain 1");
        passedCount++;
    }

    private static void testOriginalFlightReferencesPreserved() {
        FlightManager manager = new FlightManager();
        LandingQueue landingQueue = new LandingQueue();
        TakeoffQueue takeoffQueue = new TakeoffQueue();

        Flight landing = new Flight("AI101", "Air India", "Delhi", "Mumbai", "LANDING");
        Flight takeoff = new Flight("EK501", "Emirates", "Mumbai", "Dubai", "TAKEOFF");
        manager.registerFlight(landing);
        manager.registerFlight(takeoff);

        // Fetch from FlightManager and enqueue the exact same objects
        Flight registeredLanding = manager.searchFlight("AI101");
        Flight registeredTakeoff = manager.searchFlight("EK501");

        landingQueue.addLandingRequest(registeredLanding);
        takeoffQueue.addTakeoffRequest(registeredTakeoff);

        // Status updated via queue should be visible directly in FlightManager
        assertTrue("WAITING_LANDING".equals(manager.searchFlight("AI101").getFlightStatus()),
                "FlightManager record should reflect WAITING_LANDING status");
        assertTrue("WAITING_TAKEOFF".equals(manager.searchFlight("EK501").getFlightStatus()),
                "FlightManager record should reflect WAITING_TAKEOFF status");

        Flight polledLanding = landingQueue.processNextLanding();
        Flight polledTakeoff = takeoffQueue.processNextTakeoff();

        // Reference equality (==) proves no duplicate Flight objects were created
        assertTrue(polledLanding == landing, "Polled landing flight must be the exact registered object");
        assertTrue(polledTakeoff == takeoff, "Polled takeoff flight must be the exact registered object");
        passedCount++;
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("Test failed: " + message);
        }
    }
}
