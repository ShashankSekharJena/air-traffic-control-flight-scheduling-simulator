/**
 * Central scheduling engine for Day 2 of the Air Traffic Control simulator.
 * Coordinates FlightManager, LandingQueue, TakeoffQueue, EmergencyQueue,
 * RunwayManager, and HistoryManager without creating duplicate objects.
 */
public class FlightSchedulingEngine {

    private final FlightManager flightManager;
    private final LandingQueue landingQueue;
    private final TakeoffQueue takeoffQueue;
    private final EmergencyQueue emergencyQueue;
    private final RunwayManager runwayManager;
    private final HistoryManager historyManager;

    // Tracks alternating preference between normal landing and takeoff requests
    private boolean preferLandingNext;

    /**
     * Constructs the scheduling engine using the existing shared manager and queue instances.
     */
    public FlightSchedulingEngine(FlightManager flightManager,
                                  LandingQueue landingQueue,
                                  TakeoffQueue takeoffQueue,
                                  EmergencyQueue emergencyQueue,
                                  RunwayManager runwayManager,
                                  HistoryManager historyManager) {
        if (flightManager == null || landingQueue == null || takeoffQueue == null
                || emergencyQueue == null || runwayManager == null || historyManager == null) {
            throw new IllegalArgumentException("All managers and queues must be non-null.");
        }

        this.flightManager = flightManager;
        this.landingQueue = landingQueue;
        this.takeoffQueue = takeoffQueue;
        this.emergencyQueue = emergencyQueue;
        this.runwayManager = runwayManager;
        this.historyManager = historyManager;
        this.preferLandingNext = true;
    }

    /**
     * Schedules the next highest-priority flight onto an available runway.
     * Policy:
     * 1. Check runway availability before removing any flight from a queue.
     * 2. Process EmergencyQueue first (highest priority first).
     * 3. Otherwise alternate between LandingQueue and TakeoffQueue when both are non-empty.
     * 4. Allocate runway, update status to *_IN_PROGRESS, record history, and print assignment.
     *
     * @return true if a flight was scheduled onto a runway; false otherwise
     */
    public boolean scheduleNextFlight() {
        // Step 1: Confirm an available runway exists BEFORE polling any queue
        Runway availableRunway = runwayManager.findAvailableRunway();
        if (availableRunway == null) {
            System.out.println("Scheduling paused: No runways are currently available.");
            return false;
        }

        if (emergencyQueue.isEmpty() && landingQueue.isEmpty() && takeoffQueue.isEmpty()) {
            System.out.println("No pending flights in Emergency, Landing, or Takeoff queues.");
            return false;
        }

        // Step 2 & 3: Prioritize emergencies
        if (!emergencyQueue.isEmpty()) {
            Flight emergencyFlight = emergencyQueue.processNextEmergency();
            return assignFlightToRunway(
                    emergencyFlight,
                    availableRunway,
                    "EMERGENCY_IN_PROGRESS",
                    HistoryManager.OP_EMERGENCY,
                    "EMERGENCY");
        }

        // Step 4 & 5: Handle normal requests with alternating landing/takeoff policy
        boolean chooseLanding = shouldScheduleLandingNext();
        if (chooseLanding) {
            Flight landingFlight = landingQueue.processNextLanding();
            boolean scheduled = assignFlightToRunway(
                    landingFlight,
                    availableRunway,
                    "LANDING_IN_PROGRESS",
                    HistoryManager.OP_LANDING,
                    "LANDING");
            if (scheduled) {
                preferLandingNext = false;
            }
            return scheduled;
        } else {
            Flight takeoffFlight = takeoffQueue.processNextTakeoff();
            boolean scheduled = assignFlightToRunway(
                    takeoffFlight,
                    availableRunway,
                    "TAKEOFF_IN_PROGRESS",
                    HistoryManager.OP_TAKEOFF,
                    "TAKEOFF");
            if (scheduled) {
                preferLandingNext = true;
            }
            return scheduled;
        }
    }

    /**
     * Determines whether the next normal flight should come from LandingQueue or TakeoffQueue.
     */
    private boolean shouldScheduleLandingNext() {
        if (!landingQueue.isEmpty() && !takeoffQueue.isEmpty()) {
            return preferLandingNext;
        }
        return !landingQueue.isEmpty();
    }

    /**
     * Allocates the selected flight to the runway, updates its status, and logs history.
     * If runway allocation fails (e.g., duplicate flight already on a runway),
     * prevents silent loss of non-duplicate requests.
     */
    private boolean assignFlightToRunway(Flight flight,
                                         Runway expectedRunway,
                                         String inProgressStatus,
                                         String historyOpType,
                                         String queueLabel) {
        if (flight == null) {
            return false;
        }

        String previousStatus = flight.getFlightStatus();

        // Step 6: Allocate runway using RunwayManager
        boolean allocated = runwayManager.allocateRunway(flight);
        if (!allocated) {
            if (isFlightAlreadyOnRunway(flight.getFlightId())) {
                System.out.println("Scheduling skipped: Flight " + flight.getFlightId()
                        + " is already assigned to a runway.");
            } else {
                // Restore flight back to its queue so the request is never silently lost
                restoreFlightToQueue(flight, queueLabel, previousStatus);
                System.out.println("Scheduling failed: Could not allocate runway for Flight "
                        + flight.getFlightId() + ". Request restored to queue.");
            }
            return false;
        }

        // Step 7: Update flight status to *_IN_PROGRESS
        flight.setFlightStatus(inProgressStatus);

        // Step 8: Record scheduling event in HistoryManager
        String description = String.format("Scheduled %s on %s (Status: %s)",
                queueLabel.toLowerCase(), expectedRunway.getRunwayId(), inProgressStatus);
        historyManager.addHistory(historyOpType, flight.getFlightId(), description);

        // Step 9: Display flight ID and assigned runway
        System.out.println("Scheduled Flight " + flight.getFlightId()
                + " [" + inProgressStatus + "] -> Assigned to " + expectedRunway.getRunwayId());
        return true;
    }

