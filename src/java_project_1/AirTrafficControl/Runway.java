/**
 * Represents a single airport runway in the Air Traffic Control simulator.
 * Tracks runway availability and the single Flight currently assigned to it.
 */
public class Runway {

    private final String runwayId;
    private boolean available;
    private Flight assignedFlight;

    /**
     * Creates a new Runway that is initially available with no assigned flight.
     *
     * @param runwayId Unique runway identifier (e.g., "RWY-01")
     * @throws IllegalArgumentException if runwayId is null or blank
     */
    public Runway(String runwayId) {
        if (runwayId == null || runwayId.trim().isEmpty()) {
            throw new IllegalArgumentException("Runway ID cannot be null or empty.");
        }
        this.runwayId = runwayId.trim().toUpperCase();
        this.available = true;
        this.assignedFlight = null;
    }

    public String getRunwayId() {
        return runwayId;
    }

    public boolean isAvailable() {
        return available;
    }

    public Flight getAssignedFlight() {
        return assignedFlight;
    }

    /**
     * Assigns a flight to this runway if it is currently available.
     *
     * @param flight The Flight object to assign
     * @return true if assignment succeeded; false if the runway is already occupied
     * @throws IllegalArgumentException if flight is null
     */
    public boolean assignFlight(Flight flight) {
        if (flight == null) {
            throw new IllegalArgumentException("Cannot assign a null flight to runway " + runwayId + ".");
        }

        if (!available) {
            return false;
        }

        this.assignedFlight = flight;
        this.available = false;
        return true;
    }

    /**
     * Releases this runway, clearing its assigned flight and making it available again.
     *
     * @return true if the runway was occupied and is now released; false if already available
     */
    public boolean releaseRunway() {
        if (available) {
            return false;
        }

        this.assignedFlight = null;
        this.available = true;
        return true;
    }

    @Override
    public String toString() {
        if (available) {
            return String.format("Runway[ID=%s, Status=AVAILABLE]", runwayId);
        }
        return String.format("Runway[ID=%s, Status=OCCUPIED, Flight=%s (%s)]",
                runwayId, assignedFlight.getFlightId(), assignedFlight.getFlightType());
    }
}
