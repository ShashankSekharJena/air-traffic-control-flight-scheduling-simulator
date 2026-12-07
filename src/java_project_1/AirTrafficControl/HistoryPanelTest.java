import javax.swing.SwingUtilities;

/**
 * Swing EDT test suite for HistoryPanel, non-destructive HistoryManager snapshot
 * behavior, undo preservation, and Dashboard integration.
 */
public class HistoryPanelTest {

    private static int passedCount = 0;

    public static void main(String[] args) throws Exception {
        System.out.println("Running HistoryPanelTest...\n");

        testEmptyHistoryDisplay();
        testSingleRecordDisplay();
        testNewestFirstOrderingAndRefreshAfterAddingRecord();
        testRefreshAfterSchedulingAndCompletingFlight();
        testHistoryUnchangedAfterDisplayAndUndoStillWorks();
        testDashboardIntegrationAndSharedReference();

        System.out.println("\nAll " + passedCount + " HistoryPanelTest groups passed!");
    }

    private static void testEmptyHistoryDisplay() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            HistoryManager hm = new HistoryManager();
            HistoryPanel panel = new HistoryPanel(hm);

            assertTrue(panel.getTableModel().getRowCount() == 0,
                    "Table must have 0 rows when history is empty");
            assertTrue("Total Entries: 0".equals(panel.getCountLabel().getText()),
                    "Count label must show Total Entries: 0");
            assertTrue(panel.getEmptyStateLabel().getText().contains("No operation history"),
                    "Empty-state message must be clear");
            passedCount++;
        });
    }

    private static void testSingleRecordDisplay() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            HistoryManager hm = new HistoryManager();
            hm.addHistory(HistoryManager.OP_REGISTERED, "AI101", "Registered LANDING flight (Delhi -> Mumbai)");
            HistoryPanel panel = new HistoryPanel(hm);

            assertTrue(panel.getTableModel().getRowCount() == 1,
                    "Table must show 1 row");
            assertTrue("Total Entries: 1".equals(panel.getCountLabel().getText()),
                    "Count label must show Total Entries: 1");
            assertTrue("REGISTERED".equals(panel.getTableModel().getValueAt(0, 2)),
                    "Operation column must show REGISTERED");
            assertTrue("AI101".equals(panel.getTableModel().getValueAt(0, 3)),
                    "Flight ID column must show AI101");
            assertTrue(String.valueOf(panel.getTableModel().getValueAt(0, 4))
                    .contains("Registered LANDING flight"),
                    "Description column must show readable description");
            assertTrue(!String.valueOf(panel.getTableModel().getValueAt(0, 1)).equals("-"),
                    "Timestamp column must contain formatted timestamp");
            passedCount++;
        });
    }

    private static void testNewestFirstOrderingAndRefreshAfterAddingRecord() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            HistoryManager hm = new HistoryManager();
            HistoryPanel panel = new HistoryPanel(hm);

            hm.addHistory(HistoryManager.OP_REGISTERED, "AI101", "First action");
            hm.addHistory(HistoryManager.OP_LANDING, "AI101", "Second action");
            hm.addHistory(HistoryManager.OP_EMERGENCY, "EM911", "Third action");

            // Click Refresh button
            panel.getRefreshButton().doClick();

            assertTrue(panel.getTableModel().getRowCount() == 3,
                    "Refresh button must load all 3 records");
            assertTrue("EM911".equals(panel.getTableModel().getValueAt(0, 3)),
                    "Newest entry (EM911) must appear in row 0");
            assertTrue("LANDING".equals(panel.getTableModel().getValueAt(1, 2)),
                    "Second newest entry must appear in row 1");
            assertTrue("First action".equals(panel.getTableModel().getValueAt(2, 4)),
                    "Oldest entry must appear in the last row");
            passedCount++;
        });
    }

    private static void testRefreshAfterSchedulingAndCompletingFlight() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            FlightManager fm = new FlightManager();
            LandingQueue lq = new LandingQueue();
            TakeoffQueue tq = new TakeoffQueue();
            EmergencyQueue eq = new EmergencyQueue();
            RunwayManager rm = new RunwayManager();
            HistoryManager hm = new HistoryManager();
            FlightSchedulingEngine engine = new FlightSchedulingEngine(fm, lq, tq, eq, rm, hm);

            HistoryPanel panel = new HistoryPanel(hm);

            Flight flight = new Flight("AI505", "Air India", "Delhi", "Mumbai", "LANDING");
            fm.registerFlight(flight);
            lq.addLandingRequest(flight);

            engine.scheduleNextFlight();
            panel.refreshHistory();

            assertTrue(panel.getTableModel().getRowCount() == 1,
                    "History table must reflect scheduled operation");
            assertTrue(String.valueOf(panel.getTableModel().getValueAt(0, 4))
                    .contains("LANDING_IN_PROGRESS"),
                    "Latest history row must show LANDING_IN_PROGRESS");

            engine.completeFlight("AI505");
            panel.refreshHistory();

            assertTrue(panel.getTableModel().getRowCount() == 2,
                    "History table must reflect completion operation");
            assertTrue(String.valueOf(panel.getTableModel().getValueAt(0, 4))
                    .contains("LANDING_COMPLETED"),
                    "Top row after completion must show LANDING_COMPLETED");
            passedCount++;
        });
    }

    private static void testHistoryUnchangedAfterDisplayAndUndoStillWorks() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            HistoryManager hm = new HistoryManager();
            hm.addHistory(HistoryManager.OP_REGISTERED, "AI101", "Entry 1");
            hm.addHistory(HistoryManager.OP_TAKEOFF, "EK202", "Entry 2");

            HistoryPanel panel = new HistoryPanel(hm);
            panel.refreshHistory();
            panel.getRefreshButton().doClick();

            // Stack size and latest entry must remain untouched after displaying
            assertTrue(hm.getHistorySize() == 2,
                    "Displaying history must NOT remove or alter stack size");
            assertTrue(hm.getLatestHistory().contains("Entry 2"),
                    "Latest entry must remain Entry 2 after displaying");

            // Original undo behavior must remain functional
            String undone = hm.undoLatestHistory();
            assertTrue(undone.contains("Entry 2"), "Undo must pop Entry 2 (LIFO)");
            assertTrue(hm.getHistorySize() == 1, "Stack size must drop to 1 after undo");

            panel.refreshHistory();
            assertTrue(panel.getTableModel().getRowCount() == 1,
                    "Panel must show remaining 1 entry after undo");
            assertTrue("AI101".equals(panel.getTableModel().getValueAt(0, 3)),
                    "Remaining row must be Entry 1 (AI101)");
            passedCount++;
        });
    }

    private static void testDashboardIntegrationAndSharedReference() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Dashboard dashboard = new Dashboard();
            FlightRegistrationPanel regPanel = dashboard.getFlightRegistrationPanel();
            HistoryPanel historyPanel = dashboard.getHistoryPanel();
            HistoryManager sharedHm = dashboard.getHistoryManager();

            // 1. Register emergency landing flight via FlightRegistrationPanel
            regPanel.getFlightIdField().setText("EM777");
            regPanel.getAirlineField().setText("Vistara");
            regPanel.getOriginField().setText("London");
            regPanel.getDestinationField().setText("Mumbai");
            regPanel.getFlightTypeCombo().setSelectedItem("LANDING");
            regPanel.getRegisterButton().doClick();

            // 2. Declare emergency
            regPanel.getQueueFlightIdField().setText("EM777");
            regPanel.getEmergencyPrioritySpinner().setValue(10);
            regPanel.getAddEmergencyButton().doClick();

            // 3. Schedule via Dashboard
            dashboard.getScheduleButton().doClick();

            // 4. Complete via Dashboard
            dashboard.getCompleteFlightIdField().setText("EM777");
            dashboard.getCompleteButton().doClick();

            // Expect 4 history entries: REGISTERED, EMERGENCY (queued), EMERGENCY (scheduled), LANDING (completed)
            assertTrue(sharedHm.getHistorySize() == 4,
                    "Shared HistoryManager must contain all 4 lifecycle entries");
            assertTrue(historyPanel.getTableModel().getRowCount() == 4,
                    "Dashboard HistoryPanel must auto-refresh to show all 4 entries");
            assertTrue(String.valueOf(historyPanel.getTableModel().getValueAt(0, 4))
                    .contains("LANDING_COMPLETED"),
                    "Newest row in Dashboard HistoryPanel must be completion entry");
            assertTrue("REGISTERED".equals(historyPanel.getTableModel().getValueAt(3, 2)),
                    "Oldest row in Dashboard HistoryPanel must be registration entry");

            // Confirm shared reference preserved (direct push + refreshButton reflects immediately)
            sharedHm.addHistory(HistoryManager.OP_STATUS_UPDATED, "EM777", "Manual verification check");
            historyPanel.getRefreshButton().doClick();
            assertTrue(historyPanel.getTableModel().getRowCount() == 5,
                    "Direct push to Dashboard's HistoryManager must appear on HistoryPanel refresh");

            dashboard.dispose();
            passedCount++;
        });
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("Test failed: " + message);
        }
    }
}
