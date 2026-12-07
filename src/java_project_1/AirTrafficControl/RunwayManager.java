import java.util.ArrayList;

/**
 * Manages airport runways using an ArrayList.
 * Initializes three default runways (RWY-01, RWY-02, RWY-03) and handles
 * runway allocation, release, lookup, and status reporting.
 */
public class RunwayManager {

    private final ArrayList<Runway> runways;

    /**
     * Initializes RunwayManager with three default available runways:
     * RWY-01, RWY-02, and RWY-03.
     */
    public RunwayManager() {
        this.runways = new ArrayList<>();
        runways.add(new Runway("RWY-01"));
        runways.add(new Runway("RWY-02"));
        runways.add(new Runway("RWY-03"));
    }

    /**
     * Finds and returns the first available runway.
     *
     * @return First available Runway, or null if all runways are occupied
     */
    public Runway findAvailableRunway() {
        for (Runway runway : runways) {
            if (runway.isAvailable()) {
                return runway;
            }
        }
        return null;
    }

    /**
     * Allocates the first available runway to the given flight.
     * Prevents null flights and prevents allocating the same flight to multiple runways.
     *
     * @param flight The Flight object requesting a runway
     * @return true if a runway was allocated; false if no runway is free or the flight is already on a runway
     * @throws IllegalArgumentException if flight is null
     */
    public boolean allocateRunway(Flight flight) {
        if (flight == null) {
            throw new IllegalArgumentException("Runway allocation failed: Flight cannot be null.");
        }

        // Prevent the same flight from being allocated to more than one runway
        for (Runway runway : runways) {
            if (!runway.isAvailable() && runway.getAssignedFlight() != null
                    && runway.getAssignedFlight().getFlightId().equalsIgnoreCase(flight.getFlightId())) {
                return false;
            }
        }

        Runway availableRunway = findAvailableRunway();
        if (availableRunway == null) {
            return false;
        }

        return availableRunway.assignFlight(flight);
    }

    /**
     * Releases an occupied runway identified by its runway ID.
     *
     * @param runwayId The ID of the runway to release (case-insensitive)
     * @return true if the runway existed, was occupied, and was released; false otherwise
     */
    public boolean releaseRunway(String runwayId) {
        Runway runway = getRunwayById(runwayId);
        if (runway == null || runway.isAvailable()) {
            return false;
        }

        return runway.releaseRunway();
    }

    /**
     * Displays the current availability and assigned flight of every runway.
     */
    public void displayRunwayStatus() {
        System.out.println("=== Runway Status (" + getAvailableRunways() + "/" + getTotalRunways() + " available) ===");
        for (Runway runway : runways) {
            System.out.println("- " + runway);
        }
    }

    /**
     * Returns the total number of managed runways.
     *
     * @return Total runway count
     */
    public int getTotalRunways() {
        return runways.size();
    }

    /**
     * Counts and returns the number of currently available runways.
     *
     * @return Available runway count
     */
    public int getAvailableRunways() {
        int count = 0;
        for (Runway runway : runways) {
            if (runway.isAvailable()) {
                count++;
            }
        }
        return count;
    }

    /**
     * Looks up a runway by its ID (case-insensitive).
     *
     * @param runwayId Runway ID to search for
     * @return Matching Runway object, or null if not found or input is null/blank
     */
    public Runway getRunwayById(String runwayId) {
        if (runwayId == null || runwayId.trim().isEmpty()) {
            return null;
        }

        String targetId = runwayId.trim();
        for (Runway runway : runways) {
            if (runway.getRunwayId().equalsIgnoreCase(targetId)) {
                return runway;
            }
        }
        return null;
    }
}