    /**
     * Completes an in-progress flight operation currently occupying a runway,
     * updates the Flight status (LANDING_COMPLETED or TAKEOFF_COMPLETED),
     * releases the assigned runway, and records the completion in HistoryManager.
     *
     * @param flightId The ID of the flight whose operation is completing
     * @return true if the flight was on an occupied runway and completed; false otherwise
     */
    public boolean completeFlight(String flightId) {
        if (flightId == null || flightId.trim().isEmpty()) {
            System.out.println("Completion failed: Flight ID cannot be null or empty.");
            return false;
        }

        Runway occupiedRunway = findRunwayByFlightId(flightId.trim());
        if (occupiedRunway == null) {
            System.out.println("Completion failed: Flight '" + flightId.trim().toUpperCase()
                    + "' is not currently assigned to any occupied runway.");
            return false;
        }

        Flight flight = occupiedRunway.getAssignedFlight();
        boolean isLanding = Flight.TYPE_LANDING.equals(flight.getFlightType());
        String completedStatus = isLanding ? "LANDING_COMPLETED" : "TAKEOFF_COMPLETED";
        String historyOpType = isLanding ? HistoryManager.OP_LANDING : HistoryManager.OP_TAKEOFF;

        // Release runway through RunwayManager
        boolean released = runwayManager.releaseRunway(occupiedRunway.getRunwayId());
        if (!released) {
            System.out.println("Completion failed: Could not release " + occupiedRunway.getRunwayId() + ".");
            return false;
        }

        // Update original Flight object's status without removing/re-adding in FlightManager
        flight.setFlightStatus(completedStatus);

        // Record completion in HistoryManager
        String description = String.format("%s completed; released %s (Status: %s)",
                flight.getFlightType(), occupiedRunway.getRunwayId(), completedStatus);
        historyManager.addHistory(historyOpType, flight.getFlightId(), description);

        System.out.println("Completed Flight " + flight.getFlightId()
                + " [" + completedStatus + "] -> Released " + occupiedRunway.getRunwayId());
        return true;
    }

    /**
     * Checks whether a flight ID is currently occupying any runway.
     */
    private boolean isFlightAlreadyOnRunway(String flightId) {
        return findRunwayByFlightId(flightId) != null;
    }

    /**
     * Finds and returns the occupied Runway assigned to the given flight ID, or null if none.
     */
    private Runway findRunwayByFlightId(String flightId) {
        if (flightId == null || flightId.trim().isEmpty()) {
            return null;
        }
        String targetId = flightId.trim();
        for (int i = 1; i <= runwayManager.getTotalRunways(); i++) {
            Runway runway = runwayManager.getRunwayById(String.format("RWY-%02d", i));
            if (runway != null && !runway.isAvailable() && runway.getAssignedFlight() != null
                    && runway.getAssignedFlight().getFlightId().equalsIgnoreCase(targetId)) {
                return runway;
            }
        }
        return null;
    }

    /**
     * Restores a flight back to its source queue if unexpected allocation failure occurs.
     */
    private void restoreFlightToQueue(Flight flight, String queueLabel, String previousStatus) {
        flight.setFlightStatus(previousStatus);
        if ("EMERGENCY".equals(queueLabel)) {
            emergencyQueue.addEmergency(flight);
        } else if ("LANDING".equals(queueLabel)) {
            landingQueue.addLandingRequest(flight);
        } else if ("TAKEOFF".equals(queueLabel)) {
            takeoffQueue.addTakeoffRequest(flight);
        }
    }

    /**
     * Displays the overall scheduling status: registered flights, pending queues,
     * next normal-queue turn, and current runway status.
     */
    public void displaySchedulingStatus() {
        System.out.println("=== Scheduling Engine Status ===");
        System.out.println("Registered Flights : " + flightManager.getTotalFlights());
        System.out.println("Pending Emergencies: " + getPendingEmergencyCount());
        System.out.println("Pending Landings   : " + getPendingLandingCount());
        System.out.println("Pending Takeoffs   : " + getPendingTakeoffCount());
        System.out.println("Next Normal Turn   : " + (preferLandingNext ? "LANDING" : "TAKEOFF"));
        runwayManager.displayRunwayStatus();
    }

    public int getPendingEmergencyCount() {
        return emergencyQueue.getQueueSize();
    }

    public int getPendingLandingCount() {
        return landingQueue.getQueueSize();
    }

    public int getPendingTakeoffCount() {
        return takeoffQueue.getQueueSize();
    }

    public void displayRunwayStatus() {
        runwayManager.displayRunwayStatus();
    }
}
