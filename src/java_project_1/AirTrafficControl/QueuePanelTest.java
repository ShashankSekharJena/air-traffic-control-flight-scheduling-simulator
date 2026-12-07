import javax.swing.SwingUtilities;

/**
 * Swing EDT test suite for QueuePanel and its Dashboard integration.
 */
public class QueuePanelTest {

    private static int passedCount = 0;

    public static void main(String[] args) throws Exception {
        System.out.println("Running QueuePanelTest...\n");

        testEmptyQueueDisplay();
        testEmergencyPriorityOrderingAndNoRemoval();
        testLandingAndTakeoffFIFODisplay();
        testQueueRefreshAfterInsertionAndScheduling();
        testDashboardIntegrationAndReferencePreservation();

        System.out.println("\nAll " + passedCount + " QueuePanelTest groups passed!");
    }

    private static void testEmptyQueueDisplay() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            EmergencyQueue eq = new EmergencyQueue();
            LandingQueue lq = new LandingQueue();
            TakeoffQueue tq = new TakeoffQueue();
            QueuePanel panel = new QueuePanel(eq, lq, tq);

            assertTrue(panel.getEmergencyTableModel().getRowCount() == 0,
                    "Emergency table must start with 0 rows");
            assertTrue(panel.getLandingTableModel().getRowCount() == 0,
                    "Landing table must start with 0 rows");
            assertTrue(panel.getTakeoffTableModel().getRowCount() == 0,
                    "Takeoff table must start with 0 rows");

