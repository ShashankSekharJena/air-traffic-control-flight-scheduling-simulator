import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Manages outgoing takeoff requests using a FIFO (First In, First Out) Queue.
 * Stores references to Flight objects registered in FlightManager.
 */
public class TakeoffQueue {

    // Queue interface backed by LinkedList for FIFO ordering
    private final Queue<Flight> takeoffQueue;

    /**
     * Constructs an empty TakeoffQueue.
     */
    public TakeoffQueue() {
        this.takeoffQueue = new LinkedList<>();
    }

    /**
     * Adds a TAKEOFF flight to the back of the takeoff queue.
     *
     * @param flight The Flight object requesting takeoff
     * @return true if added; false if the flight is already waiting in the queue
     * @throws IllegalArgumentException if flight is null or not of type TAKEOFF
     */
    public boolean addTakeoffRequest(Flight flight) {
        if (flight == null) {
            throw new IllegalArgumentException("Takeoff request failed: Flight cannot be null.");
        }

        if (!Flight.TYPE_TAKEOFF.equals(flight.getFlightType())) {
            throw new IllegalArgumentException(
                    "Invalid flight type for TakeoffQueue: " + flight.getFlightId()
                            + " is a " + flight.getFlightType() + " flight.");
        }

        // Prevent the same flight from being queued twice
        for (Flight queued : takeoffQueue) {
            if (queued.getFlightId().equalsIgnoreCase(flight.getFlightId())) {
                return false;
            }
        }

        flight.setFlightStatus("WAITING_TAKEOFF");
        takeoffQueue.offer(flight);
        return true;
    }

    /**
     * Removes and returns the first waiting flight in the takeoff queue (FIFO).
     *
     * @return The next Flight to take off, or null if the queue is empty
     */
    public Flight processNextTakeoff() {
        return takeoffQueue.poll();
    }

    /**
     * Displays all flights currently waiting in the takeoff queue in FIFO order.
     */
    public void displayTakeoffQueue() {
        if (takeoffQueue.isEmpty()) {
            System.out.println("Takeoff Queue is empty.");
            return;
        }

        System.out.println("=== Takeoff Queue (" + takeoffQueue.size() + " waiting) ===");
        int position = 1;
        for (Flight flight : takeoffQueue) {
            System.out.println(position + ". " + flight);
            position++;
        }
    }

    /**
     * Checks whether the takeoff queue has no waiting flights.
     *
     * @return true if empty, false otherwise
     */
    public boolean isEmpty() {
        return takeoffQueue.isEmpty();
    }

    /**
     * Returns the number of flights currently waiting in the takeoff queue.
     *
     * @return Current queue size
     */
    public int getQueueSize() {
        return takeoffQueue.size();
    }

    /**
     * Returns an unmodifiable snapshot of waiting takeoff flights in FIFO order
     * without removing any elements from the queue.
     *
     * @return Read-only List of waiting Flight references
     */
    public List<Flight> getWaitingFlights() {
        return Collections.unmodifiableList(new ArrayList<>(takeoffQueue));
    }
}
