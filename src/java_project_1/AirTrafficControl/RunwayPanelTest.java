import javax.swing.SwingUtilities;

/**
 * Swing EDT test suite for RunwayPanel and its Dashboard integration.
 */
public class RunwayPanelTest {

    private static int passedCount = 0;

    public static void main(String[] args) throws Exception {
        System.out.println("Running RunwayPanelTest...\n");

        testAllThreeRunwaysInitiallyAvailable();
        testOccupiedRunwayStatusDisplay();
        testRunwayRefreshAfterCompletion();
        testDashboardIntegrationAndReferencePreservation();

        System.out.println("\nAll " + passedCount + " RunwayPanelTest groups passed!");
    }

    private static void testAllThreeRunwaysInitiallyAvailable() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            RunwayManager rm = new RunwayManager();
            RunwayPanel panel = new RunwayPanel(rm);

            assertTrue(panel.getCardCount() == 3, "RunwayPanel must display all 3 runway cards");
            assertTrue("Available Runways: 3 / 3".equals(panel.getSummaryLabel().getText()),
                    "Summary must show 3 / 3 available");

            String[] expectedIds = {"RWY-01", "RWY-02", "RWY-03"};
            for (int i = 0; i < 3; i++) {
                assertTrue(expectedIds[i].equals(panel.getRunwayIdLabel(i).getText()),
                        "Card " + i + " must show " + expectedIds[i]);
                assertTrue("AVAILABLE".equals(panel.getAvailabilityLabel(i).getText()),
                        expectedIds[i] + " must initially be AVAILABLE");
                assertTrue("None".equals(panel.getAssignedFlightLabel(i).getText()),
                        expectedIds[i] + " must initially have None assigned");
            }
            passedCount++;
        });
    }

    private static void testOccupiedRunwayStatusDisplay() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            FlightManager fm = new FlightManager();
            LandingQueue lq = new LandingQueue();
            TakeoffQueue tq = new TakeoffQueue();
            EmergencyQueue eq = new EmergencyQueue();
            RunwayManager rm = new RunwayManager();
            HistoryManager hm = new HistoryManager();
            FlightSchedulingEngine engine = new FlightSchedulingEngine(fm, lq, tq, eq, rm, hm);

            RunwayPanel panel = new RunwayPanel(rm);

            Flight f1 = new Flight("AI101", "Air India", "Delhi", "Mumbai", "LANDING");
            Flight f2 = new Flight("EK202", "Emirates", "Mumbai", "Dubai", "TAKEOFF");
            fm.registerFlight(f1);
            fm.registerFlight(f2);
            lq.addLandingRequest(f1);
            tq.addTakeoffRequest(f2);

            engine.scheduleNextFlight(); // AI101 -> RWY-01
            engine.scheduleNextFlight(); // EK202 -> RWY-02
            panel.refreshRunways();

            assertTrue("Available Runways: 1 / 3".equals(panel.getSummaryLabel().getText()),
                    "Summary must show 1 / 3 available");

            assertTrue("OCCUPIED".equals(panel.getAvailabilityLabel(0).getText()), "RWY-01 must be OCCUPIED");
            assertTrue(panel.getAssignedFlightLabel(0).getText().contains("AI101"),
                    "RWY-01 must show AI101");
            assertTrue("LANDING".equals(panel.getFlightTypeLabel(0).getText()),
                    "RWY-01 must show LANDING");

            assertTrue("OCCUPIED".equals(panel.getAvailabilityLabel(1).getText()), "RWY-02 must be OCCUPIED");
            assertTrue(panel.getAssignedFlightLabel(1).getText().contains("EK202"),
                    "RWY-02 must show EK202");
            assertTrue("TAKEOFF".equals(panel.getFlightTypeLabel(1).getText()),
                    "RWY-02 must show TAKEOFF");

            assertTrue("AVAILABLE".equals(panel.getAvailabilityLabel(2).getText()),
                    "RWY-03 must remain AVAILABLE");
            passedCount++;
        });
    }

    private static void testRunwayRefreshAfterCompletion() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            FlightManager fm = new FlightManager();
            LandingQueue lq = new LandingQueue();
            TakeoffQueue tq = new TakeoffQueue();
            EmergencyQueue eq = new EmergencyQueue();
            RunwayManager rm = new RunwayManager();
            HistoryManager hm = new HistoryManager();
            FlightSchedulingEngine engine = new FlightSchedulingEngine(fm, lq, tq, eq, rm, hm);

            RunwayPanel panel = new RunwayPanel(rm);

            Flight f1 = new Flight("AI101", "Air India", "Delhi", "Mumbai", "LANDING");
            fm.registerFlight(f1);
            lq.addLandingRequest(f1);
            engine.scheduleNextFlight();
            panel.refreshRunways();
            assertTrue("OCCUPIED".equals(panel.getAvailabilityLabel(0).getText()),
                    "RWY-01 must be OCCUPIED before completion");

            assertTrue(engine.completeFlight("AI101"), "Completing AI101 should succeed");
            panel.refreshRunways();

            assertTrue("AVAILABLE".equals(panel.getAvailabilityLabel(0).getText()),
                    "RWY-01 must return to AVAILABLE after completion");
            assertTrue("None".equals(panel.getAssignedFlightLabel(0).getText()),
                    "RWY-01 assigned flight must clear to None");
            assertTrue("Available Runways: 3 / 3".equals(panel.getSummaryLabel().getText()),
                    "Summary must return to 3 / 3 available");
            passedCount++;
        });
    }

    private static void testDashboardIntegrationAndReferencePreservation() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Dashboard dashboard = new Dashboard();
            FlightRegistrationPanel regPanel = dashboard.getFlightRegistrationPanel();
            RunwayPanel runwayPanel = dashboard.getRunwayPanel();

            // Register and queue takeoff flight EK777
            regPanel.getFlightIdField().setText("EK777");
            regPanel.getAirlineField().setText("Emirates");
            regPanel.getOriginField().setText("Mumbai");
            regPanel.getDestinationField().setText("Dubai");
            regPanel.getFlightTypeCombo().setSelectedItem("TAKEOFF");
            regPanel.getRegisterButton().doClick();

            regPanel.getQueueFlightIdField().setText("EK777");
            regPanel.getAddTakeoffButton().doClick();

            Flight originalRef = dashboard.getFlightManager().searchFlight("EK777");

            // Schedule via Dashboard button
            dashboard.getScheduleButton().doClick();

            assertTrue("OCCUPIED".equals(runwayPanel.getAvailabilityLabel(0).getText()),
                    "Dashboard Schedule must refresh RunwayPanel RWY-01 to OCCUPIED");
            assertTrue("2 / 3".equals(dashboard.getAvailableRunwaysValueLabel().getText()),
                    "Dashboard summary card must show 2 / 3 available runways");
            assertTrue(dashboard.getRunwayManager().getRunwayById("RWY-01").getAssignedFlight() == originalRef,
                    "Original Flight reference must be preserved on RWY-01");

            // Complete via Dashboard controls
            dashboard.getCompleteFlightIdField().setText("EK777");
            dashboard.getCompleteButton().doClick();

            assertTrue("AVAILABLE".equals(runwayPanel.getAvailabilityLabel(0).getText()),
                    "Dashboard Complete must refresh RunwayPanel RWY-01 to AVAILABLE");
            assertTrue("3 / 3".equals(dashboard.getAvailableRunwaysValueLabel().getText()),
                    "Dashboard summary card must return to 3 / 3 available runways");
            assertTrue("TAKEOFF_COMPLETED".equals(originalRef.getFlightStatus()),
                    "Original Flight status must update to TAKEOFF_COMPLETED");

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
