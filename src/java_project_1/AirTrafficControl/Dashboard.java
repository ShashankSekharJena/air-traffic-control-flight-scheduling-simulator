import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Day 3 — Task 1: Main Java Swing Dashboard for the Air Traffic Control
 * & Flight Scheduling Simulator.
 *
 * Uses a dark aviation-inspired theme, one shared set of backend managers/queues,
 * reusable component styling helpers, CardLayout navigation, and placeholder sections
 * ready to be expanded with full interactive panels in upcoming tasks.
 */
public class Dashboard extends JFrame {

    // --- Dark Aviation Theme Color Palette ---
    private static final Color BG_DARK = Color.decode("#101820");
    private static final Color PANEL_BG = Color.decode("#192630");
    private static final Color SECONDARY_BG = Color.decode("#223541");
    private static final Color ACCENT_TEAL = Color.decode("#00BFA6");
    private static final Color EMERGENCY_RED = Color.decode("#FF5252");
    private static final Color AVAILABLE_GREEN = Color.decode("#4CAF50");
    private static final Color OCCUPIED_ORANGE = Color.decode("#FF9800");
    private static final Color TEXT_PRIMARY = Color.decode("#FFFFFF");
    private static final Color TEXT_SECONDARY = Color.decode("#B0BEC5");
    private static final Color BORDER_SUBTLE = Color.decode("#2C4250");

    // --- Fonts ---
    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    private static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_SECTION_TITLE = new Font("Segoe UI", Font.BOLD, 15);
    private static final Font FONT_CARD_VALUE = new Font("Segoe UI", Font.BOLD, 22);
    private static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FONT_MONO = new Font("Consolas", Font.PLAIN, 12);

    // --- CardLayout Section Keys ---
    private static final String CARD_OVERVIEW = "OVERVIEW";
    private static final String CARD_FLIGHTS = "FLIGHTS";
    private static final String CARD_QUEUES = "QUEUES";
    private static final String CARD_RUNWAYS = "RUNWAYS";
    private static final String CARD_HISTORY = "HISTORY";

    // --- Shared Backend Instances (No Duplicates) ---
    private final FlightManager flightManager;
    private final LandingQueue landingQueue;
    private final TakeoffQueue takeoffQueue;
    private final EmergencyQueue emergencyQueue;
    private final RunwayManager runwayManager;
    private final HistoryManager historyManager;
    private final FlightSchedulingEngine schedulingEngine;

    // --- Header & Summary Card Labels ---
    private JLabel clockLabel;
    private JLabel totalFlightsValueLabel;
    private JLabel waitingInQueuesValueLabel;
    private JLabel usingRunwaysValueLabel;
    private JLabel completedFlightsValueLabel;
    private JLabel emergencyCountValueLabel;
    private JLabel landingCountValueLabel;
    private JLabel takeoffCountValueLabel;
    private JLabel availableRunwaysValueLabel;

    // --- Navigation & CardLayout ---
    private CardLayout contentCardLayout;
    private JPanel contentCardPanel;
    private JButton navOverviewBtn;
    private JButton navFlightsBtn;
    private JButton navQueuesBtn;
    private JButton navRunwaysBtn;
    private JButton navHistoryBtn;

    // --- Section & Placeholder Components ---
    private FlightRegistrationPanel flightRegistrationPanel;
    private QueuePanel queuePanel;
    private RunwayPanel runwayPanel;
    private HistoryPanel historyPanel;
    private DefaultTableModel flightsTableModel;
    private JLabel emergencyQueueSummaryLabel;
    private JLabel landingQueueSummaryLabel;
    private JLabel takeoffQueueSummaryLabel;
    private JLabel[] runwayStatusLabels;
    private JTextArea historyPreviewArea;

    // --- Control Section Components ---
    private JButton scheduleButton;
    private JButton completeButton;
    private JButton refreshButton;
    private JTextField completeFlightIdField;
    private JLabel statusMessageLabel;
    private Timer clockTimer;

