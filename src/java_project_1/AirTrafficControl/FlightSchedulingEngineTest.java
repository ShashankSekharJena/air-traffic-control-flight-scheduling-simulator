/**
 * Console-based test suite for verifying FlightSchedulingEngine coordination
 * across FlightManager, queues, RunwayManager, and HistoryManager.
 */
public class FlightSchedulingEngineTest {

    private static int passedCount = 0;

    public static void main(String[] args) {
        System.out.println("Running FlightSchedulingEngineTest...\n");

        testNoPendingFlights();
        testEmergencyScheduledBeforeNormalFlights();
        testHigherPriorityEmergencyScheduledFirst();
        testNormalLandingScheduled();
        testNormalTakeoffScheduled();
        testAlternatingPolicyWhenBothQueuesHaveRequests();
        testNoFlightRemovedWhenAllRunwaysOccupied();
        testFlightStatusUpdatesCorrectly();
        testHistoryRecordsSchedulingOperations();
        testOriginalFlightReferencesPreserved();
        testCompleteLandingFlight();
        testCompleteTakeoffFlight();
        testCompleteUnknownAndBlankFlightReturnsFalse();
        testCompleteFlightTwiceReturnsFalse();
        testOtherOccupiedRunwaysRemainOccupied();

        System.out.println("\nAll " + passedCount + " FlightSchedulingEngineTest cases passed!");
    }

    private static EngineFixture createFixture() {
        return new EngineFixture();
    }

    private static void testNoPendingFlights() {
        EngineFixture fx = createFixture();
        assertTrue(!fx.engine.scheduleNextFlight(),
                "Scheduling with no pending flights should return false");
        assertTrue(fx.runwayManager.getAvailableRunways() == 3,
                "All 3 runways must remain available");
        assertTrue(fx.historyManager.isEmpty(), "No history entry should be added");
        passedCount++;
    }

    private static void testEmergencyScheduledBeforeNormalFlights() {
        EngineFixture fx = createFixture();

        Flight normalLanding = new Flight("AI101", "Air India", "Delhi", "Mumbai", "LANDING");
        Flight normalTakeoff = new Flight("EK202", "Emirates", "Mumbai", "Dubai", "TAKEOFF");
        Flight emergency = new Flight("EM911", "IndiGo", "London", "Mumbai", "LANDING", 8, "REGISTERED");

        fx.flightManager.registerFlight(normalLanding);
        fx.flightManager.registerFlight(normalTakeoff);
        fx.flightManager.registerFlight(emergency);

        fx.landingQueue.addLandingRequest(normalLanding);
        fx.takeoffQueue.addTakeoffRequest(normalTakeoff);
        fx.emergencyQueue.addEmergency(emergency);

        assertTrue(fx.engine.scheduleNextFlight(), "Emergency scheduling should succeed");
        assertTrue(fx.runwayManager.getRunwayById("RWY-01").getAssignedFlight() == emergency,
                "Emergency flight must be scheduled first onto RWY-01");
        assertTrue(fx.engine.getPendingEmergencyCount() == 0, "Emergency queue should now be empty");
        assertTrue(fx.engine.getPendingLandingCount() == 1, "Normal landing should still be waiting");
        assertTrue(fx.engine.getPendingTakeoffCount() == 1, "Normal takeoff should still be waiting");
        passedCount++;
    }

    private static void testHigherPriorityEmergencyScheduledFirst() {
        EngineFixture fx = createFixture();

        Flight lowEmergency = new Flight("EM400", "SpiceJet", "Goa", "Mumbai", "LANDING", 4, "REGISTERED");
        Flight highEmergency = new Flight("EM999", "Air India", "Paris", "Mumbai", "LANDING", 10, "REGISTERED");

        fx.flightManager.registerFlight(lowEmergency);
        fx.flightManager.registerFlight(highEmergency);

        fx.emergencyQueue.addEmergency(lowEmergency);
        fx.emergencyQueue.addEmergency(highEmergency);

        assertTrue(fx.engine.scheduleNextFlight(), "First emergency scheduling should succeed");
        assertTrue(fx.runwayManager.getRunwayById("RWY-01").getAssignedFlight() == highEmergency,
                "Priority 10 emergency must be scheduled before priority 4");

        assertTrue(fx.engine.scheduleNextFlight(), "Second emergency scheduling should succeed");
        assertTrue(fx.runwayManager.getRunwayById("RWY-02").getAssignedFlight() == lowEmergency,
                "Priority 4 emergency must be scheduled second");
        passedCount++;
    }

