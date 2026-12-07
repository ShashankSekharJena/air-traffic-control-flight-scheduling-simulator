import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.text.ParseException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.ScrollPaneConstants;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Day 3 — Task 2: Interactive Swing panel for Flight Registration, Queue Assignment,
 * Flight Search, and viewing the live Flight Operations Table.
 *
 * Uses the single shared backend instances passed from Dashboard.
 */
public class FlightRegistrationPanel extends JPanel {

    // --- Matching Dark Aviation Theme Colors ---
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

    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 15);
    private static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);

    // --- Shared Backend Instances ---
    private final FlightManager flightManager;
    private final LandingQueue landingQueue;
    private final TakeoffQueue takeoffQueue;
    private final EmergencyQueue emergencyQueue;
    private final HistoryManager historyManager;
    private final FlightSchedulingEngine schedulingEngine;
    private final Runnable onDataChanged;

    // --- Registration Form Controls ---
    private JTextField flightIdField;
    private JTextField airlineField;
    private JTextField originField;
    private JTextField destinationField;
    private JComboBox<String> flightTypeCombo;
    private JSpinner prioritySpinner;
    private JButton registerButton;
    private JButton clearButton;

    // --- Queue Action Controls ---
    private JTextField queueFlightIdField;
    private JSpinner emergencyPrioritySpinner;
    private JButton addLandingButton;
    private JButton addTakeoffButton;
    private JButton addEmergencyButton;

    // --- Search & Table Controls ---
    private JTextField searchField;
    private JButton searchButton;
    private JButton showAllButton;
    private DefaultTableModel tableModel;
    private JTable flightsTable;

    // --- Feedback Banner ---
    private JLabel feedbackLabel;

    /**
     * Constructs the FlightRegistrationPanel using existing shared backend instances.
     */
    public FlightRegistrationPanel(FlightManager flightManager,
                                   LandingQueue landingQueue,
                                   TakeoffQueue takeoffQueue,
                                   EmergencyQueue emergencyQueue,
                                   HistoryManager historyManager,
                                   FlightSchedulingEngine schedulingEngine,
                                   Runnable onDataChanged) {
        if (flightManager == null || landingQueue == null || takeoffQueue == null
                || emergencyQueue == null || historyManager == null || schedulingEngine == null) {
            throw new IllegalArgumentException("Shared backend instances cannot be null.");
        }

        this.flightManager = flightManager;
        this.landingQueue = landingQueue;
        this.takeoffQueue = takeoffQueue;
        this.emergencyQueue = emergencyQueue;
        this.historyManager = historyManager;
        this.schedulingEngine = schedulingEngine;
        this.onDataChanged = onDataChanged;

        setBackground(BG_DARK);
        setLayout(new BorderLayout(12, 12));

        add(createLeftScrollPane(), BorderLayout.WEST);
        add(createRightTableSection(), BorderLayout.CENTER);
        add(createFeedbackBanner(), BorderLayout.SOUTH);

        refreshTable();
    }

    /**
     * Left column: Registration Form (top) + Queue Operations (bottom) wrapped in a
     * JScrollPane so all fields and buttons stay visible and scrollable at any window height.
     */
    private JScrollPane createLeftScrollPane() {
        JPanel stack = new JPanel(new GridBagLayout());
        stack.setBackground(BG_DARK);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTH;

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 12, 4);
        stack.add(createRegistrationFormPanel(), gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 4, 4);
        stack.add(createQueueControlsPanel(), gbc);

        // Wrapper keeps panels top-aligned at their natural preferred height inside JScrollPane
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BG_DARK);
        wrapper.add(stack, BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(wrapper);
        scrollPane.setPreferredSize(new Dimension(405, 0));
        scrollPane.setMinimumSize(new Dimension(360, 200));
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(BG_DARK);
        return scrollPane;
    }

    /**
     * Builds the Flight Registration form using GridBagLayout.
     */
    private JPanel createRegistrationFormPanel() {
        JPanel panel = createCardPanel("REGISTER NEW FLIGHT", ACCENT_TEAL);
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 4, 5, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        flightIdField = createStyledTextField();
        airlineField = createStyledTextField();
        originField = createStyledTextField();
        destinationField = createStyledTextField();

        flightTypeCombo = new JComboBox<>(new String[]{Flight.TYPE_LANDING, Flight.TYPE_TAKEOFF});
        styleComboBox(flightTypeCombo);

        prioritySpinner = new JSpinner(new SpinnerNumberModel(0, 0, 10, 1));
        styleSpinner(prioritySpinner);

        addFormRow(form, gbc, 0, "Flight ID:", flightIdField);
        addFormRow(form, gbc, 1, "Airline Name:", airlineField);
        addFormRow(form, gbc, 2, "Origin:", originField);
        addFormRow(form, gbc, 3, "Destination:", destinationField);
        addFormRow(form, gbc, 4, "Flight Type:", flightTypeCombo);
        addFormRow(form, gbc, 5, "Priority (0-10):", prioritySpinner);

        JPanel buttonRow = new JPanel(new GridLayout(1, 2, 10, 0));
        buttonRow.setOpaque(false);

        registerButton = createStyledButton("Register Flight", ACCENT_TEAL, BG_DARK);
        registerButton.addActionListener(e -> handleRegisterFlight());

        clearButton = createStyledButton("Clear Form", SECONDARY_BG, TEXT_PRIMARY);
        clearButton.addActionListener(e -> {
            clearForm();
            setFeedback("Form cleared.", TEXT_SECONDARY);
        });

        buttonRow.add(registerButton);
        buttonRow.add(clearButton);

        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(12, 4, 2, 4);
        form.add(buttonRow, gbc);

        panel.add(form, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Builds the Queue Assignment section for registered flights.
     */
    private JPanel createQueueControlsPanel() {
        JPanel panel = createCardPanel("QUEUE OPERATIONS", OCCUPIED_ORANGE);
        JPanel body = new JPanel(new GridBagLayout());
        body.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 4, 5, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        queueFlightIdField = createStyledTextField();
        emergencyPrioritySpinner = new JSpinner(new SpinnerNumberModel(5, 0, 10, 1));
        styleSpinner(emergencyPrioritySpinner);

        addFormRow(body, gbc, 0, "Flight ID:", queueFlightIdField);
        addFormRow(body, gbc, 1, "Emergency Priority:", emergencyPrioritySpinner);

        JPanel btnGrid = new JPanel(new GridLayout(3, 1, 0, 8));
        btnGrid.setOpaque(false);

        addLandingButton = createStyledButton("Add to Landing Queue", ACCENT_TEAL, BG_DARK);
        addLandingButton.addActionListener(e -> handleAddToLandingQueue());

        addTakeoffButton = createStyledButton("Add to Takeoff Queue", OCCUPIED_ORANGE, BG_DARK);
        addTakeoffButton.addActionListener(e -> handleAddToTakeoffQueue());

        addEmergencyButton = createStyledButton("Add Emergency Request", EMERGENCY_RED, TEXT_PRIMARY);
        addEmergencyButton.addActionListener(e -> handleAddEmergencyRequest());

        btnGrid.add(addLandingButton);
        btnGrid.add(addTakeoffButton);
        btnGrid.add(addEmergencyButton);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 4, 2, 4);
        body.add(btnGrid, gbc);

        panel.add(body, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Right column: Search bar + live Flight Operations JTable.
     */
    private JPanel createRightTableSection() {
        JPanel panel = createCardPanel("REGISTERED FLIGHT OPERATIONS", ACCENT_TEAL);

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchBar.setOpaque(false);
        searchBar.setBorder(new EmptyBorder(0, 0, 10, 0));

        JLabel searchLabel = new JLabel("Search Flight ID:");
        searchLabel.setFont(FONT_BOLD);
        searchLabel.setForeground(TEXT_SECONDARY);

        searchField = createStyledTextField();
        searchField.setPreferredSize(new Dimension(160, 30));

        searchButton = createStyledButton("Search", ACCENT_TEAL, BG_DARK);
        searchButton.addActionListener(e -> handleSearchFlight());

        showAllButton = createStyledButton("Show All", SECONDARY_BG, TEXT_PRIMARY);
        showAllButton.addActionListener(e -> {
            searchField.setText("");
            refreshTable();
            setFeedback("Showing all " + flightManager.getTotalFlights() + " registered flight(s).", TEXT_SECONDARY);
        });

        searchBar.add(searchLabel);
        searchBar.add(searchField);
        searchBar.add(searchButton);
        searchBar.add(showAllButton);

        String[] columns = {"Flight ID", "Airline", "Origin", "Destination", "Type", "Priority", "Current Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        flightsTable = new JTable(tableModel);
        styleTable(flightsTable);
        flightsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        flightsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = flightsTable.getSelectedRow();
                if (selectedRow >= 0) {
                    String selectedId = String.valueOf(tableModel.getValueAt(selectedRow, 0));
                    queueFlightIdField.setText(selectedId);
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(flightsTable);
        scrollPane.getViewport().setBackground(SECONDARY_BG);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_SUBTLE));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.setOpaque(false);
        centerWrapper.add(searchBar, BorderLayout.NORTH);
        centerWrapper.add(scrollPane, BorderLayout.CENTER);

        panel.add(centerWrapper, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createFeedbackBanner() {
        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(PANEL_BG);
        banner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SUBTLE),
                new EmptyBorder(8, 14, 8, 14)));

        feedbackLabel = new JLabel("Ready to register flights and manage queue requests.");
        feedbackLabel.setFont(FONT_BOLD);
        feedbackLabel.setForeground(TEXT_SECONDARY);
        banner.add(feedbackLabel, BorderLayout.CENTER);
        return banner;
    }

    // --- Event Handler Logic ---

    private void handleRegisterFlight() {
        commitSpinner(prioritySpinner);
        String flightId = flightIdField.getText().trim();
        String airline = airlineField.getText().trim();
        String origin = originField.getText().trim();
        String destination = destinationField.getText().trim();
        String flightType = (String) flightTypeCombo.getSelectedItem();
        int priority = (Integer) prioritySpinner.getValue();

        if (flightId.isEmpty() || airline.isEmpty() || origin.isEmpty() || destination.isEmpty()) {
            setFeedback("Validation error: Flight ID, Airline, Origin, and Destination are all required.", EMERGENCY_RED);
            return;
        }

        try {
            Flight newFlight = new Flight(
                    flightId, airline, origin, destination,
                    flightType, priority, Flight.STATUS_REGISTERED);

            boolean registered = flightManager.registerFlight(newFlight);
            if (!registered) {
                setFeedback("Duplicate rejected: Flight ID '" + newFlight.getFlightId() + "' is already registered.", EMERGENCY_RED);
                return;
            }

            historyManager.addHistory(
                    HistoryManager.OP_REGISTERED,
                    newFlight.getFlightId(),
                    "Registered " + newFlight.getFlightType() + " flight ("
                            + newFlight.getOrigin() + " -> " + newFlight.getDestination() + ")");

            queueFlightIdField.setText(newFlight.getFlightId());
            clearForm();
            notifyStateChanged();
            setFeedback("Success: Registered flight " + newFlight.getFlightId() + ".", AVAILABLE_GREEN);
        } catch (IllegalArgumentException ex) {
            setFeedback("Registration failed: " + ex.getMessage(), EMERGENCY_RED);
        }
    }

    private void handleAddToLandingQueue() {
        Flight flight = lookupRegisteredFlightForQueue();
        if (flight == null) {
            return;
        }

        if (!Flight.STATUS_REGISTERED.equals(flight.getFlightStatus())) {
            setFeedback("Cannot queue " + flight.getFlightId()
                    + ": Current status is " + flight.getFlightStatus() + ".", OCCUPIED_ORANGE);
            return;
        }

        try {
            boolean added = landingQueue.addLandingRequest(flight);
            if (!added) {
                setFeedback("Duplicate rejected: " + flight.getFlightId() + " is already in Landing Queue.", OCCUPIED_ORANGE);
                return;
            }

            historyManager.addHistory(
                    HistoryManager.OP_LANDING,
                    flight.getFlightId(),
                    "Added to landing queue from GUI");

            notifyStateChanged();
            setFeedback("Success: " + flight.getFlightId() + " added to Landing Queue.", AVAILABLE_GREEN);
        } catch (IllegalArgumentException ex) {
            setFeedback("Landing queue error: " + ex.getMessage(), EMERGENCY_RED);
        }
    }

    private void handleAddToTakeoffQueue() {
        Flight flight = lookupRegisteredFlightForQueue();
        if (flight == null) {
            return;
        }

        if (!Flight.STATUS_REGISTERED.equals(flight.getFlightStatus())) {
            setFeedback("Cannot queue " + flight.getFlightId()
                    + ": Current status is " + flight.getFlightStatus() + ".", OCCUPIED_ORANGE);
            return;
        }

        try {
            boolean added = takeoffQueue.addTakeoffRequest(flight);
            if (!added) {
                setFeedback("Duplicate rejected: " + flight.getFlightId() + " is already in Takeoff Queue.", OCCUPIED_ORANGE);
                return;
            }

            historyManager.addHistory(
                    HistoryManager.OP_TAKEOFF,
                    flight.getFlightId(),
                    "Added to takeoff queue from GUI");

            notifyStateChanged();
            setFeedback("Success: " + flight.getFlightId() + " added to Takeoff Queue.", AVAILABLE_GREEN);
        } catch (IllegalArgumentException ex) {
            setFeedback("Takeoff queue error: " + ex.getMessage(), EMERGENCY_RED);
        }
    }

    private void handleAddEmergencyRequest() {
        Flight flight = lookupRegisteredFlightForQueue();
        if (flight == null) {
            return;
        }

        if (!Flight.TYPE_LANDING.equals(flight.getFlightType())) {
            setFeedback("Rejected: " + flight.getFlightId()
                    + " is a TAKEOFF flight. Only LANDING flights can declare emergency.", EMERGENCY_RED);
            return;
        }

        if (!Flight.STATUS_REGISTERED.equals(flight.getFlightStatus())) {
            setFeedback("Cannot add emergency for " + flight.getFlightId()
                    + ": Current status is " + flight.getFlightStatus() + ".", OCCUPIED_ORANGE);
            return;
        }

        commitSpinner(emergencyPrioritySpinner);
        int priority = (Integer) emergencyPrioritySpinner.getValue();
        if (priority <= 0) {
            setFeedback("Invalid priority: Emergency priority must be greater than 0.", EMERGENCY_RED);
            return;
        }

        int previousPriority = flight.getPriority();
        try {
            flight.setPriority(priority);
            boolean added = emergencyQueue.addEmergency(flight);
            if (!added) {
                flight.setPriority(previousPriority);
                setFeedback("Duplicate rejected: " + flight.getFlightId() + " is already in Emergency Queue.", OCCUPIED_ORANGE);
                return;
            }

            historyManager.addHistory(
                    HistoryManager.OP_EMERGENCY,
                    flight.getFlightId(),
                    "Added emergency landing request (Priority " + priority + ")");

            notifyStateChanged();
            setFeedback("Emergency queued: " + flight.getFlightId() + " with priority " + priority + ".", EMERGENCY_RED);
        } catch (IllegalArgumentException ex) {
            flight.setPriority(previousPriority);
            setFeedback("Emergency queue error: " + ex.getMessage(), EMERGENCY_RED);
        }
    }

    private void handleSearchFlight() {
        String query = searchField.getText().trim();
        if (query.isEmpty()) {
            refreshTable();
            setFeedback("Enter a Flight ID to search, or viewing all registered flights.", OCCUPIED_ORANGE);
            return;
        }

        Flight found = flightManager.searchFlight(query);
        if (found == null) {
            tableModel.setRowCount(0);
            setFeedback("Search: Flight '" + query.toUpperCase() + "' was not found.", EMERGENCY_RED);
            return;
        }

        tableModel.setRowCount(0);
        addFlightRow(found);
        queueFlightIdField.setText(found.getFlightId());
        setFeedback("Found flight: " + found.getFlightId() + " (" + found.getFlightStatus() + ").", ACCENT_TEAL);
    }

    /**
     * Fetches the original registered Flight reference from FlightManager for queue operations.
     */
    private Flight lookupRegisteredFlightForQueue() {
        String id = queueFlightIdField.getText().trim();
        if (id.isEmpty()) {
            setFeedback("Enter or select a Flight ID for the queue operation.", OCCUPIED_ORANGE);
            return null;
        }

        Flight flight = flightManager.searchFlight(id);
        if (flight == null) {
            setFeedback("Rejected: Flight '" + id.toUpperCase() + "' is not registered.", EMERGENCY_RED);
            return null;
        }
        return flight;
    }

    /**
     * Clears all registration form inputs back to defaults.
     */
    public void clearForm() {
        flightIdField.setText("");
        airlineField.setText("");
        originField.setText("");
        destinationField.setText("");
        flightTypeCombo.setSelectedIndex(0);
        prioritySpinner.setValue(0);
    }

    /**
     * Reloads the Flight Operations table from FlightManager.
     */
    public void refreshTable() {
        tableModel.setRowCount(0);
        List<Flight> flights = flightManager.getAllFlights();
        for (Flight flight : flights) {
            addFlightRow(flight);
        }
    }

    private void addFlightRow(Flight flight) {
        tableModel.addRow(new Object[]{
            flight.getFlightId(),
            flight.getAirlineName(),
            flight.getOrigin(),
            flight.getDestination(),
            flight.getFlightType(),
            flight.getPriority(),
            flight.getFlightStatus()
        });
    }

    private void notifyStateChanged() {
        refreshTable();
        if (onDataChanged != null) {
            onDataChanged.run();
        }
    }

    private void setFeedback(String message, Color color) {
        feedbackLabel.setText(message);
        feedbackLabel.setForeground(color);
    }

    // --- Reusable Styling Helpers ---

    private JPanel createCardPanel(String title, Color accentColor) {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(PANEL_BG);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SUBTLE),
                new EmptyBorder(12, 14, 14, 14)));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(FONT_TITLE);
        titleLabel.setForeground(accentColor);
        panel.add(titleLabel, BorderLayout.NORTH);
        return panel;
    }

    private void addFormRow(JPanel parent, GridBagConstraints gbc, int row, String labelText, JComponent input) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 0.35;
        JLabel label = new JLabel(labelText);
        label.setFont(FONT_BOLD);
        label.setForeground(TEXT_SECONDARY);
        parent.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        parent.add(input, gbc);
    }

    private JTextField createStyledTextField() {
        JTextField field = new JTextField();
        field.setBackground(SECONDARY_BG);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(ACCENT_TEAL);
        field.setFont(FONT_BODY);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SUBTLE),
                new EmptyBorder(6, 8, 6, 8)));
        return field;
    }

    private void styleComboBox(JComboBox<String> combo) {
        combo.setBackground(SECONDARY_BG);
        combo.setForeground(TEXT_PRIMARY);
        combo.setFont(FONT_BODY);
        combo.setBorder(BorderFactory.createLineBorder(BORDER_SUBTLE));
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);
                label.setBackground(isSelected ? ACCENT_TEAL : SECONDARY_BG);
                label.setForeground(isSelected ? BG_DARK : TEXT_PRIMARY);
                label.setBorder(new EmptyBorder(4, 8, 4, 8));
                return label;
            }
        });
    }

    private void commitSpinner(JSpinner spinner) {
        try {
            spinner.commitEdit();
        } catch (ParseException ignored) {
            // Keep last valid committed value
        }
    }

    private void styleSpinner(JSpinner spinner) {
        spinner.setFont(FONT_BODY);
        spinner.setBorder(BorderFactory.createLineBorder(BORDER_SUBTLE));
        JComponent editor = spinner.getEditor();
        if (editor instanceof JSpinner.DefaultEditor) {
            JTextField tf = ((JSpinner.DefaultEditor) editor).getTextField();
            tf.setBackground(SECONDARY_BG);
            tf.setForeground(TEXT_PRIMARY);
            tf.setCaretColor(ACCENT_TEAL);
            tf.setFont(FONT_BODY);
        }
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
        button.setBorder(new EmptyBorder(8, 12, 8, 12));
        return button;
    }

    private void styleTable(JTable table) {
        table.setBackground(SECONDARY_BG);
        table.setForeground(TEXT_PRIMARY);
        table.setSelectionBackground(ACCENT_TEAL);
        table.setSelectionForeground(BG_DARK);
        table.setGridColor(BORDER_SUBTLE);
        table.setRowHeight(26);
        table.setFont(FONT_BODY);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setBackground(PANEL_BG);
        table.getTableHeader().setForeground(ACCENT_TEAL);
        table.getTableHeader().setFont(FONT_BOLD);
        table.getTableHeader().setReorderingAllowed(false);
    }

    // --- Package-private accessors for UI testing ---

    JTextField getFlightIdField() { return flightIdField; }
    JTextField getAirlineField() { return airlineField; }
    JTextField getOriginField() { return originField; }
    JTextField getDestinationField() { return destinationField; }
    JComboBox<String> getFlightTypeCombo() { return flightTypeCombo; }
    JSpinner getPrioritySpinner() { return prioritySpinner; }
    JButton getRegisterButton() { return registerButton; }
    JButton getClearButton() { return clearButton; }
    JTextField getQueueFlightIdField() { return queueFlightIdField; }
    JSpinner getEmergencyPrioritySpinner() { return emergencyPrioritySpinner; }
    JButton getAddLandingButton() { return addLandingButton; }
    JButton getAddTakeoffButton() { return addTakeoffButton; }
    JButton getAddEmergencyButton() { return addEmergencyButton; }
    JTextField getSearchField() { return searchField; }
    JButton getSearchButton() { return searchButton; }
    JButton getShowAllButton() { return showAllButton; }
    DefaultTableModel getTableModel() { return tableModel; }
    JLabel getFeedbackLabel() { return feedbackLabel; }
}
