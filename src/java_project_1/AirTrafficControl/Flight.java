/**
 * Represents a flight in the Air Traffic Control & Flight Scheduling Simulator.
 * Encapsulates flight details, type (LANDING or TAKEOFF), priority, and current status.
 */
public class Flight {

    // Constants for valid flight types
    public static final String TYPE_LANDING = "LANDING";
    public static final String TYPE_TAKEOFF = "TAKEOFF";

    // Default values for newly registered flights
    public static final int DEFAULT_PRIORITY = 0;
    public static final String STATUS_REGISTERED = "REGISTERED";

    // Private fields (Encapsulation)
    private final String flightId;
    private String airlineName;
    private String origin;
    private String destination;
    private String flightType;
    private int priority;
    private String flightStatus;

    /**
     * Full constructor to create a Flight with all attributes specified.
     *
     * @param flightId     Unique flight identifier (e.g., "AI101")
     * @param airlineName  Name of the airline (e.g., "Air India")
     * @param origin       Departure airport/city
     * @param destination  Arrival airport/city
     * @param flightType   Must be "LANDING" or "TAKEOFF"
     * @param priority     Priority level (0 = normal, higher values = higher emergency priority)
     * @param flightStatus Current status of the flight (e.g., "REGISTERED")
     */
    public Flight(String flightId, String airlineName, String origin,
                  String destination, String flightType, int priority, String flightStatus) {
        this.flightId = validateText(flightId, "Flight ID").toUpperCase();
        setAirlineName(airlineName);
        setOrigin(origin);
        setDestination(destination);
        setFlightType(flightType);
        setPriority(priority);
        setFlightStatus(flightStatus);
    }

    /**
     * Overloaded constructor for registering a standard flight with default priority (0)
     * and default status ("REGISTERED").
     *
     * @param flightId    Unique flight identifier
     * @param airlineName Name of the airline
     * @param origin      Departure airport/city
     * @param destination Arrival airport/city
     * @param flightType  Must be "LANDING" or "TAKEOFF"
     */
    public Flight(String flightId, String airlineName, String origin,
                  String destination, String flightType) {
        this(flightId, airlineName, origin, destination, flightType,
                DEFAULT_PRIORITY, STATUS_REGISTERED);
    }

    /**
     * Helper method to validate that a text field is neither null nor blank.
     */
    private String validateText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be null or empty.");
        }
        return value.trim();
    }

    // --- Getters ---

    public String getFlightId() {
        return flightId;
    }

    public String getAirlineName() {
        return airlineName;
    }

    public String getOrigin() {
        return origin;
    }

    public String getDestination() {
        return destination;
    }

    public String getFlightType() {
        return flightType;
    }

    public int getPriority() {
        return priority;
    }

    public String getFlightStatus() {
        return flightStatus;
    }

    // --- Setters with Input Validation ---

    public void setAirlineName(String airlineName) {
        this.airlineName = validateText(airlineName, "Airline name");
    }

    public void setOrigin(String origin) {
        this.origin = validateText(origin, "Origin");
    }

    public void setDestination(String destination) {
        this.destination = validateText(destination, "Destination");
    }

    public void setFlightType(String flightType) {
        String normalized = validateText(flightType, "Flight type").toUpperCase();
        if (!normalized.equals(TYPE_LANDING) && !normalized.equals(TYPE_TAKEOFF)) {
            throw new IllegalArgumentException(
                    "Invalid flight type: '" + flightType + "'. Must be LANDING or TAKEOFF.");
        }
        this.flightType = normalized;
    }

    public void setPriority(int priority) {
        if (priority < 0) {
            throw new IllegalArgumentException("Priority cannot be negative.");
        }
        this.priority = priority;
    }

    public void setFlightStatus(String flightStatus) {
        this.flightStatus = validateText(flightStatus, "Flight status").toUpperCase();
    }

    /**
     * Returns a formatted string representation of the Flight object.
     */
    @Override
    public String toString() {
        return String.format(
                "Flight[ID=%s, Airline=%s, Route=%s -> %s, Type=%s, Priority=%d, Status=%s]",
                flightId, airlineName, origin, destination, flightType, priority, flightStatus);
    }
}