    /**
     * Initializes shared backend instances and builds the dashboard UI.
     */
    public Dashboard() {
        this.flightManager = new FlightManager();
        this.landingQueue = new LandingQueue();
        this.takeoffQueue = new TakeoffQueue();
        this.emergencyQueue = new EmergencyQueue();
        this.runwayManager = new RunwayManager();
        this.historyManager = new HistoryManager();
        this.schedulingEngine = new FlightSchedulingEngine(
                flightManager, landingQueue, takeoffQueue,
                emergencyQueue, runwayManager, historyManager);

        initializeWindow();
        buildDashboardLayout();
        startClock();
        refreshDashboard();
        showSection(CARD_OVERVIEW, navOverviewBtn);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                Dashboard dashboard = new Dashboard();
                dashboard.setVisible(true);
            }
        });
    }

    /**
     * Configures main JFrame properties.
     */
    private void initializeWindow() {
        setTitle("Air Traffic Control System - Operations Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int width = Math.min(1280, Math.max(1024, screen.width - 40));
        int height = Math.min(860, Math.max(660, screen.height - 60));
        setSize(width, height);
        setMinimumSize(new Dimension(960, 620));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_DARK);
        setLayout(new BorderLayout(0, 10));
    }

    /**
     * Assembles Header, Summary Cards, Navigation, Main Content (CardLayout), and Control Bar.
     */
    private void buildDashboardLayout() {
        JPanel topContainer = new JPanel(new BorderLayout(0, 12));
        topContainer.setBackground(BG_DARK);
        topContainer.setBorder(new EmptyBorder(14, 16, 0, 16));

        topContainer.add(createHeaderPanel(), BorderLayout.NORTH);
        topContainer.add(createSummaryAndNavPanel(), BorderLayout.CENTER);
        add(topContainer, BorderLayout.NORTH);

        contentCardLayout = new CardLayout();
        contentCardPanel = new JPanel(contentCardLayout);
        contentCardPanel.setBackground(BG_DARK);
        contentCardPanel.setBorder(new EmptyBorder(0, 16, 0, 16));

        contentCardPanel.add(createOverviewScrollPane(), CARD_OVERVIEW);
        flightRegistrationPanel = new FlightRegistrationPanel(
                flightManager,
                landingQueue,
                takeoffQueue,
                emergencyQueue,
                historyManager,
                schedulingEngine,
                this::refreshDashboard);
        contentCardPanel.add(flightRegistrationPanel, CARD_FLIGHTS);
        queuePanel = new QueuePanel(emergencyQueue, landingQueue, takeoffQueue);
        contentCardPanel.add(queuePanel, CARD_QUEUES);
        runwayPanel = new RunwayPanel(runwayManager);
        contentCardPanel.add(runwayPanel, CARD_RUNWAYS);
        historyPanel = new HistoryPanel(historyManager);
        contentCardPanel.add(historyPanel, CARD_HISTORY);

        add(contentCardPanel, BorderLayout.CENTER);
        add(createControlBarPanel(), BorderLayout.SOUTH);
    }

    /**
     * Creates the top header banner with title, subtitle, and live system clock.
     */
    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PANEL_BG);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, ACCENT_TEAL),
                new EmptyBorder(14, 18, 14, 18)));

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 3));
        titleBox.setOpaque(false);

        JLabel titleLabel = new JLabel("AIR TRAFFIC CONTROL SYSTEM");
        titleLabel.setFont(FONT_TITLE);
        titleLabel.setForeground(TEXT_PRIMARY);

        JLabel subtitleLabel = new JLabel("Flight Scheduling & Runway Management Simulator");
        subtitleLabel.setFont(FONT_SUBTITLE);
        subtitleLabel.setForeground(TEXT_SECONDARY);

        titleBox.add(titleLabel);
        titleBox.add(subtitleLabel);

        clockLabel = new JLabel("", SwingConstants.RIGHT);
        clockLabel.setFont(FONT_BOLD);
        clockLabel.setForeground(ACCENT_TEAL);
        updateClockText();

        header.add(titleBox, BorderLayout.WEST);
        header.add(clockLabel, BorderLayout.EAST);
        return header;
    }

    /**
     * Combines the live summary metric cards and the section navigation bar.
     */
    private JPanel createSummaryAndNavPanel() {
        JPanel container = new JPanel(new BorderLayout(0, 10));
        container.setBackground(BG_DARK);

        JPanel cardsGrid = new JPanel(new GridLayout(2, 4, 12, 8));
        cardsGrid.setBackground(BG_DARK);

        totalFlightsValueLabel = new JLabel("0");
        waitingInQueuesValueLabel = new JLabel("0");
        usingRunwaysValueLabel = new JLabel("0");
        availableRunwaysValueLabel = new JLabel("3 / 3");
        emergencyCountValueLabel = new JLabel("0");
        landingCountValueLabel = new JLabel("0");
        takeoffCountValueLabel = new JLabel("0");
        completedFlightsValueLabel = new JLabel("0");

        cardsGrid.add(createSummaryCard("REGISTERED FLIGHTS", totalFlightsValueLabel, ACCENT_TEAL));
        cardsGrid.add(createSummaryCard("WAITING IN QUEUES", waitingInQueuesValueLabel, OCCUPIED_ORANGE));
        cardsGrid.add(createSummaryCard("USING RUNWAYS", usingRunwaysValueLabel, OCCUPIED_ORANGE));
        cardsGrid.add(createSummaryCard("AVAILABLE RUNWAYS", availableRunwaysValueLabel, AVAILABLE_GREEN));
        cardsGrid.add(createSummaryCard("PENDING EMERGENCIES", emergencyCountValueLabel, EMERGENCY_RED));
        cardsGrid.add(createSummaryCard("LANDING REQUESTS", landingCountValueLabel, ACCENT_TEAL));
        cardsGrid.add(createSummaryCard("TAKEOFF REQUESTS", takeoffCountValueLabel, OCCUPIED_ORANGE));
        cardsGrid.add(createSummaryCard("COMPLETED FLIGHTS", completedFlightsValueLabel, AVAILABLE_GREEN));

        JPanel navBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        navBar.setBackground(PANEL_BG);
        navBar.setBorder(BorderFactory.createLineBorder(BORDER_SUBTLE));

        navOverviewBtn = createNavButton("Operations Overview", CARD_OVERVIEW);
        navFlightsBtn = createNavButton("Flights", CARD_FLIGHTS);
        navQueuesBtn = createNavButton("Queues", CARD_QUEUES);
        navRunwaysBtn = createNavButton("Runways", CARD_RUNWAYS);
        navHistoryBtn = createNavButton("History", CARD_HISTORY);

        navBar.add(navOverviewBtn);
        navBar.add(navFlightsBtn);
        navBar.add(navQueuesBtn);
        navBar.add(navRunwaysBtn);
        navBar.add(navHistoryBtn);

        container.add(cardsGrid, BorderLayout.NORTH);
        container.add(navBar, BorderLayout.SOUTH);
        return container;
    }

    /**
     * Wraps the Overview panel in a vertical JScrollPane so all sections remain
     * visible and scrollable even on smaller laptop screens.
     */
    private JScrollPane createOverviewScrollPane() {
        JPanel overview = createOverviewPanel();
        JScrollPane scrollPane = new JScrollPane(overview);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(BG_DARK);
        return scrollPane;
    }

    /**
     * Builds the main Overview screen using GridBagLayout with panels
     * for Flight Operations, Queues, Runways, and Operation History.
     */
    private JPanel createOverviewPanel() {
        ScrollablePanel overview = new ScrollablePanel(new GridBagLayout());
        overview.setBackground(BG_DARK);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 0, 12, 12);

        // Top-left: Flight Operations Table
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.62;
        gbc.weighty = 0.58;
        JPanel flightsBox = createFlightsPlaceholderPanel();
        flightsBox.setPreferredSize(new Dimension(0, 240));
        overview.add(flightsBox, gbc);

        // Top-right: Queues Overview (Emergency, Landing, Takeoff)
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 0.38;
        gbc.insets = new Insets(0, 0, 12, 0);
        JPanel queuesBox = createQueuesPlaceholderPanel();
        queuesBox.setPreferredSize(new Dimension(0, 240));
        overview.add(queuesBox, gbc);

        // Bottom-left: Runway Status
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.62;
        gbc.weighty = 0.42;
        gbc.insets = new Insets(0, 0, 0, 12);
        JPanel runwaysBox = createRunwaysPlaceholderPanel();
        runwaysBox.setPreferredSize(new Dimension(0, 170));
        overview.add(runwaysBox, gbc);

        // Bottom-right: Operation History
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.weightx = 0.38;
        gbc.insets = new Insets(0, 0, 0, 0);
        JPanel historyBox = createHistoryPlaceholderPanel();
        historyBox.setPreferredSize(new Dimension(0, 170));
        overview.add(historyBox, gbc);

        return overview;
    }

    /**
     * JPanel implementing Scrollable to track viewport width cleanly inside JScrollPane.
     */
    private static class ScrollablePanel extends JPanel implements Scrollable {
        ScrollablePanel(java.awt.LayoutManager layout) {
            super(layout);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 64;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            if (getParent() instanceof javax.swing.JViewport) {
                return getParent().getHeight() > getPreferredSize().height;
            }
            return false;
        }
    }

    private JPanel createFlightsPlaceholderPanel() {
        JPanel panel = createSectionContainer("FLIGHT OPERATIONS TABLE", "Live view of registered flights across all operations", ACCENT_TEAL);

        String[] columns = {"Flight ID", "Airline", "Origin", "Destination", "Type", "Priority", "Status"};
        flightsTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable flightsTable = new JTable(flightsTableModel);
        styleTable(flightsTable);

        JScrollPane scrollPane = new JScrollPane(flightsTable);
        scrollPane.getViewport().setBackground(SECONDARY_BG);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_SUBTLE));

        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createQueuesPlaceholderPanel() {
        JPanel panel = createSectionContainer("ACTIVE QUEUES", "Emergency PriorityQueue, Landing Queue & Takeoff Queue", OCCUPIED_ORANGE);

        JPanel stack = new JPanel(new GridLayout(3, 1, 0, 10));
        stack.setOpaque(false);

        emergencyQueueSummaryLabel = new JLabel("Pending: 0 flights");
        landingQueueSummaryLabel = new JLabel("Waiting: 0 flights");
        takeoffQueueSummaryLabel = new JLabel("Waiting: 0 flights");

        stack.add(createQueueMiniCard("EMERGENCY QUEUE (PriorityQueue)", emergencyQueueSummaryLabel, EMERGENCY_RED));
        stack.add(createQueueMiniCard("LANDING QUEUE (FIFO)", landingQueueSummaryLabel, ACCENT_TEAL));
        stack.add(createQueueMiniCard("TAKEOFF QUEUE (FIFO)", takeoffQueueSummaryLabel, OCCUPIED_ORANGE));

        panel.add(stack, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createRunwaysPlaceholderPanel() {
        JPanel panel = createSectionContainer("RUNWAY STATUS", "RWY-01, RWY-02, RWY-03 live occupancy", AVAILABLE_GREEN);

        int total = runwayManager.getTotalRunways();
        JPanel grid = new JPanel(new GridLayout(1, total, 12, 0));
        grid.setOpaque(false);

        runwayStatusLabels = new JLabel[total];
        for (int i = 0; i < total; i++) {
            String runwayId = String.format("RWY-%02d", i + 1);
            JPanel card = new JPanel(new BorderLayout(0, 8));
            card.setBackground(SECONDARY_BG);
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER_SUBTLE),
                    new EmptyBorder(12, 12, 12, 12)));

            JLabel idLabel = new JLabel(runwayId);
            idLabel.setFont(FONT_SECTION_TITLE);
            idLabel.setForeground(TEXT_PRIMARY);

            JLabel statusLabel = new JLabel("AVAILABLE");
            statusLabel.setFont(FONT_BODY);
            statusLabel.setForeground(AVAILABLE_GREEN);
            runwayStatusLabels[i] = statusLabel;

            card.add(idLabel, BorderLayout.NORTH);
            card.add(statusLabel, BorderLayout.CENTER);
            grid.add(card);
        }

        panel.add(grid, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createHistoryPlaceholderPanel() {
        JPanel panel = createSectionContainer("OPERATION HISTORY", "Recent Stack (LIFO) entries", TEXT_SECONDARY);

        historyPreviewArea = new JTextArea();
        historyPreviewArea.setEditable(false);
        historyPreviewArea.setBackground(SECONDARY_BG);
        historyPreviewArea.setForeground(TEXT_PRIMARY);
        historyPreviewArea.setFont(FONT_MONO);
        historyPreviewArea.setLineWrap(true);
        historyPreviewArea.setWrapStyleWord(true);
        historyPreviewArea.setBorder(new EmptyBorder(8, 10, 8, 10));

        JScrollPane scrollPane = new JScrollPane(historyPreviewArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_SUBTLE));

        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Creates the bottom control bar with Schedule Next, Complete Flight, Refresh, and status text.
     */
    private JPanel createControlBarPanel() {
        JPanel footer = new JPanel(new BorderLayout(12, 0));
        footer.setBackground(PANEL_BG);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_SUBTLE),
                new EmptyBorder(10, 16, 10, 16)));

        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actionsPanel.setOpaque(false);

        scheduleButton = createStyledButton("Schedule Next Flight", ACCENT_TEAL, BG_DARK);
        scheduleButton.addActionListener(e -> handleScheduleNextFlight());

        JLabel completeLabel = new JLabel("Flight ID:");
        completeLabel.setFont(FONT_BOLD);
        completeLabel.setForeground(TEXT_SECONDARY);

        completeFlightIdField = new JTextField(10);
        completeFlightIdField.setBackground(SECONDARY_BG);
        completeFlightIdField.setForeground(TEXT_PRIMARY);
        completeFlightIdField.setCaretColor(ACCENT_TEAL);
        completeFlightIdField.setFont(FONT_BODY);
        completeFlightIdField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SUBTLE),
                new EmptyBorder(6, 8, 6, 8)));

        completeButton = createStyledButton("Complete Flight", OCCUPIED_ORANGE, BG_DARK);
        completeButton.addActionListener(e -> handleCompleteFlight());

        refreshButton = createStyledButton("Refresh Dashboard", SECONDARY_BG, TEXT_PRIMARY);
        refreshButton.addActionListener(e -> {
            refreshDashboard();
            setStatusMessage("Dashboard refreshed.", ACCENT_TEAL);
        });

        actionsPanel.add(scheduleButton);
        actionsPanel.add(completeLabel);
        actionsPanel.add(completeFlightIdField);
        actionsPanel.add(completeButton);
        actionsPanel.add(refreshButton);

        statusMessageLabel = new JLabel("System Ready — Use controls or switch sections above.", SwingConstants.RIGHT);
        statusMessageLabel.setFont(FONT_BODY);
        statusMessageLabel.setForeground(TEXT_SECONDARY);

        footer.add(actionsPanel, BorderLayout.WEST);
        footer.add(statusMessageLabel, BorderLayout.CENTER);
        return footer;
    }

    // --- Event Handlers ---

    private void handleScheduleNextFlight() {
        try {
            boolean scheduled = schedulingEngine.scheduleNextFlight();
            refreshDashboard();
            if (scheduled) {
                setStatusMessage("Scheduled next flight: " + historyManager.getLatestHistory(), AVAILABLE_GREEN);
            } else if (runwayManager.getAvailableRunways() == 0) {
                setStatusMessage("All runways are currently occupied. Complete a flight first.", OCCUPIED_ORANGE);
            } else {
                setStatusMessage("No pending flights in Emergency, Landing, or Takeoff queues.", TEXT_SECONDARY);
            }
        } catch (Exception ex) {
            setStatusMessage("Error while scheduling: " + ex.getMessage(), EMERGENCY_RED);
        }
    }

    private void handleCompleteFlight() {
        String flightId = completeFlightIdField.getText().trim();
        if (flightId.isEmpty()) {
            setStatusMessage("Invalid Flight ID: Enter a Flight ID before clicking Complete Flight.", OCCUPIED_ORANGE);
            return;
        }

        try {
            boolean completed = schedulingEngine.completeFlight(flightId);
            refreshDashboard();
            if (completed) {
                completeFlightIdField.setText("");
                setStatusMessage("Completed: " + historyManager.getLatestHistory(), AVAILABLE_GREEN);
            } else {
                Flight existing = flightManager.searchFlight(flightId);
                if (existing == null) {
                    setStatusMessage("Unknown Flight ID '" + flightId.toUpperCase() + "': Flight is not registered.", EMERGENCY_RED);
                } else {
                    setStatusMessage("Flight '" + existing.getFlightId()
                            + "' is not currently in progress on any runway (Status: "
                            + existing.getFlightStatus() + ").", OCCUPIED_ORANGE);
                }
            }
        } catch (Exception ex) {
            setStatusMessage("Error completing flight: " + ex.getMessage(), EMERGENCY_RED);
        }
    }

    /**
     * Synchronizes all summary cards, tables, queue summaries, runways, and history views
     * directly from the shared backend objects.
     */
    public void refreshDashboard() {
        int totalFlights = flightManager.getTotalFlights();
        int pendingEmergencies = schedulingEngine.getPendingEmergencyCount();
        int pendingLandings = schedulingEngine.getPendingLandingCount();
        int pendingTakeoffs = schedulingEngine.getPendingTakeoffCount();
        int totalWaiting = pendingEmergencies + pendingLandings + pendingTakeoffs;
        int availableRunways = runwayManager.getAvailableRunways();
        int totalRunways = runwayManager.getTotalRunways();
        int usingRunways = totalRunways - availableRunways;

        List<Flight> flights = flightManager.getAllFlights();
        int completedFlights = 0;
        for (Flight flight : flights) {
            String status = flight.getFlightStatus();
            if ("LANDING_COMPLETED".equals(status) || "TAKEOFF_COMPLETED".equals(status)) {
                completedFlights++;
            }
        }

        totalFlightsValueLabel.setText(String.valueOf(totalFlights));
        waitingInQueuesValueLabel.setText(String.valueOf(totalWaiting));
        usingRunwaysValueLabel.setText(String.valueOf(usingRunways));
        availableRunwaysValueLabel.setText(availableRunways + " / " + totalRunways);
        emergencyCountValueLabel.setText(String.valueOf(pendingEmergencies));
        landingCountValueLabel.setText(String.valueOf(pendingLandings));
        takeoffCountValueLabel.setText(String.valueOf(pendingTakeoffs));
        completedFlightsValueLabel.setText(String.valueOf(completedFlights));

        emergencyQueueSummaryLabel.setText("Pending emergencies: " + pendingEmergencies);
        landingQueueSummaryLabel.setText("Waiting for landing: " + pendingLandings);
        takeoffQueueSummaryLabel.setText("Waiting for takeoff: " + pendingTakeoffs);

        // Refresh flights table
        flightsTableModel.setRowCount(0);
        for (Flight flight : flights) {
            flightsTableModel.addRow(new Object[]{
                flight.getFlightId(),
                flight.getAirlineName(),
                flight.getOrigin(),
                flight.getDestination(),
                flight.getFlightType(),
                flight.getPriority(),
                flight.getFlightStatus()
            });
        }

        // Refresh runway cards
        for (int i = 0; i < totalRunways; i++) {
            Runway runway = runwayManager.getRunwayById(String.format("RWY-%02d", i + 1));
            if (runway != null) {
                if (runway.isAvailable()) {
                    runwayStatusLabels[i].setText("AVAILABLE");
                    runwayStatusLabels[i].setForeground(AVAILABLE_GREEN);
                } else {
                    Flight f = runway.getAssignedFlight();
                    runwayStatusLabels[i].setText("OCCUPIED: " + f.getFlightId() + " (" + f.getFlightStatus() + ")");
                    runwayStatusLabels[i].setForeground(OCCUPIED_ORANGE);
                }
            }
        }

        historyPreviewArea.setText(historyManager.viewAllHistory());
        historyPreviewArea.setCaretPosition(0);

        if (flightRegistrationPanel != null) {
            flightRegistrationPanel.refreshTable();
        }
        if (queuePanel != null) {
            queuePanel.refreshQueues();
        }
        if (runwayPanel != null) {
            runwayPanel.refreshRunways();
        }
        if (historyPanel != null) {
            historyPanel.refreshHistory();
        }
    }

    // --- Reusable Styling Helpers ---

    private JPanel createSummaryCard(String title, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(PANEL_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 0, 0, 0, accentColor),
                new EmptyBorder(8, 12, 8, 12)));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        titleLabel.setForeground(TEXT_SECONDARY);

        valueLabel.setFont(FONT_CARD_VALUE);
        valueLabel.setForeground(TEXT_PRIMARY);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JPanel createSectionContainer(String title, String subtitle, Color accentColor) {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(PANEL_BG);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SUBTLE),
                new EmptyBorder(12, 14, 14, 14)));

        JPanel header = new JPanel(new GridLayout(2, 1, 0, 2));
        header.setOpaque(false);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(FONT_SECTION_TITLE);
        titleLabel.setForeground(accentColor);

        JLabel subLabel = new JLabel(subtitle);
        subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subLabel.setForeground(TEXT_SECONDARY);

        header.add(titleLabel);
        header.add(subLabel);
        panel.add(header, BorderLayout.NORTH);
        return panel;
    }

    private JPanel createQueueMiniCard(String title, JLabel countLabel, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(SECONDARY_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accentColor),
                new EmptyBorder(10, 12, 10, 12)));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(FONT_BOLD);
        titleLabel.setForeground(TEXT_PRIMARY);

        countLabel.setFont(FONT_BODY);
        countLabel.setForeground(TEXT_SECONDARY);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(countLabel, BorderLayout.CENTER);
        return card;
    }

    private JButton createStyledButton(String text, Color bg, Color fg) {
        JButton button = new JButton(text);
        button.setBackground(bg);
        button.setForeground(fg);
        button.setFont(FONT_BOLD);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(8, 14, 8, 14));
        return button;
    }

    private JButton createNavButton(String text, String cardName) {
        JButton button = createStyledButton(text, SECONDARY_BG, TEXT_PRIMARY);
        button.addActionListener(e -> showSection(cardName, button));
        return button;
    }

    private void showSection(String cardName, JButton activeButton) {
        contentCardLayout.show(contentCardPanel, cardName);

        JButton[] navButtons = {navOverviewBtn, navFlightsBtn, navQueuesBtn, navRunwaysBtn, navHistoryBtn};
        for (JButton btn : navButtons) {
            if (btn == activeButton) {
                btn.setBackground(ACCENT_TEAL);
                btn.setForeground(BG_DARK);
            } else {
                btn.setBackground(SECONDARY_BG);
                btn.setForeground(TEXT_PRIMARY);
            }
        }
    }

    private void styleTable(JTable table) {
        table.setBackground(SECONDARY_BG);
        table.setForeground(TEXT_PRIMARY);
        table.setGridColor(BORDER_SUBTLE);
        table.setRowHeight(26);
        table.setFont(FONT_BODY);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setBackground(PANEL_BG);
        table.getTableHeader().setForeground(ACCENT_TEAL);
        table.getTableHeader().setFont(FONT_BOLD);
        table.getTableHeader().setReorderingAllowed(false);
    }

    private void setStatusMessage(String message, Color color) {
        statusMessageLabel.setText(message);
        statusMessageLabel.setForeground(color);
    }

    private void startClock() {
        clockTimer = new Timer(1000, e -> updateClockText());
        clockTimer.start();
    }

    @Override
    public void dispose() {
        if (clockTimer != null) {
            clockTimer.stop();
        }
        super.dispose();
    }

    private void updateClockText() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEE, dd MMM yyyy  HH:mm:ss");
        clockLabel.setText(LocalDateTime.now().format(formatter));
    }

    // --- Package-private accessors for GUI integration testing ---

    FlightManager getFlightManager() { return flightManager; }
    LandingQueue getLandingQueue() { return landingQueue; }
    TakeoffQueue getTakeoffQueue() { return takeoffQueue; }
    EmergencyQueue getEmergencyQueue() { return emergencyQueue; }
    RunwayManager getRunwayManager() { return runwayManager; }
    HistoryManager getHistoryManager() { return historyManager; }
    FlightSchedulingEngine getSchedulingEngine() { return schedulingEngine; }
    FlightRegistrationPanel getFlightRegistrationPanel() { return flightRegistrationPanel; }
    QueuePanel getQueuePanel() { return queuePanel; }
    RunwayPanel getRunwayPanel() { return runwayPanel; }
    HistoryPanel getHistoryPanel() { return historyPanel; }
    JButton getScheduleButton() { return scheduleButton; }
    JButton getCompleteButton() { return completeButton; }
    JButton getRefreshButton() { return refreshButton; }
    JTextField getCompleteFlightIdField() { return completeFlightIdField; }
    JLabel getStatusMessageLabel() { return statusMessageLabel; }
    JLabel getTotalFlightsValueLabel() { return totalFlightsValueLabel; }
    JLabel getWaitingInQueuesValueLabel() { return waitingInQueuesValueLabel; }
    JLabel getUsingRunwaysValueLabel() { return usingRunwaysValueLabel; }
    JLabel getCompletedFlightsValueLabel() { return completedFlightsValueLabel; }
    JLabel getAvailableRunwaysValueLabel() { return availableRunwaysValueLabel; }
    JLabel getEmergencyCountValueLabel() { return emergencyCountValueLabel; }
    JLabel getLandingCountValueLabel() { return landingCountValueLabel; }
    JLabel getTakeoffCountValueLabel() { return takeoffCountValueLabel; }
}
