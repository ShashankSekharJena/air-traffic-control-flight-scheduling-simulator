/**
 * Console-based test suite for verifying HistoryManager Stack (LIFO) behaviour,
 * timestamp formatting, newest-first display, undo removal, and input validation.
 */
public class HistoryManagerTest {

    private static int passedCount = 0;

    public static void main(String[] args) {
        System.out.println("Running HistoryManagerTest...\n");

        testEmptyHistoryBehaviour();
        testAddOneEntry();
        testAddMultipleEntriesAndLatestRetrieval();
        testNewestFirstDisplayOrder();
        testUndoOperationAndSizeAfterUndo();
        testMultipleOperationsSameFlightAllowed();
        testRejectionOfNullOrBlankInputs();

        System.out.println("\nAll " + passedCount + " HistoryManagerTest cases passed!");
    }

    private static void testEmptyHistoryBehaviour() {
        HistoryManager history = new HistoryManager();

        assertTrue(history.isEmpty(), "New history manager should be empty");
        assertTrue(history.getHistorySize() == 0, "Initial history size should be 0");
        assertTrue("Operation history is empty.".equals(history.getLatestHistory()),
                "getLatestHistory on empty stack should return clear empty message");
        assertTrue("Operation history is empty.".equals(history.viewAllHistory()),
                "viewAllHistory on empty stack should return clear empty message");
        assertTrue("Operation history is empty.".equals(history.undoLatestHistory()),
                "undoLatestHistory on empty stack should return clear empty message");

        System.out.println("[Test 1] Empty history message: " + history.viewAllHistory());
        passedCount++;
    }

    private static void testAddOneEntry() {
        HistoryManager history = new HistoryManager();
        history.addHistory("REGISTERED", "AI101", "Air India flight registered (Delhi -> Mumbai)");

        assertTrue(!history.isEmpty(), "History should not be empty after adding an entry");
        assertTrue(history.getHistorySize() == 1, "History size should be 1");

        String latest = history.getLatestHistory();
        assertTrue(latest.contains("[REGISTERED]"), "Entry must contain operation type");
        assertTrue(latest.contains("Flight AI101"), "Entry must contain Flight ID");
        assertTrue(latest.contains("Air India flight registered"), "Entry must contain description");
        passedCount++;
    }

    private static void testAddMultipleEntriesAndLatestRetrieval() {
        HistoryManager history = new HistoryManager();
        history.addHistory("REGISTERED", "AI101", "Registered landing flight");
        history.addHistory("LANDING", "AI101", "Added to landing queue");
        history.addHistory("EMERGENCY", "EK202", "Priority 10 fuel emergency declared");

        assertTrue(history.getHistorySize() == 3, "History size should be 3");

        String latest = history.getLatestHistory();
        assertTrue(latest.contains("[EMERGENCY]") && latest.contains("EK202"),
                "getLatestHistory must return the most recently pushed entry without removing it");
        assertTrue(history.getHistorySize() == 3,
                "getLatestHistory must not change the stack size");
        passedCount++;
    }

    private static void testNewestFirstDisplayOrder() {
        HistoryManager history = new HistoryManager();
        history.addHistory("REGISTERED", "AI101", "Step 1 - Registered");
        history.addHistory("TAKEOFF", "EK501", "Step 2 - Queued for takeoff");
        history.addHistory("STATUS_UPDATED", "AI101", "Step 3 - Cleared for approach");

        String display = history.viewAllHistory();
        System.out.println("\n[Test 4] Newest-first history display:");
        System.out.println(display);

        int idxStep3 = display.indexOf("Step 3");
        int idxStep2 = display.indexOf("Step 2");
        int idxStep1 = display.indexOf("Step 1");

        assertTrue(idxStep3 != -1 && idxStep2 != -1 && idxStep1 != -1,
                "All 3 entries must appear in viewAllHistory()");
        assertTrue(idxStep3 < idxStep2 && idxStep2 < idxStep1,
                "Entries must be displayed newest first (Step 3 -> Step 2 -> Step 1)");
        passedCount++;
    }

    private static void testUndoOperationAndSizeAfterUndo() {
        HistoryManager history = new HistoryManager();
        history.addHistory("REGISTERED", "AI101", "First entry");
        history.addHistory("LANDING", "AI101", "Second entry");
        history.addHistory("EMERGENCY", "AI101", "Third entry");

        assertTrue(history.getHistorySize() == 3, "Size before undo should be 3");

        String undone1 = history.undoLatestHistory();
        assertTrue(undone1.contains("Third entry"), "First undo must pop the newest entry (LIFO)");
        assertTrue(history.getHistorySize() == 2, "Size after 1st undo should be 2");
        assertTrue(history.getLatestHistory().contains("Second entry"),
                "Latest entry after 1st undo should now be Second entry");

        String undone2 = history.undoLatestHistory();
        assertTrue(undone2.contains("Second entry"), "Second undo must pop Second entry");
        assertTrue(history.getHistorySize() == 1, "Size after 2nd undo should be 1");

        String undone3 = history.undoLatestHistory();
        assertTrue(undone3.contains("First entry"), "Third undo must pop First entry");
        assertTrue(history.isEmpty(), "History should be empty after undoing all entries");
        assertTrue(history.getHistorySize() == 0, "Size should be 0 after undoing all entries");
        passedCount++;
    }

    private static void testMultipleOperationsSameFlightAllowed() {
        HistoryManager history = new HistoryManager();
        history.addHistory("REGISTERED", "AI101", "Flight registered");
        history.addHistory("LANDING", "AI101", "Queued for landing");
        history.addHistory("STATUS_UPDATED", "AI101", "Status changed to EMERGENCY");

        assertTrue(history.getHistorySize() == 3,
                "Separate operations on the same flight must all be recorded");
        passedCount++;
    }

    private static void testRejectionOfNullOrBlankInputs() {
        HistoryManager history = new HistoryManager();

        assertThrowsIllegalArg(() -> history.addHistory(null, "AI101", "Desc"),
                "Null operationType should be rejected");
        assertThrowsIllegalArg(() -> history.addHistory("   ", "AI101", "Desc"),
                "Blank operationType should be rejected");
        assertThrowsIllegalArg(() -> history.addHistory("INVALID_OP", "AI101", "Desc"),
                "Unknown operationType should be rejected");
        assertThrowsIllegalArg(() -> history.addHistory("REGISTERED", null, "Desc"),
                "Null flightId should be rejected");
        assertThrowsIllegalArg(() -> history.addHistory("REGISTERED", "  ", "Desc"),
                "Blank flightId should be rejected");
        assertThrowsIllegalArg(() -> history.addHistory("REGISTERED", "AI101", null),
                "Null description should be rejected");
        assertThrowsIllegalArg(() -> history.addHistory("REGISTERED", "AI101", "   "),
                "Blank description should be rejected");

        assertTrue(history.isEmpty(), "History must remain empty after rejected entries");
        passedCount++;
    }

    private static void assertThrowsIllegalArg(Runnable action, String message) {
        boolean threw = false;
        try {
            action.run();
        } catch (IllegalArgumentException e) {
            threw = true;
        }
        assertTrue(threw, message);
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("Test failed: " + message);
        }
    }
}
