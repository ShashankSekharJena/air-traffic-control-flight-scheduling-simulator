import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * Manages emergency landing requests using a PriorityQueue.
 * Higher priority numbers are processed first (e.g., priority 10 before 5).
 * When two emergencies have equal priority, the earlier request is processed first (FIFO tie-breaker).
 */
public class EmergencyQueue {

    // Stores Flight references ordered by emergencyPriorityComparator
    private final PriorityQueue<Flight> emergencyQueue;

    // Tracks insertion sequence for each queued Flight ID to break priority ties fairly
    private final Map<String, Long> insertionOrder;
    private final Comparator<Flight> emergencyComparator;
    private long sequenceCounter;

    /**
     * Constructs an empty EmergencyQueue with a Comparator that sorts by:
     * 1. Higher priority first (descending)
     * 2. Earlier insertion sequence first (ascending) when priorities are equal
     */
    public EmergencyQueue() {
        this.insertionOrder = new HashMap<>();
        this.sequenceCounter = 0;

        this.emergencyComparator = new Comparator<Flight>() {
            @Override
            public int compare(Flight f1, Flight f2) {
                // Compare priorities in descending order (higher priority comes first)
                int priorityComparison = Integer.compare(f2.getPriority(), f1.getPriority());
                if (priorityComparison != 0) {
                    return priorityComparison;
                }

                // Tie-breaker: compare insertion sequence in ascending order (earlier comes first)
                long seq1 = insertionOrder.getOrDefault(f1.getFlightId(), Long.MAX_VALUE);
                long seq2 = insertionOrder.getOrDefault(f2.getFlightId(), Long.MAX_VALUE);
                return Long.compare(seq1, seq2);
            }
        };

        this.emergencyQueue = new PriorityQueue<>(emergencyComparator);
    }

    /**
     * Registers an emergency landing flight in the PriorityQueue.
     *
     * @param flight The Flight object experiencing an emergency (must be LANDING with priority > 0)
     * @return true if added; false if the flight is already in the emergency queue
     * @throws IllegalArgumentException if flight is null, not LANDING, or has priority <= 0
     */
    public boolean addEmergency(Flight flight) {
        if (flight == null) {
            throw new IllegalArgumentException("Emergency request failed: Flight cannot be null.");
        }

        if (!Flight.TYPE_LANDING.equals(flight.getFlightType())) {
            throw new IllegalArgumentException(
                    "Invalid flight type for EmergencyQueue: " + flight.getFlightId()
                            + " is a " + flight.getFlightType() + " flight. Only LANDING flights are accepted.");
        }

        if (flight.getPriority() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid emergency priority for " + flight.getFlightId()
                            + ": priority must be greater than 0.");
        }

        // Prevent duplicate emergency requests for the same Flight ID
        if (insertionOrder.containsKey(flight.getFlightId())) {
            return false;
        }

        // Record insertion order BEFORE offering into PriorityQueue so comparator can use it
        insertionOrder.put(flight.getFlightId(), sequenceCounter++);
        flight.setFlightStatus("EMERGENCY");
        emergencyQueue.offer(flight);
        return true;
    }

    /**
     * Removes and returns the highest-priority emergency flight.
     *
     * @return The next emergency Flight to process, or null if the queue is empty
     */
    public Flight processNextEmergency() {
        Flight next = emergencyQueue.poll();
        if (next != null) {
            insertionOrder.remove(next.getFlightId());
        }
        return next;
    }

    /**
     * Displays all pending emergency flights in exact processing order
     * (highest priority first, then earliest arrival for ties).
     */
    public void displayEmergencyQueue() {
        if (emergencyQueue.isEmpty()) {
            System.out.println("Emergency Queue is empty.");
            return;
        }

        // Copy references into a temporary list and sort for display without modifying the heap
        List<Flight> sortedView = new ArrayList<>(emergencyQueue);
        sortedView.sort(emergencyComparator);

        System.out.println("=== Emergency Queue (" + sortedView.size() + " pending) ===");
        int position = 1;
        for (Flight flight : sortedView) {
            System.out.println(position + ". " + flight);
            position++;
        }
    }

    /**
     * Checks whether there are any pending emergency flights.
     *
     * @return true if empty, false otherwise
     */
    public boolean isEmpty() {
        return emergencyQueue.isEmpty();
    }

    /**
     * Returns the number of pending emergency flights.
     *
     * @return Current emergency queue size
     */
    public int getQueueSize() {
        return emergencyQueue.size();
    }

    /**
     * Returns an unmodifiable list of pending emergency flights in exact priority order
     * (highest priority first, earliest request on ties) without modifying the PriorityQueue.
     *
     * @return Read-only List of pending emergency Flight references
     */
    public List<Flight> getPendingEmergencies() {
        List<Flight> sortedView = new ArrayList<>(emergencyQueue);
        sortedView.sort(emergencyComparator);
        return Collections.unmodifiableList(sortedView);
    }
}
