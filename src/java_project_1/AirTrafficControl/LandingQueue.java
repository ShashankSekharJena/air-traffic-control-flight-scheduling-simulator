import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Manages incoming landing requests using a FIFO (First In, First Out) Queue.
 * Stores references to Flight objects registered in FlightManager.
 */
public class LandingQueue {

    // Queue interface backed by LinkedList for FIFO ordering
    private final Queue<Flight> landingQueue;

    /**
     * Constructs an empty LandingQueue.
     */
    public LandingQueue() {
        this.landingQueue = new LinkedList<>();
    }

    /**
     * Adds a LANDING flight to the back of the landing queue.
     *
     * @param flight The Flight object requesting landing
     * @return true if added; false if the flight is already waiting in the queue
     * @throws IllegalArgumentException if flight is null or not of type LANDING
     */
    public boolean addLandingRequest(Flight flight) {
        if (flight == null) {
            throw new IllegalArgumentException("Landing request failed: Flight cannot be null.");
        }

        if (!Flight.TYPE_LANDING.equals(flight.getFlightType())) {
            throw new IllegalArgumentException(
                    "Invalid flight type for LandingQueue: " + flight.getFlightId()
                            + " is a " + flight.getFlightType() + " flight.");
        }

        // Prevent the same flight from being queued twice
        for (Flight queued : landingQueue) {
            if (queued.getFlightId().equalsIgnoreCase(flight.getFlightId())) {
                return false;
            }
        }

        flight.setFlightStatus("WAITING_LANDING");
        landingQueue.offer(flight);
        return true;
    }

    /**
     * Removes and returns the first waiting flight in the landing queue (FIFO).
     *
     * @return The next Flight to land, or null if the queue is empty
     */
    public Flight processNextLanding() {
        return landingQueue.poll();
    }

    /**
     * Displays all flights currently waiting in the landing queue in FIFO order.
     */
    public void displayLandingQueue() {
        if (landingQueue.isEmpty()) {
            System.out.println("Landing Queue is empty.");
            return;
        }

        System.out.println("=== Landing Queue (" + landingQueue.size() + " waiting) ===");
        int position = 1;
        for (Flight flight : landingQueue) {
            System.out.println(position + ". " + flight);
            position++;
        }
    }

    /**
     * Checks whether the landing queue has no waiting flights.
     *
     * @return true if empty, false otherwise
     */
    public boolean isEmpty() {
        return landingQueue.isEmpty();
    }

    /**
     * Returns the number of flights currently waiting in the landing queue.
     *
     * @return Current queue size
     */
    public int getQueueSize() {
        return landingQueue.size();
    }

    /**
     * Returns an unmodifiable snapshot of waiting landing flights in FIFO order
     * without removing any elements from the queue.
     *
     * @return Read-only List of waiting Flight references
     */
    public List<Flight> getWaitingFlights() {
        return Collections.unmodifiableList(new ArrayList<>(landingQueue));
    }
}
