import javax.swing.SwingUtilities;

/**
 * End-to-end Swing EDT integration test suite verifying Dashboard,
 * FlightRegistrationPanel, QueuePanel, RunwayPanel, HistoryPanel,
 * FlightSchedulingEngine, and shared backend references.
 */
public class DashboardIntegrationTest {

    private static int passedCount = 0;

    public static void main(String[] args) throws Exception {
        System.out.println("Running DashboardIntegrationTest...\n");

        testDashboardInitializesAndAllPanelsPresent();
        testEmptyAndErrorControlsDoNotMutateState();
        testRegistrationUpdatesAllRelevantPanelsAndSummary();
        testEmergencyPriorityAndAlternatingSchedulingEndToEnd();
        testCompletionReleasesRunwayUpdatesStatusHistoryAndSummary();
        testManualRefreshDashboardButton();

        System.out.println("\nAll " + passedCount + " DashboardIntegrationTest groups passed!");
    }

    private static void testDashboardInitializesAndAllPanelsPresent() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Dashboard dashboard = new Dashboard();

            assertTrue(dashboard.getFlightRegistrationPanel() != null,
                    "FlightRegistrationPanel must be present");
            assertTrue(dashboard.getQueuePanel() != null,
                    "QueuePanel must be present");
            assertTrue(dashboard.getRunwayPanel() != null,
                    "RunwayPanel must be present");
            assertTrue(dashboard.getHistoryPanel() != null,
                    "HistoryPanel must be present");

            assertTrue("0".equals(dashboard.getTotalFlightsValueLabel().getText()),
                    "Initial registered flights card must be 0");
            assertTrue("0".equals(dashboard.getWaitingInQueuesValueLabel().getText()),
                    "Initial waiting in queues card must be 0");
            assertTrue("0".equals(dashboard.getUsingRunwaysValueLabel().getText()),
                    "Initial using runways card must be 0");
            assertTrue("3 / 3".equals(dashboard.getAvailableRunwaysValueLabel().getText()),
                    "Initial available runways card must be 3 / 3");
            assertTrue("0".equals(dashboard.getCompletedFlightsValueLabel().getText()),
                    "Initial completed flights card must be 0");