            assertTrue(panel.getEmergencyEmptyLabel().getText().contains("No pending emergency"),
                    "Emergency empty-state message must be clear");
            assertTrue(panel.getLandingEmptyLabel().getText().contains("No waiting landing"),
                    "Landing empty-state message must be clear");
            assertTrue(panel.getTakeoffEmptyLabel().getText().contains("No waiting takeoff"),
                    "Takeoff empty-state message must be clear");
            passedCount++;
        });
    }

    private static void testEmergencyPriorityOrderingAndNoRemoval() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            EmergencyQueue eq = new EmergencyQueue();
            LandingQueue lq = new LandingQueue();
            TakeoffQueue tq = new TakeoffQueue();
            QueuePanel panel = new QueuePanel(eq, lq, tq);

            Flight low = new Flight("EM003", "SpiceJet", "Goa", "Mumbai", "LANDING", 3, "REGISTERED");
            Flight high = new Flight("EM010", "Air India", "London", "Mumbai", "LANDING", 10, "REGISTERED");
            Flight mid = new Flight("EM007", "Vistara", "Dubai", "Mumbai", "LANDING", 7, "REGISTERED");

            eq.addEmergency(low);
            eq.addEmergency(high);
            eq.addEmergency(mid);
            panel.refreshQueues();

            assertTrue(panel.getEmergencyTableModel().getRowCount() == 3,
                    "Emergency table must display all 3 flights");
            assertTrue("EM010".equals(panel.getEmergencyTableModel().getValueAt(0, 0)),
                    "Priority 10 emergency must be first row");
            assertTrue("EM007".equals(panel.getEmergencyTableModel().getValueAt(1, 0)),
                    "Priority 7 emergency must be second row");
            assertTrue("EM003".equals(panel.getEmergencyTableModel().getValueAt(2, 0)),
                    "Priority 3 emergency must be third row");
            assertTrue(eq.getQueueSize() == 3,
                    "Displaying EmergencyQueue must NOT remove any flights");
            passedCount++;
        });
    }

    private static void testLandingAndTakeoffFIFODisplay() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            EmergencyQueue eq = new EmergencyQueue();
            LandingQueue lq = new LandingQueue();
            TakeoffQueue tq = new TakeoffQueue();
            QueuePanel panel = new QueuePanel(eq, lq, tq);

            Flight l1 = new Flight("L101", "Air India", "Delhi", "Mumbai", "LANDING");
            Flight l2 = new Flight("L102", "IndiGo", "Pune", "Mumbai", "LANDING");
            Flight l3 = new Flight("L103", "Vistara", "Goa", "Mumbai", "LANDING");

            Flight t1 = new Flight("T201", "Emirates", "Mumbai", "Dubai", "TAKEOFF");
            Flight t2 = new Flight("T202", "Lufthansa", "Mumbai", "Frankfurt", "TAKEOFF");

            lq.addLandingRequest(l1);
            lq.addLandingRequest(l2);
            lq.addLandingRequest(l3);
            tq.addTakeoffRequest(t1);
            tq.addTakeoffRequest(t2);
            panel.refreshQueues();

            assertTrue(panel.getLandingTableModel().getRowCount() == 3, "Landing table must show 3 rows");
            assertTrue("L101".equals(panel.getLandingTableModel().getValueAt(0, 0)), "Landing row 0 must be L101");
            assertTrue("L102".equals(panel.getLandingTableModel().getValueAt(1, 0)), "Landing row 1 must be L102");
            assertTrue("L103".equals(panel.getLandingTableModel().getValueAt(2, 0)), "Landing row 2 must be L103");
            assertTrue(lq.getQueueSize() == 3, "Displaying LandingQueue must NOT remove flights");

            assertTrue(panel.getTakeoffTableModel().getRowCount() == 2, "Takeoff table must show 2 rows");
            assertTrue("T201".equals(panel.getTakeoffTableModel().getValueAt(0, 0)), "Takeoff row 0 must be T201");
            assertTrue("T202".equals(panel.getTakeoffTableModel().getValueAt(1, 0)), "Takeoff row 1 must be T202");
            assertTrue(tq.getQueueSize() == 2, "Displaying TakeoffQueue must NOT remove flights");
            passedCount++;
        });
    }

    private static void testQueueRefreshAfterInsertionAndScheduling() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            FlightManager fm = new FlightManager();
            LandingQueue lq = new LandingQueue();
            TakeoffQueue tq = new TakeoffQueue();
            EmergencyQueue eq = new EmergencyQueue();
            RunwayManager rm = new RunwayManager();
            HistoryManager hm = new HistoryManager();
            FlightSchedulingEngine engine = new FlightSchedulingEngine(fm, lq, tq, eq, rm, hm);

            QueuePanel panel = new QueuePanel(eq, lq, tq);

            Flight emergency = new Flight("EM911", "Air India", "London", "Mumbai", "LANDING", 10, "REGISTERED");
            Flight landing = new Flight("AI101", "IndiGo", "Delhi", "Mumbai", "LANDING");
            fm.registerFlight(emergency);
            fm.registerFlight(landing);

            eq.addEmergency(emergency);
            lq.addLandingRequest(landing);
            panel.refreshQueues();

            assertTrue("Pending: 1".equals(panel.getEmergencyStatusLabel().getText()),
                    "Emergency count label should show 1");
            assertTrue("Waiting: 1".equals(panel.getLandingStatusLabel().getText()),
                    "Landing count label should show 1");

            // Schedule emergency via engine, then refresh QueuePanel
            assertTrue(engine.scheduleNextFlight(), "Scheduling emergency should succeed");
            panel.refreshQueues();

            assertTrue(panel.getEmergencyTableModel().getRowCount() == 0,
                    "Emergency table must clear after scheduling");
            assertTrue(panel.getLandingTableModel().getRowCount() == 1,
                    "Landing table must still show AI101");
            passedCount++;
        });
    }

    private static void testDashboardIntegrationAndReferencePreservation() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Dashboard dashboard = new Dashboard();
            FlightRegistrationPanel regPanel = dashboard.getFlightRegistrationPanel();
            QueuePanel queuePanel = dashboard.getQueuePanel();

            // Register and queue a landing flight via FlightRegistrationPanel
            regPanel.getFlightIdField().setText("AI505");
            regPanel.getAirlineField().setText("Air India");
            regPanel.getOriginField().setText("Delhi");
            regPanel.getDestinationField().setText("Mumbai");
            regPanel.getFlightTypeCombo().setSelectedItem("LANDING");
            regPanel.getRegisterButton().doClick();

            regPanel.getQueueFlightIdField().setText("AI505");
            regPanel.getAddLandingButton().doClick();

            assertTrue(queuePanel.getLandingTableModel().getRowCount() == 1,
                    "Dashboard must auto-refresh QueuePanel after adding a request");
            assertTrue("1".equals(dashboard.getLandingCountValueLabel().getText()),
                    "Dashboard summary card must show 1 pending landing");

            // Schedule via Dashboard button and confirm queue clears & reference is preserved
            Flight registeredRef = dashboard.getFlightManager().searchFlight("AI505");
            dashboard.getScheduleButton().doClick();

            assertTrue(queuePanel.getLandingTableModel().getRowCount() == 0,
                    "Dashboard Schedule button must refresh QueuePanel to 0 rows");
            assertTrue(dashboard.getRunwayManager().getRunwayById("RWY-01").getAssignedFlight() == registeredRef,
                    "Original Flight reference must be preserved end-to-end");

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
