import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Central manager for all registered flights in the simulator.
 * Maintains the master collection of Flight objects using a LinkedList
 * and provides registration, lookup, display, and status-update operations.
 */
public class FlightManager {

    // Master list holding references to all registered Flight objects
    private final LinkedList<Flight> flights;

    /**
     * Constructs a FlightManager with an empty LinkedList of flights.
     */
    public FlightManager() {
        this.flights = new LinkedList<>();
    }

    /**
     * Registers a new flight in the master list.
     * Rejects null flights and duplicate Flight IDs (case-insensitive).
     *
     * @param flight The Flight object to register
     * @return true if the flight was registered; false if a flight with the same ID already exists
     * @throws IllegalArgumentException if flight is null
     */
    public boolean registerFlight(Flight flight) {
        if (flight == null) {
            throw new IllegalArgumentException("Flight cannot be null.");
        }

        if (searchFlight(flight.getFlightId()) != null) {
            return false;
        }

        flights.add(flight);
        return true;
    }

    /**
     * Searches for a registered flight by its Flight ID (case-insensitive).
     *
     * @param flightId The Flight ID to search for
     * @return The matching Flight object reference, or null if not found or input is blank
     */
    public Flight searchFlight(String flightId) {
        if (flightId == null || flightId.trim().isEmpty()) {
            return null;
        }

        String targetId = flightId.trim();
        for (Flight flight : flights) {
            if (flight.getFlightId().equalsIgnoreCase(targetId)) {
                return flight;
            }
        }
        return null;
    }

    /**
     * Displays all registered flights to the console.
     * Prints a clear message if no flights are registered.
     */
    public void displayAllFlights() {
        if (flights.isEmpty()) {
            System.out.println("No flights are currently registered.");
            return;
        }

        System.out.println("=== Registered Flights (" + flights.size() + ") ===");
        int index = 1;
        for (Flight flight : flights) {
            System.out.println(index + ". " + flight);
            index++;
        }
    }

    /**
     * Updates the status of an existing flight identified by Flight ID.
     *
     * @param flightId  The ID of the flight to update
     * @param newStatus The new status string (must not be null or blank)
     * @return true if the flight was found and updated; false if the flight ID was not found
     * @throws IllegalArgumentException if newStatus is null or blank
     */
    public boolean updateFlightStatus(String flightId, String newStatus) {
        if (newStatus == null || newStatus.trim().isEmpty()) {
            throw new IllegalArgumentException("New status cannot be null or empty.");
        }

        Flight flight = searchFlight(flightId);
        if (flight == null) {
            return false;
        }

        flight.setFlightStatus(newStatus);
        return true;
    }

    /**
     * Returns an unmodifiable view of the registered flights.
     * External code can read and iterate over the list, but cannot add, remove,
     * or clear elements in the internal LinkedList directly.
     *
     * @return Read-only List of registered Flight objects
     */
    public List<Flight> getAllFlights() {
        return Collections.unmodifiableList(flights);
    }

    /**
     * Returns the total number of registered flights.
     *
     * @return Count of flights in the master LinkedList
     */
    public int getTotalFlights() {
        return flights.size();
    }
}