            dashboard.dispose();
            passedCount++;
        });
    }

    private static void testEmptyAndErrorControlsDoNotMutateState() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Dashboard dashboard = new Dashboard();

            // Schedule on empty queues
            dashboard.getScheduleButton().doClick();
            assertTrue(dashboard.getStatusMessageLabel().getText().contains("No pending flights"),
                    "Empty-queue schedule must show clear message");
            assertTrue(dashboard.getHistoryManager().isEmpty(),
                    "Failed schedule must not add history entries");

            // Complete with blank ID
            dashboard.getCompleteFlightIdField().setText("   ");
            dashboard.getCompleteButton().doClick();
            assertTrue(dashboard.getStatusMessageLabel().getText().contains("Invalid Flight ID"),
                    "Blank Flight ID completion must show Invalid Flight ID message");

            // Complete unknown flight
            dashboard.getCompleteFlightIdField().setText("NOPE99");
            dashboard.getCompleteButton().doClick();
            assertTrue(dashboard.getStatusMessageLabel().getText().contains("Unknown Flight ID"),
                    "Unknown flight completion must show Unknown Flight ID message");
            assertTrue(dashboard.getHistoryManager().isEmpty(),
                    "Failed completion must not add history entries");

            dashboard.dispose();
            passedCount++;
        });
    }

    private static void testRegistrationUpdatesAllRelevantPanelsAndSummary() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Dashboard dashboard = new Dashboard();
            FlightRegistrationPanel reg = dashboard.getFlightRegistrationPanel();

            registerFlight(reg, "AI101", "Air India", "Delhi", "Mumbai", "LANDING");
            assertTrue("1".equals(dashboard.getTotalFlightsValueLabel().getText()),
                    "Registered summary card must update to 1");
            assertTrue(reg.getTableModel().getRowCount() == 1,
                    "Registration table must show 1 row");
            assertTrue(dashboard.getHistoryPanel().getTableModel().getRowCount() == 1,
                    "HistoryPanel must reflect registration immediately");

            // Completing registered-but-not-in-progress flight shows specific feedback
            dashboard.getCompleteFlightIdField().setText("AI101");
            dashboard.getCompleteButton().doClick();
            assertTrue(dashboard.getStatusMessageLabel().getText().contains("not currently in progress"),
                    "Completing registered-only flight must report not currently in progress");

            dashboard.dispose();
            passedCount++;
        });
    }

    private static void testEmergencyPriorityAndAlternatingSchedulingEndToEnd() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Dashboard dashboard = new Dashboard();
            FlightRegistrationPanel reg = dashboard.getFlightRegistrationPanel();
            QueuePanel queuePanel = dashboard.getQueuePanel();
            RunwayPanel runwayPanel = dashboard.getRunwayPanel();

            // Register normal landing, takeoff, low emergency, high emergency
            registerFlight(reg, "AI101", "Air India", "Delhi", "Mumbai", "LANDING");
            registerFlight(reg, "EK202", "Emirates", "Mumbai", "Dubai", "TAKEOFF");
            registerFlight(reg, "EM003", "SpiceJet", "Goa", "Mumbai", "LANDING");
            registerFlight(reg, "EM010", "Vistara", "London", "Mumbai", "LANDING");

            // Queue all 4
            reg.getQueueFlightIdField().setText("AI101");
            reg.getAddLandingButton().doClick();

            reg.getQueueFlightIdField().setText("EK202");
            reg.getAddTakeoffButton().doClick();

            reg.getQueueFlightIdField().setText("EM003");
            reg.getEmergencyPrioritySpinner().setValue(3);
            reg.getAddEmergencyButton().doClick();

            reg.getQueueFlightIdField().setText("EM010");
            reg.getEmergencyPrioritySpinner().setValue(10);
            reg.getAddEmergencyButton().doClick();

            // Verify summary & queue panels
            assertTrue("4".equals(dashboard.getTotalFlightsValueLabel().getText()), "4 registered");
            assertTrue("4".equals(dashboard.getWaitingInQueuesValueLabel().getText()), "4 waiting in queues");
            assertTrue("2".equals(dashboard.getEmergencyCountValueLabel().getText()), "2 pending emergencies");
            assertTrue(queuePanel.getEmergencyTableModel().getRowCount() == 2,
                    "Emergency table must show 2 rows");
            assertTrue("EM010".equals(queuePanel.getEmergencyTableModel().getValueAt(0, 0)),
                    "Priority 10 EM010 must be at top of EmergencyQueue");

            // Preserve original references
            Flight em010Ref = dashboard.getFlightManager().searchFlight("EM010");
            Flight em003Ref = dashboard.getFlightManager().searchFlight("EM003");
            Flight ai101Ref = dashboard.getFlightManager().searchFlight("AI101");

            // Schedule 1 -> EM010 (highest emergency) to RWY-01
            dashboard.getScheduleButton().doClick();
            assertTrue(dashboard.getRunwayManager().getRunwayById("RWY-01").getAssignedFlight() == em010Ref,
                    "RWY-01 must receive highest-priority emergency EM010 with preserved reference");
            assertTrue("OCCUPIED".equals(runwayPanel.getAvailabilityLabel(0).getText()),
                    "RunwayPanel RWY-01 must show OCCUPIED");
            assertTrue("1".equals(dashboard.getUsingRunwaysValueLabel().getText()),
                    "Using runways card must show 1");

            // Schedule 2 -> EM003 (next emergency) to RWY-02
            dashboard.getScheduleButton().doClick();
            assertTrue(dashboard.getRunwayManager().getRunwayById("RWY-02").getAssignedFlight() == em003Ref,
                    "RWY-02 must receive second emergency EM003");

            // Schedule 3 -> AI101 (normal landing) to RWY-03
            dashboard.getScheduleButton().doClick();
            assertTrue(dashboard.getRunwayManager().getRunwayById("RWY-03").getAssignedFlight() == ai101Ref,
                    "RWY-03 must receive normal landing AI101");
            assertTrue("0 / 3".equals(dashboard.getAvailableRunwaysValueLabel().getText()),
                    "Available runways must be 0 / 3");
            assertTrue("3".equals(dashboard.getUsingRunwaysValueLabel().getText()),
                    "Using runways must be 3");

            // Schedule 4 -> all runways occupied; EK202 must remain in TakeoffQueue
            dashboard.getScheduleButton().doClick();
            assertTrue(dashboard.getStatusMessageLabel().getText().contains("All runways are currently occupied"),
                    "Full runways must report clear message");
            assertTrue(queuePanel.getTakeoffTableModel().getRowCount() == 1,
                    "EK202 must remain in TakeoffQueue when all runways are occupied");

            dashboard.dispose();
            passedCount++;
        });
    }

    private static void testCompletionReleasesRunwayUpdatesStatusHistoryAndSummary() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Dashboard dashboard = new Dashboard();
            FlightRegistrationPanel reg = dashboard.getFlightRegistrationPanel();
            RunwayPanel runwayPanel = dashboard.getRunwayPanel();
            HistoryPanel historyPanel = dashboard.getHistoryPanel();

            registerFlight(reg, "EM911", "Air India", "Paris", "Mumbai", "LANDING");
            reg.getQueueFlightIdField().setText("EM911");
            reg.getEmergencyPrioritySpinner().setValue(10);
            reg.getAddEmergencyButton().doClick();

            Flight em911Ref = dashboard.getFlightManager().searchFlight("EM911");
            dashboard.getScheduleButton().doClick();
            assertTrue("EMERGENCY_IN_PROGRESS".equals(em911Ref.getFlightStatus()),
                    "Scheduled emergency must be EMERGENCY_IN_PROGRESS");

            // Complete via Dashboard controls
            dashboard.getCompleteFlightIdField().setText("EM911");
            dashboard.getCompleteButton().doClick();

            assertTrue(dashboard.getRunwayManager().getRunwayById("RWY-01").isAvailable(),
                    "RWY-01 must be released after completion");
            assertTrue("AVAILABLE".equals(runwayPanel.getAvailabilityLabel(0).getText()),
                    "RunwayPanel RWY-01 must refresh to AVAILABLE");
            assertTrue("LANDING_COMPLETED".equals(em911Ref.getFlightStatus()),
                    "Original Flight status must update to LANDING_COMPLETED");
            assertTrue("0".equals(dashboard.getUsingRunwaysValueLabel().getText()),
                    "Using runways card must return to 0");
            assertTrue("3 / 3".equals(dashboard.getAvailableRunwaysValueLabel().getText()),
                    "Available runways card must return to 3 / 3");
            assertTrue("1".equals(dashboard.getCompletedFlightsValueLabel().getText()),
                    "Completed flights card must update to 1");
            assertTrue(String.valueOf(historyPanel.getTableModel().getValueAt(0, 4))
                    .contains("LANDING_COMPLETED"),
                    "HistoryPanel newest row must record LANDING_COMPLETED");
            assertTrue("LANDING_COMPLETED".equals(String.valueOf(reg.getTableModel().getValueAt(0, 6))),
                    "Registration table status must update to LANDING_COMPLETED");

            dashboard.dispose();
            passedCount++;
        });
    }

    private static void testManualRefreshDashboardButton() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Dashboard dashboard = new Dashboard();

            // Mutate shared backend directly, then click Refresh Dashboard
            Flight directFlight = new Flight("LH888", "Lufthansa", "Mumbai", "Frankfurt", "TAKEOFF");
            dashboard.getFlightManager().registerFlight(directFlight);
            dashboard.getTakeoffQueue().addTakeoffRequest(directFlight);
            dashboard.getHistoryManager().addHistory(
                    HistoryManager.OP_TAKEOFF, "LH888", "Direct backend takeoff request");

            dashboard.getRefreshButton().doClick();

            assertTrue("1".equals(dashboard.getTotalFlightsValueLabel().getText()),
                    "Manual refresh must update registered flights card");
            assertTrue("1".equals(dashboard.getWaitingInQueuesValueLabel().getText()),
                    "Manual refresh must update waiting in queues card");
            assertTrue(dashboard.getFlightRegistrationPanel().getTableModel().getRowCount() == 1,
                    "Manual refresh must update registration table");
            assertTrue(dashboard.getQueuePanel().getTakeoffTableModel().getRowCount() == 1,
                    "Manual refresh must update queue panel");
            assertTrue(dashboard.getHistoryPanel().getTableModel().getRowCount() == 1,
                    "Manual refresh must update history panel");

            dashboard.dispose();
            passedCount++;
        });
    }

    private static void registerFlight(FlightRegistrationPanel reg, String id, String airline,
                                       String origin, String dest, String type) {
        reg.getFlightIdField().setText(id);
        reg.getAirlineField().setText(airline);
        reg.getOriginField().setText(origin);
        reg.getDestinationField().setText(dest);
        reg.getFlightTypeCombo().setSelectedItem(type);
        reg.getPrioritySpinner().setValue(0);
        reg.getRegisterButton().doClick();
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("Test failed: " + message);
        }
    }
}