    private static void testNormalLandingScheduled() {
        EngineFixture fx = createFixture();
        Flight landing = new Flight("AI101", "Air India", "Delhi", "Mumbai", "LANDING");
        fx.flightManager.registerFlight(landing);
        fx.landingQueue.addLandingRequest(landing);

        assertTrue(fx.engine.scheduleNextFlight(), "Normal landing should be scheduled");
        assertTrue(fx.runwayManager.getRunwayById("RWY-01").getAssignedFlight() == landing,
                "Landing flight should occupy RWY-01");
        assertTrue(fx.engine.getPendingLandingCount() == 0, "Landing queue should be empty");
        passedCount++;
    }

    private static void testNormalTakeoffScheduled() {
        EngineFixture fx = createFixture();
        Flight takeoff = new Flight("EK202", "Emirates", "Mumbai", "Dubai", "TAKEOFF");
        fx.flightManager.registerFlight(takeoff);
        fx.takeoffQueue.addTakeoffRequest(takeoff);

        assertTrue(fx.engine.scheduleNextFlight(), "Normal takeoff should be scheduled");
        assertTrue(fx.runwayManager.getRunwayById("RWY-01").getAssignedFlight() == takeoff,
                "Takeoff flight should occupy RWY-01");
        assertTrue(fx.engine.getPendingTakeoffCount() == 0, "Takeoff queue should be empty");
        passedCount++;
    }

    private static void testAlternatingPolicyWhenBothQueuesHaveRequests() {
        EngineFixture fx = createFixture();

        Flight l1 = new Flight("L101", "Air India", "Delhi", "Mumbai", "LANDING");
        Flight l2 = new Flight("L102", "IndiGo", "Pune", "Mumbai", "LANDING");
        Flight t1 = new Flight("T201", "Emirates", "Mumbai", "Dubai", "TAKEOFF");
        Flight t2 = new Flight("T202", "Lufthansa", "Mumbai", "Frankfurt", "TAKEOFF");

        fx.flightManager.registerFlight(l1);
        fx.flightManager.registerFlight(l2);
        fx.flightManager.registerFlight(t1);
        fx.flightManager.registerFlight(t2);

        fx.landingQueue.addLandingRequest(l1);
        fx.landingQueue.addLandingRequest(l2);
        fx.takeoffQueue.addTakeoffRequest(t1);
        fx.takeoffQueue.addTakeoffRequest(t2);

        // Turn 1: LANDING (L101 -> RWY-01)
        assertTrue(fx.engine.scheduleNextFlight(), "1st schedule should succeed");
        assertTrue(fx.runwayManager.getRunwayById("RWY-01").getAssignedFlight() == l1,
                "1st scheduled flight must be L101");

        // Turn 2: TAKEOFF (T201 -> RWY-02)
        assertTrue(fx.engine.scheduleNextFlight(), "2nd schedule should succeed");
        assertTrue(fx.runwayManager.getRunwayById("RWY-02").getAssignedFlight() == t1,
                "2nd scheduled flight must alternate to T201");

        // Turn 3: LANDING (L102 -> RWY-03)
        assertTrue(fx.engine.scheduleNextFlight(), "3rd schedule should succeed");
        assertTrue(fx.runwayManager.getRunwayById("RWY-03").getAssignedFlight() == l2,
                "3rd scheduled flight must alternate back to L102");

        // Free RWY-01 so the 4th flight can be scheduled
        assertTrue(fx.runwayManager.releaseRunway("RWY-01"), "Releasing RWY-01 should succeed");

        // Turn 4: TAKEOFF (T202 -> RWY-01)
        assertTrue(fx.engine.scheduleNextFlight(), "4th schedule should succeed");
        assertTrue(fx.runwayManager.getRunwayById("RWY-01").getAssignedFlight() == t2,
                "4th scheduled flight must alternate to T202");
        passedCount++;
    }

