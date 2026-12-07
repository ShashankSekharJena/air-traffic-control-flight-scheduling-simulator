import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/**
 * Day 3 — Task 3 (Part B): Swing panel displaying RWY-01, RWY-02, and RWY-03
 * status cards directly from the shared RunwayManager without storing separate
 * runway state copies.
 */
public class RunwayPanel extends JPanel {

    // --- Matching Dark Aviation Theme Colors ---
    private static final Color BG_DARK = Color.decode("#101820");
    private static final Color PANEL_BG = Color.decode("#192630");
    private static final Color SECONDARY_BG = Color.decode("#223541");
    private static final Color ACCENT_TEAL = Color.decode("#00BFA6");
    private static final Color AVAILABLE_GREEN = Color.decode("#4CAF50");
    private static final Color OCCUPIED_ORANGE = Color.decode("#FF9800");
    private static final Color TEXT_PRIMARY = Color.decode("#FFFFFF");
    private static final Color TEXT_SECONDARY = Color.decode("#B0BEC5");
    private static final Color BORDER_SUBTLE = Color.decode("#2C4250");

    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 16);
    private static final Font FONT_RUNWAY_ID = new Font("Segoe UI", Font.BOLD, 22);
    private static final Font FONT_STATUS = new Font("Segoe UI", Font.BOLD, 15);
    private static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);

    private final RunwayManager runwayManager;

    private JLabel summaryLabel;
    private JPanel[] runwayCards;
    private JLabel[] runwayIdLabels;
    private JLabel[] availabilityLabels;
    private JLabel[] assignedFlightLabels;
    private JLabel[] flightTypeLabels;

    /**
     * Constructs the RunwayPanel bound to the shared RunwayManager instance.
     */
    public RunwayPanel(RunwayManager runwayManager) {
        if (runwayManager == null) {
            throw new IllegalArgumentException("RunwayManager cannot be null.");
        }
        this.runwayManager = runwayManager;

        setBackground(BG_DARK);
        setLayout(new BorderLayout(0, 14));

        add(createHeaderBar(), BorderLayout.NORTH);
        add(createRunwayCardsGrid(), BorderLayout.CENTER);

        refreshRunways();
    }

    private JPanel createHeaderBar() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PANEL_BG);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SUBTLE),
                new EmptyBorder(12, 16, 12, 16)));

        JLabel title = new JLabel("RUNWAY CONTROL & LIVE OCCUPANCY");
        title.setFont(FONT_TITLE);
        title.setForeground(ACCENT_TEAL);

        summaryLabel = new JLabel("", SwingConstants.RIGHT);
        summaryLabel.setFont(FONT_BOLD);
        summaryLabel.setForeground(AVAILABLE_GREEN);

        header.add(title, BorderLayout.WEST);
        header.add(summaryLabel, BorderLayout.EAST);
        return header;
    }

    private JPanel createRunwayCardsGrid() {
        int totalRunways = runwayManager.getTotalRunways();
        JPanel grid = new JPanel(new GridLayout(1, totalRunways, 16, 0));
        grid.setBackground(BG_DARK);

        runwayCards = new JPanel[totalRunways];
        runwayIdLabels = new JLabel[totalRunways];
        availabilityLabels = new JLabel[totalRunways];
        assignedFlightLabels = new JLabel[totalRunways];
        flightTypeLabels = new JLabel[totalRunways];

        for (int i = 0; i < totalRunways; i++) {
            JPanel card = new JPanel(new BorderLayout(0, 14));
            card.setBackground(PANEL_BG);

            JPanel topBox = new JPanel(new GridLayout(2, 1, 0, 6));
            topBox.setOpaque(false);

            JLabel idLabel = new JLabel(String.format("RWY-%02d", i + 1));
            idLabel.setFont(FONT_RUNWAY_ID);
            idLabel.setForeground(TEXT_PRIMARY);

            JLabel statusLabel = new JLabel("AVAILABLE");
            statusLabel.setFont(FONT_STATUS);
            statusLabel.setForeground(AVAILABLE_GREEN);

            topBox.add(idLabel);
            topBox.add(statusLabel);

            JPanel detailsBox = new JPanel(new GridLayout(4, 1, 0, 6));
            detailsBox.setBackground(SECONDARY_BG);
            detailsBox.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER_SUBTLE),
                    new EmptyBorder(14, 14, 14, 14)));

            JLabel flightCaption = new JLabel("ASSIGNED FLIGHT ID");
            flightCaption.setFont(new Font("Segoe UI", Font.BOLD, 11));
            flightCaption.setForeground(TEXT_SECONDARY);

            JLabel flightValue = new JLabel("None");
            flightValue.setFont(FONT_BOLD);
            flightValue.setForeground(TEXT_PRIMARY);

            JLabel typeCaption = new JLabel("OPERATION TYPE");
            typeCaption.setFont(new Font("Segoe UI", Font.BOLD, 11));
            typeCaption.setForeground(TEXT_SECONDARY);

            JLabel typeValue = new JLabel("None");
            typeValue.setFont(FONT_BODY);
            typeValue.setForeground(TEXT_SECONDARY);

            detailsBox.add(flightCaption);
            detailsBox.add(flightValue);
            detailsBox.add(typeCaption);
            detailsBox.add(typeValue);

            card.add(topBox, BorderLayout.NORTH);
            card.add(detailsBox, BorderLayout.CENTER);

            runwayCards[i] = card;
            runwayIdLabels[i] = idLabel;
            availabilityLabels[i] = statusLabel;
            assignedFlightLabels[i] = flightValue;
            flightTypeLabels[i] = typeValue;

            grid.add(card);
        }

        return grid;
    }

    /**
     * Reads the live state of every runway from RunwayManager and updates all cards.
     */
    public void refreshRunways() {
        int totalRunways = runwayManager.getTotalRunways();
        int availableRunways = runwayManager.getAvailableRunways();

        summaryLabel.setText("Available Runways: " + availableRunways + " / " + totalRunways);
        summaryLabel.setForeground(availableRunways > 0 ? AVAILABLE_GREEN : OCCUPIED_ORANGE);

        for (int i = 0; i < totalRunways; i++) {
            String runwayId = String.format("RWY-%02d", i + 1);
            Runway runway = runwayManager.getRunwayById(runwayId);
            if (runway == null) {
                continue;
            }

            runwayIdLabels[i].setText(runway.getRunwayId());
            if (runway.isAvailable()) {
                availabilityLabels[i].setText("AVAILABLE");
                availabilityLabels[i].setForeground(AVAILABLE_GREEN);
                assignedFlightLabels[i].setText("None");
                assignedFlightLabels[i].setForeground(TEXT_SECONDARY);
                flightTypeLabels[i].setText("Ready for landing or takeoff");
                flightTypeLabels[i].setForeground(TEXT_SECONDARY);
                applyCardAccent(runwayCards[i], AVAILABLE_GREEN);
            } else {
                Flight assigned = runway.getAssignedFlight();
                availabilityLabels[i].setText("OCCUPIED");
                availabilityLabels[i].setForeground(OCCUPIED_ORANGE);
                assignedFlightLabels[i].setText(assigned.getFlightId() + " (" + assigned.getFlightStatus() + ")");
                assignedFlightLabels[i].setForeground(TEXT_PRIMARY);
                flightTypeLabels[i].setText(assigned.getFlightType());
                flightTypeLabels[i].setForeground(OCCUPIED_ORANGE);
                applyCardAccent(runwayCards[i], OCCUPIED_ORANGE);
            }
        }
    }

    private void applyCardAccent(JPanel card, Color accentColor) {
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(4, 0, 0, 0, accentColor),
                new EmptyBorder(16, 18, 18, 18)));
    }

    // --- Package-private accessors for UI testing ---

    int getCardCount() { return runwayCards.length; }
    JLabel getSummaryLabel() { return summaryLabel; }
    JLabel getRunwayIdLabel(int index) { return runwayIdLabels[index]; }
    JLabel getAvailabilityLabel(int index) { return availabilityLabels[index]; }
    JLabel getAssignedFlightLabel(int index) { return assignedFlightLabels[index]; }
    JLabel getFlightTypeLabel(int index) { return flightTypeLabels[index]; }
}
