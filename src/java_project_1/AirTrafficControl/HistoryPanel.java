import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Day 3 — Task 4: Swing panel displaying the Stack-based operation history
 * newest-first using a non-destructive snapshot from HistoryManager.
 */
public class HistoryPanel extends JPanel {

    // --- Matching Dark Aviation Theme Colors ---
    private static final Color BG_DARK = Color.decode("#101820");
    private static final Color PANEL_BG = Color.decode("#192630");
    private static final Color SECONDARY_BG = Color.decode("#223541");
    private static final Color ACCENT_TEAL = Color.decode("#00BFA6");
    private static final Color TEXT_PRIMARY = Color.decode("#FFFFFF");
    private static final Color TEXT_SECONDARY = Color.decode("#B0BEC5");
    private static final Color BORDER_SUBTLE = Color.decode("#2C4250");

    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 16);
    private static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);

    private static final String VIEW_EMPTY = "EMPTY";
    private static final String VIEW_TABLE = "TABLE";

    private final HistoryManager historyManager;

    private DefaultTableModel tableModel;
    private JTable historyTable;
    private JLabel countLabel;
    private JLabel emptyStateLabel;
    private JButton refreshButton;
    private CardLayout contentCardLayout;
    private JPanel contentCardHolder;

    /**
     * Constructs the HistoryPanel bound to the shared HistoryManager instance.
     */
    public HistoryPanel(HistoryManager historyManager) {
        if (historyManager == null) {
            throw new IllegalArgumentException("HistoryManager cannot be null.");
        }
        this.historyManager = historyManager;

        setBackground(BG_DARK);
        setLayout(new BorderLayout(0, 12));

        add(createHeaderPanel(), BorderLayout.NORTH);
        add(createContentCardPanel(), BorderLayout.CENTER);

        refreshHistory();
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(PANEL_BG);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 0, 0, 0, ACCENT_TEAL),
                new EmptyBorder(12, 16, 12, 16)));

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 2));
        titleBox.setOpaque(false);

        JLabel headingLabel = new JLabel("Operation History");
        headingLabel.setFont(FONT_TITLE);
        headingLabel.setForeground(ACCENT_TEAL);

        JLabel subtitleLabel = new JLabel("LIFO operation log (newest entry shown at the top, non-destructive view)");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitleLabel.setForeground(TEXT_SECONDARY);

        titleBox.add(headingLabel);
        titleBox.add(subtitleLabel);

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightActions.setOpaque(false);

        countLabel = new JLabel("Total Entries: 0");
        countLabel.setFont(FONT_BOLD);
        countLabel.setForeground(TEXT_PRIMARY);

        refreshButton = createStyledButton("Refresh", ACCENT_TEAL, BG_DARK);
        refreshButton.addActionListener(e -> refreshHistory());

        rightActions.add(countLabel);
        rightActions.add(refreshButton);

        header.add(titleBox, BorderLayout.WEST);
        header.add(rightActions, BorderLayout.EAST);
        return header;
    }

    private JPanel createContentCardPanel() {
        contentCardLayout = new CardLayout();
        contentCardHolder = new JPanel(contentCardLayout);
        contentCardHolder.setBackground(PANEL_BG);
        contentCardHolder.setBorder(BorderFactory.createLineBorder(BORDER_SUBTLE));

        // Empty-state panel
        JPanel emptyPanel = new JPanel(new BorderLayout());
        emptyPanel.setBackground(SECONDARY_BG);
        emptyStateLabel = new JLabel("No operation history recorded yet.", SwingConstants.CENTER);
        emptyStateLabel.setFont(FONT_BODY);
        emptyStateLabel.setForeground(TEXT_SECONDARY);
        emptyPanel.add(emptyStateLabel, BorderLayout.CENTER);

        // Table panel
        String[] columns = {"#", "Timestamp", "Operation", "Flight ID", "Description"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        historyTable = new JTable(tableModel);
        styleTable(historyTable);
        historyTable.getColumnModel().getColumn(0).setPreferredWidth(45);
        historyTable.getColumnModel().getColumn(0).setMaxWidth(60);
        historyTable.getColumnModel().getColumn(1).setPreferredWidth(155);
        historyTable.getColumnModel().getColumn(2).setPreferredWidth(130);
        historyTable.getColumnModel().getColumn(3).setPreferredWidth(95);
        historyTable.getColumnModel().getColumn(4).setPreferredWidth(460);

        JScrollPane scrollPane = new JScrollPane(historyTable);
        scrollPane.getViewport().setBackground(SECONDARY_BG);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        contentCardHolder.add(emptyPanel, VIEW_EMPTY);
        contentCardHolder.add(scrollPane, VIEW_TABLE);
        return contentCardHolder;
    }

    /**
     * Reloads the JTable using HistoryManager.getHistorySnapshot() without popping or altering
     * any records in the underlying Stack.
     */
    public void refreshHistory() {
        tableModel.setRowCount(0);
        List<String> entries = historyManager.getHistorySnapshot();

        countLabel.setText("Total Entries: " + entries.size());

        if (entries.isEmpty()) {
            contentCardLayout.show(contentCardHolder, VIEW_EMPTY);
            return;
        }

        int rowNumber = 1;
        for (String entry : entries) {
            String[] parsed = parseHistoryEntry(entry);
            tableModel.addRow(new Object[]{
                rowNumber,
                parsed[0],
                parsed[1],
                parsed[2],
                parsed[3]
            });
            rowNumber++;
        }

        contentCardLayout.show(contentCardHolder, VIEW_TABLE);
    }

    /**
     * Parses a HistoryManager formatted entry:
     * "[yyyy-MM-dd HH:mm:ss] [OPERATION] Flight ID - Description"
     * into {timestamp, operation, flightId, description}.
     */
    private String[] parseHistoryEntry(String entry) {
        try {
            int firstOpen = entry.indexOf('[');
            int firstClose = entry.indexOf(']', firstOpen + 1);
            int secondOpen = entry.indexOf('[', firstClose + 1);
            int secondClose = entry.indexOf(']', secondOpen + 1);

            if (firstOpen == 0 && firstClose > firstOpen && secondOpen > firstClose && secondClose > secondOpen) {
                String timestamp = entry.substring(firstOpen + 1, firstClose).trim();
                String operation = entry.substring(secondOpen + 1, secondClose).trim();
                String remainder = entry.substring(secondClose + 1).trim();

                int dashIndex = remainder.indexOf(" - ");
                if (dashIndex != -1) {
                    String flightPart = remainder.substring(0, dashIndex).trim();
                    String description = remainder.substring(dashIndex + 3).trim();
                    if (flightPart.startsWith("Flight ")) {
                        flightPart = flightPart.substring("Flight ".length()).trim();
                    }
                    return new String[]{timestamp, operation, flightPart, description};
                }
                return new String[]{timestamp, operation, "-", remainder};
            }
        } catch (Exception ignored) {
            // Fall through to safe fallback
        }
        return new String[]{"-", "-", "-", entry};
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

    DefaultTableModel getTableModel() { return tableModel; }
    JLabel getCountLabel() { return countLabel; }
    JLabel getEmptyStateLabel() { return emptyStateLabel; }
    JButton getRefreshButton() { return refreshButton; }
}