    private static void testNoFlightRemovedWhenAllRunwaysOccupied() {
        EngineFixture fx = createFixture();

        Flight f1 = new Flight("F1", "Air India", "Delhi", "Mumbai", "LANDING");
        Flight f2 = new Flight("F2", "IndiGo", "Mumbai", "Pune", "TAKEOFF");
        Flight f3 = new Flight("F3", "Vistara", "Goa", "Mumbai", "LANDING");
        Flight waitingEmergency = new Flight("EM555", "Emirates", "Dubai", "Mumbai", "LANDING", 10, "REGISTERED");
        Flight waitingLanding = new Flight("L500", "SpiceJet", "Jaipur", "Mumbai", "LANDING");

        fx.flightManager.registerFlight(f1);
        fx.flightManager.registerFlight(f2);
        fx.flightManager.registerFlight(f3);
        fx.flightManager.registerFlight(waitingEmergency);
        fx.flightManager.registerFlight(waitingLanding);

        // Occupy all 3 runways
        fx.landingQueue.addLandingRequest(f1);
        fx.takeoffQueue.addTakeoffRequest(f2);
        fx.landingQueue.addLandingRequest(f3);
        fx.engine.scheduleNextFlight();
        fx.engine.scheduleNextFlight();
        fx.engine.scheduleNextFlight();
        assertTrue(fx.runwayManager.getAvailableRunways() == 0, "All 3 runways should be occupied");

        // Enqueue waiting emergency and normal landing
        fx.emergencyQueue.addEmergency(waitingEmergency);
        fx.landingQueue.addLandingRequest(waitingLanding);

        // Attempt to schedule with zero available runways
        assertTrue(!fx.engine.scheduleNextFlight(),
                "scheduleNextFlight must return false when all runways are occupied");
        assertTrue(fx.engine.getPendingEmergencyCount() == 1,
                "Emergency flight must NOT be removed from queue when no runway is available");
        assertTrue(fx.engine.getPendingLandingCount() == 1,
                "Landing flight must NOT be removed from queue when no runway is available");
        passedCount++;
    }

    private static void testFlightStatusUpdatesCorrectly() {
        EngineFixture fx = createFixture();

        Flight em = new Flight("EM10", "Air India", "London", "Mumbai", "LANDING", 9, "REGISTERED");
        Flight ld = new Flight("LD20", "IndiGo", "Delhi", "Mumbai", "LANDING");
        Flight to = new Flight("TO30", "Emirates", "Mumbai", "Dubai", "TAKEOFF");

        fx.flightManager.registerFlight(em);
        fx.flightManager.registerFlight(ld);
        fx.flightManager.registerFlight(to);

        fx.emergencyQueue.addEmergency(em);
        fx.landingQueue.addLandingRequest(ld);
        fx.takeoffQueue.addTakeoffRequest(to);

        fx.engine.scheduleNextFlight();
        fx.engine.scheduleNextFlight();
        fx.engine.scheduleNextFlight();

        assertTrue("EMERGENCY_IN_PROGRESS".equals(em.getFlightStatus()),
                "Emergency status must be EMERGENCY_IN_PROGRESS");
        assertTrue("LANDING_IN_PROGRESS".equals(ld.getFlightStatus()),
                "Landing status must be LANDING_IN_PROGRESS");
        assertTrue("TAKEOFF_IN_PROGRESS".equals(to.getFlightStatus()),
                "Takeoff status must be TAKEOFF_IN_PROGRESS");
        passedCount++;
    }

