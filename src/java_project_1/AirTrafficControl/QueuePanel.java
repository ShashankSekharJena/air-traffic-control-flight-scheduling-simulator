import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Day 3 — Task 3 (Part A): Swing panel displaying waiting flight requests across
 * three separate sections: Emergency Queue (Priority order), Landing Queue (FIFO),
 * and Takeoff Queue (FIFO). Reads snapshots without removing any flights.
 */
public class QueuePanel extends JPanel {

    // --- Matching Dark Aviation Theme Colors ---
    private static final Color BG_DARK = Color.decode("#101820");
    private static final Color PANEL_BG = Color.decode("#192630");
    private static final Color SECONDARY_BG = Color.decode("#223541");
    private static final Color ACCENT_TEAL = Color.decode("#00BFA6");
    private static final Color EMERGENCY_RED = Color.decode("#FF5252");
    private static final Color OCCUPIED_ORANGE = Color.decode("#FF9800");
    private static final Color TEXT_PRIMARY = Color.decode("#FFFFFF");
    private static final Color TEXT_SECONDARY = Color.decode("#B0BEC5");
    private static final Color BORDER_SUBTLE = Color.decode("#2C4250");

    private static final Font FONT_SECTION_TITLE = new Font("Segoe UI", Font.BOLD, 15);
    private static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);

    private static final String VIEW_EMPTY = "EMPTY";
    private static final String VIEW_TABLE = "TABLE";

    // --- Shared Queue References (No Duplicates) ---
    private final EmergencyQueue emergencyQueue;
    private final LandingQueue landingQueue;
    private final TakeoffQueue takeoffQueue;

    // --- Emergency Queue UI ---
    private DefaultTableModel emergencyTableModel;
    private JLabel emergencyStatusLabel;
    private JLabel emergencyEmptyLabel;
    private CardLayout emergencyCardLayout;
    private JPanel emergencyCardHolder;

    // --- Landing Queue UI ---
    private DefaultTableModel landingTableModel;
    private JLabel landingStatusLabel;
    private JLabel landingEmptyLabel;
    private CardLayout landingCardLayout;
    private JPanel landingCardHolder;

    // --- Takeoff Queue UI ---
    private DefaultTableModel takeoffTableModel;
    private JLabel takeoffStatusLabel;
    private JLabel takeoffEmptyLabel;
    private CardLayout takeoffCardLayout;
    private JPanel takeoffCardHolder;

    /**
     * Constructs the QueuePanel bound to the shared queue objects.
     */
    public QueuePanel(EmergencyQueue emergencyQueue,
                      LandingQueue landingQueue,
                      TakeoffQueue takeoffQueue) {
        if (emergencyQueue == null || landingQueue == null || takeoffQueue == null) {
            throw new IllegalArgumentException("Shared queue instances cannot be null.");
        }

        this.emergencyQueue = emergencyQueue;
        this.landingQueue = landingQueue;
        this.takeoffQueue = takeoffQueue;

        setBackground(BG_DARK);
        setLayout(new GridLayout(1, 3, 12, 0));

        add(createEmergencySection());
        add(createLandingSection());
        add(createTakeoffSection());

        refreshQueues();
    }

    private JPanel createEmergencySection() {
        String[] columns = {"Flight ID", "Airline", "Priority", "Status"};
        emergencyTableModel = createReadOnlyModel(columns);
        emergencyStatusLabel = new JLabel("Pending: 0");
        emergencyEmptyLabel = createEmptyStateLabel("No pending emergency landing requests.");
        emergencyCardLayout = new CardLayout();
        emergencyCardHolder = new JPanel(emergencyCardLayout);

        return buildQueueCard(
                "EMERGENCY QUEUE",
                "Ordered by Priority (Highest First)",
                EMERGENCY_RED,
                emergencyStatusLabel,
                emergencyTableModel,
                emergencyEmptyLabel,
                emergencyCardLayout,
                emergencyCardHolder);
    }

    private JPanel createLandingSection() {
        String[] columns = {"Flight ID", "Airline", "Origin", "Destination", "Status"};
        landingTableModel = createReadOnlyModel(columns);
        landingStatusLabel = new JLabel("Waiting: 0");
        landingEmptyLabel = createEmptyStateLabel("No waiting landing requests in FIFO queue.");
        landingCardLayout = new CardLayout();
        landingCardHolder = new JPanel(landingCardLayout);

        return buildQueueCard(
                "LANDING QUEUE",
                "Ordered FIFO (First In, First Out)",
                ACCENT_TEAL,
                landingStatusLabel,
                landingTableModel,
                landingEmptyLabel,
                landingCardLayout,
                landingCardHolder);
    }

    private JPanel createTakeoffSection() {
        String[] columns = {"Flight ID", "Airline", "Origin", "Destination", "Status"};
        takeoffTableModel = createReadOnlyModel(columns);
        takeoffStatusLabel = new JLabel("Waiting: 0");
        takeoffEmptyLabel = createEmptyStateLabel("No waiting takeoff requests in FIFO queue.");
        takeoffCardLayout = new CardLayout();
        takeoffCardHolder = new JPanel(takeoffCardLayout);

        return buildQueueCard(
                "TAKEOFF QUEUE",
                "Ordered FIFO (First In, First Out)",
                OCCUPIED_ORANGE,
                takeoffStatusLabel,
                takeoffTableModel,
                takeoffEmptyLabel,
                takeoffCardLayout,
                takeoffCardHolder);
    }

    private JPanel buildQueueCard(String title,
                                  String subtitle,
                                  Color accentColor,
                                  JLabel countLabel,
                                  DefaultTableModel model,
                                  JLabel emptyLabel,
                                  CardLayout cardLayout,
                                  JPanel cardHolder) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(PANEL_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 0, 0, 0, accentColor),
                new EmptyBorder(12, 14, 14, 14)));

        JPanel header = new JPanel(new BorderLayout(0, 2));
        header.setOpaque(false);

        JPanel titleGroup = new JPanel(new GridLayout(2, 1, 0, 2));
        titleGroup.setOpaque(false);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(FONT_SECTION_TITLE);
        titleLabel.setForeground(accentColor);

        JLabel subLabel = new JLabel(subtitle);
        subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subLabel.setForeground(TEXT_SECONDARY);

        titleGroup.add(titleLabel);
        titleGroup.add(subLabel);

        countLabel.setFont(FONT_BOLD);
        countLabel.setForeground(TEXT_PRIMARY);
        countLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        header.add(titleGroup, BorderLayout.WEST);
        header.add(countLabel, BorderLayout.EAST);

        JTable table = new JTable(model);
        styleTable(table, accentColor);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(SECONDARY_BG);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_SUBTLE));

        JPanel emptyPanel = new JPanel(new BorderLayout());
        emptyPanel.setBackground(SECONDARY_BG);
        emptyPanel.setBorder(BorderFactory.createLineBorder(BORDER_SUBTLE));
        emptyPanel.add(emptyLabel, BorderLayout.CENTER);

        cardHolder.setOpaque(false);
        cardHolder.add(emptyPanel, VIEW_EMPTY);
        cardHolder.add(scrollPane, VIEW_TABLE);

        card.add(header, BorderLayout.NORTH);
        card.add(cardHolder, BorderLayout.CENTER);
        return card;
    }

    /**
     * Refreshes all three queue tables from the live queue objects without removing flights.
     */
    public void refreshQueues() {
        // 1. Emergency Queue (Priority order)
        emergencyTableModel.setRowCount(0);
        List<Flight> emergencies = emergencyQueue.getPendingEmergencies();
        for (Flight flight : emergencies) {
            emergencyTableModel.addRow(new Object[]{
                flight.getFlightId(),
                flight.getAirlineName(),
                flight.getPriority(),
                flight.getFlightStatus()
            });
        }
        emergencyStatusLabel.setText("Pending: " + emergencies.size());
        emergencyCardLayout.show(emergencyCardHolder, emergencies.isEmpty() ? VIEW_EMPTY : VIEW_TABLE);

        // 2. Landing Queue (FIFO order)
        landingTableModel.setRowCount(0);
        List<Flight> landings = landingQueue.getWaitingFlights();
        for (Flight flight : landings) {
            landingTableModel.addRow(new Object[]{
                flight.getFlightId(),
                flight.getAirlineName(),
                flight.getOrigin(),
                flight.getDestination(),
                flight.getFlightStatus()
            });
        }
        landingStatusLabel.setText("Waiting: " + landings.size());
        landingCardLayout.show(landingCardHolder, landings.isEmpty() ? VIEW_EMPTY : VIEW_TABLE);

        // 3. Takeoff Queue (FIFO order)
        takeoffTableModel.setRowCount(0);
        List<Flight> takeoffs = takeoffQueue.getWaitingFlights();
        for (Flight flight : takeoffs) {
            takeoffTableModel.addRow(new Object[]{
                flight.getFlightId(),
                flight.getAirlineName(),
                flight.getOrigin(),
                flight.getDestination(),
                flight.getFlightStatus()
            });
        }
        takeoffStatusLabel.setText("Waiting: " + takeoffs.size());
        takeoffCardLayout.show(takeoffCardHolder, takeoffs.isEmpty() ? VIEW_EMPTY : VIEW_TABLE);
    }

    private DefaultTableModel createReadOnlyModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JLabel createEmptyStateLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(FONT_BODY);
        label.setForeground(TEXT_SECONDARY);
        label.setBorder(new EmptyBorder(16, 16, 16, 16));
        return label;
    }

    private void styleTable(JTable table, Color headerColor) {
        table.setBackground(SECONDARY_BG);
        table.setForeground(TEXT_PRIMARY);
        table.setGridColor(BORDER_SUBTLE);
        table.setRowHeight(26);
        table.setFont(FONT_BODY);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setBackground(PANEL_BG);
        table.getTableHeader().setForeground(headerColor);
        table.getTableHeader().setFont(FONT_BOLD);
        table.getTableHeader().setReorderingAllowed(false);
    }

    // --- Package-private accessors for UI testing ---

    DefaultTableModel getEmergencyTableModel() { return emergencyTableModel; }
    DefaultTableModel getLandingTableModel() { return landingTableModel; }
    DefaultTableModel getTakeoffTableModel() { return takeoffTableModel; }
    JLabel getEmergencyEmptyLabel() { return emergencyEmptyLabel; }
    JLabel getLandingEmptyLabel() { return landingEmptyLabel; }
    JLabel getTakeoffEmptyLabel() { return takeoffEmptyLabel; }
    JLabel getEmergencyStatusLabel() { return emergencyStatusLabel; }
    JLabel getLandingStatusLabel() { return landingStatusLabel; }
    JLabel getTakeoffStatusLabel() { return takeoffStatusLabel; }
}
