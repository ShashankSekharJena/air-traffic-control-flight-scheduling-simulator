import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Stack;

/**
 * Maintains a LIFO (Last In, First Out) log of flight operations using Java's Stack.
 * Stores formatted timestamped entries with the newest operation at the top of the stack.
 */
public class HistoryManager {

    // Supported operation type constants
    public static final String OP_REGISTERED = "REGISTERED";
    public static final String OP_LANDING = "LANDING";
    public static final String OP_TAKEOFF = "TAKEOFF";
    public static final String OP_EMERGENCY = "EMERGENCY";
    public static final String OP_STATUS_UPDATED = "STATUS_UPDATED";

    private static final String EMPTY_MESSAGE = "Operation history is empty.";
    private static final DateTimeFormatter TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // Stack storing formatted history entries (newest entry at the top)
    private final Stack<String> historyStack;

    /**
     * Constructs an empty HistoryManager.
     */
    public HistoryManager() {
        this.historyStack = new Stack<>();
    }

    /**
     * Validates inputs, attaches a current LocalDateTime timestamp,
     * and pushes the formatted history entry onto the top of the Stack.
     *
     * @param operationType One of REGISTERED, LANDING, TAKEOFF, EMERGENCY, STATUS_UPDATED
     * @param flightId      Flight ID associated with the operation
     * @param description   Human-readable summary of the operation
     * @throws IllegalArgumentException if any argument is null, blank, or operationType is invalid
     */
    public void addHistory(String operationType, String flightId, String description) {
        String validType = validateNonBlank(operationType, "Operation type").toUpperCase();
        if (!isValidOperationType(validType)) {
            throw new IllegalArgumentException(
                    "Invalid operation type: '" + operationType
                            + "'. Must be REGISTERED, LANDING, TAKEOFF, EMERGENCY, or STATUS_UPDATED.");
        }

        String validFlightId = validateNonBlank(flightId, "Flight ID").toUpperCase();
        String validDescription = validateNonBlank(description, "Description");

        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
        String entry = String.format("[%s] [%s] Flight %s - %s",
                timestamp, validType, validFlightId, validDescription);

        historyStack.push(entry);
    }

    /**
     * Returns the most recent history entry without removing it from the Stack.
     *
     * @return The newest history entry, or a clear message if history is empty
     */
    public String getLatestHistory() {
        if (historyStack.isEmpty()) {
            return EMPTY_MESSAGE;
        }
        return historyStack.peek();
    }

    /**
     * Builds a formatted string of all history entries from newest to oldest.
     *
     * @return All history entries newest first, or a clear message if history is empty
     */
    public String viewAllHistory() {
        if (historyStack.isEmpty()) {
            return EMPTY_MESSAGE;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("=== Operation History (")
          .append(historyStack.size())
          .append(historyStack.size() == 1 ? " entry" : " entries")
          .append(", newest first) ===");

        int rank = 1;
        // Traverse from top of stack (newest) down to bottom (oldest)
        for (int i = historyStack.size() - 1; i >= 0; i--) {
            sb.append(System.lineSeparator())
              .append(rank)
              .append(". ")
              .append(historyStack.get(i));
            rank++;
        }

        return sb.toString();
    }

    /**
     * Pops and returns the most recent history entry from the Stack.
     * Note: This removes only the history log entry; full flight/runway state rollback
     * is not performed by HistoryManager alone.
     *
     * @return The removed newest history entry, or a clear message if history is empty
     */
    public String undoLatestHistory() {
        if (historyStack.isEmpty()) {
            return EMPTY_MESSAGE;
        }
        return historyStack.pop();
    }

    /**
     * Checks whether the history Stack is empty.
     *
     * @return true if no history entries are stored, false otherwise
     */
    public boolean isEmpty() {
        return historyStack.isEmpty();
    }

    /**
     * Returns the total number of stored history entries.
     *
     * @return Number of entries in the Stack
     */
    public int getHistorySize() {
        return historyStack.size();
    }

    /**
     * Returns an unmodifiable list of history entries ordered newest first
     * without removing or modifying any records in the underlying Stack.
     *
     * @return Read-only List of formatted history entries from newest to oldest
     */
    public List<String> getHistorySnapshot() {
        List<String> snapshot = new ArrayList<>(historyStack.size());
        for (int i = historyStack.size() - 1; i >= 0; i--) {
            snapshot.add(historyStack.get(i));
        }
        return Collections.unmodifiableList(snapshot);
    }

    private String validateNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be null or blank.");
        }
        return value.trim();
    }

    private boolean isValidOperationType(String type) {
        return OP_REGISTERED.equals(type)
                || OP_LANDING.equals(type)
                || OP_TAKEOFF.equals(type)
                || OP_EMERGENCY.equals(type)
                || OP_STATUS_UPDATED.equals(type);
    }
}