    private static void testHistoryRecordsSchedulingOperations() {
        EngineFixture fx = createFixture();
        Flight em = new Flight("EM77", "Vistara", "Dubai", "Mumbai", "LANDING", 10, "REGISTERED");
        fx.flightManager.registerFlight(em);
        fx.emergencyQueue.addEmergency(em);

        assertTrue(fx.historyManager.isEmpty(), "History should start empty");
        assertTrue(fx.engine.scheduleNextFlight(), "Scheduling should succeed");
        assertTrue(fx.historyManager.getHistorySize() == 1, "History must record 1 scheduling event");

        String latest = fx.historyManager.getLatestHistory();
        assertTrue(latest.contains("EM77"), "History entry must mention Flight ID EM77");
        assertTrue(latest.contains("RWY-01"), "History entry must mention assigned runway RWY-01");
        assertTrue(latest.contains("EMERGENCY_IN_PROGRESS"),
                "History entry must mention EMERGENCY_IN_PROGRESS");

        System.out.println("\n[Test 9] Scheduling status & history:");
        fx.engine.displaySchedulingStatus();
        System.out.println(fx.historyManager.viewAllHistory());
        passedCount++;
    }

    private static void testOriginalFlightReferencesPreserved() {
        EngineFixture fx = createFixture();
        Flight original = new Flight("AI505", "Air India", "Delhi", "Mumbai", "LANDING");
        fx.flightManager.registerFlight(original);
        fx.landingQueue.addLandingRequest(fx.flightManager.searchFlight("AI505"));

        assertTrue(fx.engine.scheduleNextFlight(), "Scheduling should succeed");

        Flight onRunway = fx.runwayManager.getRunwayById("RWY-01").getAssignedFlight();
        Flight inManager = fx.flightManager.searchFlight("AI505");

        assertTrue(onRunway == original, "Runway must hold the exact original Flight reference");
        assertTrue(inManager == original, "FlightManager must hold the exact original Flight reference");
        assertTrue("LANDING_IN_PROGRESS".equals(inManager.getFlightStatus()),
                "FlightManager record must reflect updated status via shared reference");
        passedCount++;
    }

    private static void testCompleteLandingFlight() {
        EngineFixture fx = createFixture();
        Flight landing = new Flight("AI601", "Air India", "Delhi", "Mumbai", "LANDING");
        fx.flightManager.registerFlight(landing);
        fx.landingQueue.addLandingRequest(landing);
        fx.engine.scheduleNextFlight();

        assertTrue(fx.runwayManager.getAvailableRunways() == 2, "RWY-01 should be occupied");
        assertTrue(fx.engine.completeFlight("ai601"), "Completing landing flight should succeed");

        assertTrue("LANDING_COMPLETED".equals(landing.getFlightStatus()),
                "Landing flight status must update to LANDING_COMPLETED");
        assertTrue(fx.runwayManager.getRunwayById("RWY-01").isAvailable(),
                "RWY-01 must become available after completion");
        assertTrue(fx.runwayManager.getAvailableRunways() == 3,
                "All 3 runways should be available again");
        assertTrue(fx.flightManager.searchFlight("AI601") == landing,
                "Original Flight reference must remain intact in FlightManager");

        String latest = fx.historyManager.getLatestHistory();
        assertTrue(latest.contains("AI601") && latest.contains("RWY-01")
                && latest.contains("LANDING_COMPLETED"),
                "History must record landing completion and released runway");
        passedCount++;
    }

    private static void testCompleteTakeoffFlight() {
        EngineFixture fx = createFixture();
        Flight takeoff = new Flight("EK702", "Emirates", "Mumbai", "Dubai", "TAKEOFF");
        fx.flightManager.registerFlight(takeoff);
        fx.takeoffQueue.addTakeoffRequest(takeoff);
        fx.engine.scheduleNextFlight();

        assertTrue(fx.engine.completeFlight("EK702"), "Completing takeoff flight should succeed");
        assertTrue("TAKEOFF_COMPLETED".equals(takeoff.getFlightStatus()),
                "Takeoff flight status must update to TAKEOFF_COMPLETED");
        assertTrue(fx.runwayManager.getRunwayById("RWY-01").isAvailable(),
                "RWY-01 must become available after takeoff completion");

        String latest = fx.historyManager.getLatestHistory();
        assertTrue(latest.contains("EK702") && latest.contains("RWY-01")
                && latest.contains("TAKEOFF_COMPLETED"),
                "History must record takeoff completion and released runway");
        passedCount++;
    }

    private static void testCompleteUnknownAndBlankFlightReturnsFalse() {
        EngineFixture fx = createFixture();
        Flight registeredNotScheduled = new Flight("SG808", "SpiceJet", "Goa", "Mumbai", "LANDING");
        fx.flightManager.registerFlight(registeredNotScheduled);

        assertTrue(!fx.engine.completeFlight("UNKNOWN"),
                "Completing unknown flight must return false");
        assertTrue(!fx.engine.completeFlight("SG808"),
                "Completing flight not on a runway must return false");
        assertTrue(!fx.engine.completeFlight("   "),
                "Completing blank flight ID must return false");
        assertTrue(!fx.engine.completeFlight(null),
                "Completing null flight ID must return false");
        passedCount++;
    }

    private static void testCompleteFlightTwiceReturnsFalse() {
        EngineFixture fx = createFixture();
        Flight emergency = new Flight("EM909", "IndiGo", "London", "Mumbai", "LANDING", 10, "REGISTERED");
        fx.flightManager.registerFlight(emergency);
        fx.emergencyQueue.addEmergency(emergency);
        fx.engine.scheduleNextFlight();

        assertTrue(fx.engine.completeFlight("EM909"), "First completion should succeed");
        assertTrue("LANDING_COMPLETED".equals(emergency.getFlightStatus()),
                "Emergency landing flight completes with LANDING_COMPLETED");
        int historySizeAfterFirst = fx.historyManager.getHistorySize();

        assertTrue(!fx.engine.completeFlight("EM909"),
                "Second completion of already-completed flight must return false");
        assertTrue(fx.historyManager.getHistorySize() == historySizeAfterFirst,
                "Failed second completion must not add a duplicate history entry");
        passedCount++;
    }

    private static void testOtherOccupiedRunwaysRemainOccupied() {
        EngineFixture fx = createFixture();
        Flight f1 = new Flight("F101", "Air India", "Delhi", "Mumbai", "LANDING");
        Flight f2 = new Flight("F202", "Emirates", "Mumbai", "Dubai", "TAKEOFF");
        Flight f3 = new Flight("F303", "Vistara", "Goa", "Mumbai", "LANDING");

        fx.flightManager.registerFlight(f1);
        fx.flightManager.registerFlight(f2);
        fx.flightManager.registerFlight(f3);

        fx.landingQueue.addLandingRequest(f1);
        fx.takeoffQueue.addTakeoffRequest(f2);
        fx.landingQueue.addLandingRequest(f3);

        fx.engine.scheduleNextFlight(); // F101 -> RWY-01
        fx.engine.scheduleNextFlight(); // F202 -> RWY-02
        fx.engine.scheduleNextFlight(); // F303 -> RWY-03
        assertTrue(fx.runwayManager.getAvailableRunways() == 0, "All 3 runways should be occupied");

        // Complete middle flight (F202 on RWY-02)
        assertTrue(fx.engine.completeFlight("F202"), "Completing F202 should succeed");

        assertTrue(fx.runwayManager.getRunwayById("RWY-02").isAvailable(),
                "RWY-02 must now be available");
        assertTrue(!fx.runwayManager.getRunwayById("RWY-01").isAvailable()
                && fx.runwayManager.getRunwayById("RWY-01").getAssignedFlight() == f1,
                "RWY-01 must remain occupied by F101");
        assertTrue(!fx.runwayManager.getRunwayById("RWY-03").isAvailable()
                && fx.runwayManager.getRunwayById("RWY-03").getAssignedFlight() == f3,
                "RWY-03 must remain occupied by F303");
        assertTrue(fx.runwayManager.getAvailableRunways() == 1,
                "Exactly 1 runway should be available");
        passedCount++;
    }

    private static class EngineFixture {
        final FlightManager flightManager = new FlightManager();
        final LandingQueue landingQueue = new LandingQueue();
        final TakeoffQueue takeoffQueue = new TakeoffQueue();
        final EmergencyQueue emergencyQueue = new EmergencyQueue();
        final RunwayManager runwayManager = new RunwayManager();
        final HistoryManager historyManager = new HistoryManager();
        final FlightSchedulingEngine engine = new FlightSchedulingEngine(
                flightManager, landingQueue, takeoffQueue,
                emergencyQueue, runwayManager, historyManager);
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("Test failed: " + message);
        }
    }
}
