package finalproject;

import java.awt.*;
import java.awt.event.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Date;
import java.util.Locale;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import javax.swing.AbstractCellEditor;

// Displays past receipts and sales totals, with options to review receipt details.
public final class POSReceiptHistoryUI extends JFrame {

    private static final Color DARK_BLUE = new Color(25, 82, 145);
    private static final Color GREEN = new Color(45, 160, 115);
    private static final Color BG = new Color(242, 249, 252);
    private static final Color TEXT = new Color(35, 55, 70);
    private static final Color GRAY = new Color(100, 116, 128);
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("MMM dd, yyyy hh:mm a");
    private static final DateTimeFormatter SALES_DATE_FORMAT = DateTimeFormatter.ofPattern("MMM dd, yyyy");
    private static final DateTimeFormatter DAY_FORMAT = DateTimeFormatter.ofPattern("MMMM d, yyyy");
    private static POSReceiptHistoryUI openWindow;

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"RECEIPT NO.", "DATE", "STAFF", "PAYMENT", "TOTAL", "EDIT DATE"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return column == 5;
        }
    };
    private final List<POSReceiptDatabase.Receipt> displayedReceipts = new ArrayList<>();
    private final JLabel count = new JLabel("0");
    private final JButton viewButton = new JButton("View Receipt");
    private final Timer refreshTimer;
    private final JTable table = new JTable(model);
    private final JComboBox<String> salesPeriod = new JComboBox<>(new String[]{"Day", "Week", "Month"});
    private final JTextField salesDateDisplay = new JTextField(11);
    private final JButton calendarButton = new JButton("Calendar");
    private final JButton previousPeriodButton = new JButton("▲");
    private final JButton nextPeriodButton = new JButton("▼");
    private final JLabel salesTotal = new JLabel("₱0.00");
    private final JLabel salesRange = new JLabel();
    private LocalDate selectedSalesDate = LocalDate.now();

    public static void createAndShowGui(String staffUsername) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> createAndShowGui(staffUsername));
            return;
        }
        if (openWindow != null && openWindow.isDisplayable()) {
            openWindow.toFront();
            openWindow.requestFocus();
            return;
        }
        openWindow = new POSReceiptHistoryUI(staffUsername);
        openWindow.setVisible(true);
    }

    private POSReceiptHistoryUI(String staffUsername) {
        setTitle("ApoTheCare | Receipt History");
        setSize(1050, 700);
        setMinimumSize(new Dimension(900, 600));
        setResizable(false);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);
        root.add(createHeader(staffUsername), BorderLayout.NORTH);
        root.add(createContent(), BorderLayout.CENTER);
        root.add(createFooter(), BorderLayout.SOUTH);
        setContentPane(root);

        refreshReceipts();
        refreshTimer = new Timer(3000, event -> refreshReceipts());
        refreshTimer.start();
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent event) {
                refreshTimer.stop();
                if (openWindow == POSReceiptHistoryUI.this) {
                    openWindow = null;
                }
            }
        });
    }

    private JPanel createHeader(String staffUsername) {
        JPanel header = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new java.awt.GradientPaint(0, 0, DARK_BLUE, getWidth(), getHeight(), GREEN));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        header.setBorder(new EmptyBorder(18, 30, 18, 30));

        JPanel brand = new JPanel(new BorderLayout(0, 4));
        brand.setOpaque(false);
        JLabel title = new JLabel("ApoTheCare");
        title.setFont(new Font("Georgia", Font.BOLD, 25));
        title.setForeground(Color.WHITE);
        brand.add(title, BorderLayout.NORTH);
        JLabel subtitle = new JLabel("POINT OF SALE  /  RECEIPT HISTORY");
        subtitle.setFont(new Font("SansSerif", Font.BOLD, 9));
        subtitle.setForeground(new Color(220, 240, 250));
        brand.add(subtitle, BorderLayout.SOUTH);
        header.add(brand, BorderLayout.WEST);

        JPanel status = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        status.setOpaque(false);
        JLabel staff = new JLabel("STAFF: " + staffUsername);
        staff.setForeground(Color.WHITE);
        staff.setFont(new Font("SansSerif", Font.BOLD, 11));
        status.add(staff);
        JPanel countBadge = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        countBadge.setBackground(new Color(255, 255, 255, 225));
        countBadge.add(new JLabel("RECEIPTS"));
        count.setFont(new Font("SansSerif", Font.BOLD, 17));
        count.setForeground(GREEN);
        countBadge.add(count);
        status.add(countBadge);
        header.add(status, BorderLayout.EAST);
        return header;
    }

    private JPanel createContent() {
        JPanel content = new JPanel(new BorderLayout(0, 15));
        content.setBackground(BG);
        content.setBorder(new EmptyBorder(25, 30, 15, 30));

        JPanel titleBlock = new JPanel(new BorderLayout());
        titleBlock.setOpaque(false);
        JPanel titles = new JPanel(new BorderLayout(0, 5));
        titles.setOpaque(false);
        JLabel title = new JLabel("Past Receipts");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(TEXT);
        titles.add(title, BorderLayout.NORTH);
        JLabel description = new JLabel("Completed POS transactions, newest first.");
        description.setFont(new Font("SansSerif", Font.PLAIN, 12));
        description.setForeground(GRAY);
        titles.add(description, BorderLayout.SOUTH);
        titleBlock.add(titles, BorderLayout.WEST);
        content.add(titleBlock, BorderLayout.NORTH);

        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(Color.WHITE);
        tableCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(218, 230, 235)),
                new EmptyBorder(12, 12, 12, 12)));

        table.setRowHeight(42);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setForeground(TEXT);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(new Color(218, 240, 239));
        table.setSelectionForeground(TEXT);
        table.setGridColor(new Color(225, 235, 238));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 10));
        table.getTableHeader().setBackground(DARK_BLUE);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setPreferredSize(new Dimension(0, 40));
        table.getTableHeader().setReorderingAllowed(false);
        table.getColumnModel().getColumn(0).setPreferredWidth(130);
        table.getColumnModel().getColumn(1).setPreferredWidth(220);
        table.getColumnModel().getColumn(2).setPreferredWidth(180);
        table.getColumnModel().getColumn(3).setPreferredWidth(180);
        table.getColumnModel().getColumn(4).setPreferredWidth(120);
        table.getColumnModel().getColumn(5).setPreferredWidth(100);
        table.getColumnModel().getColumn(5).setCellRenderer(new EditDateRenderer());
        table.getColumnModel().getColumn(5).setCellEditor(new EditDateEditor());
        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                viewButton.setEnabled(table.getSelectedRow() >= 0);
            }
        });
        tableCard.add(new JScrollPane(table), BorderLayout.CENTER);
        content.add(tableCard, BorderLayout.CENTER);

        content.add(createSalesSummary(), BorderLayout.SOUTH);
        return content;
    }

    private JPanel createSalesSummary() {
        JPanel summary = new JPanel(new BorderLayout(12, 0));
        summary.setBackground(Color.WHITE);
        summary.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(218, 230, 235)),
                new EmptyBorder(12, 16, 12, 16)));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        controls.setOpaque(false);
        controls.add(createLabel("Sales for:", new Font("SansSerif", Font.BOLD, 12), TEXT));
        salesDateDisplay.setEditable(false);
        salesDateDisplay.setFocusable(false);
        salesDateDisplay.setHorizontalAlignment(JTextField.CENTER);
        salesDateDisplay.setFont(new Font("SansSerif", Font.PLAIN, 12));
        salesDateDisplay.setBackground(Color.WHITE);
        salesDateDisplay.setPreferredSize(new Dimension(118, 32));
        controls.add(salesDateDisplay);

        JPanel periodNavigation = new JPanel(new GridLayout(2, 1, 0, 0));
        periodNavigation.setOpaque(false);
        previousPeriodButton.setFocusable(false);
        previousPeriodButton.setToolTipText("Previous period");
        nextPeriodButton.setFocusable(false);
        nextPeriodButton.setToolTipText("Next period");
        Dimension arrowSize = new Dimension(22, 15);
        previousPeriodButton.setPreferredSize(arrowSize);
        nextPeriodButton.setPreferredSize(arrowSize);
        periodNavigation.add(previousPeriodButton);
        periodNavigation.add(nextPeriodButton);
        controls.add(periodNavigation);
        controls.add(calendarButton);
        controls.add(salesPeriod);

        JPanel totalBlock = new JPanel();
        totalBlock.setOpaque(false);
        totalBlock.setLayout(new BoxLayout(totalBlock, BoxLayout.Y_AXIS));
        salesTotal.setFont(new Font("SansSerif", Font.BOLD, 22));
        salesTotal.setForeground(GREEN);
        salesRange.setFont(new Font("SansSerif", Font.PLAIN, 11));
        salesRange.setForeground(GRAY);
        totalBlock.add(salesTotal);
        totalBlock.add(salesRange);

        calendarButton.addActionListener(event -> showSalesCalendar());
        previousPeriodButton.addActionListener(event -> moveSalesPeriod(-1));
        nextPeriodButton.addActionListener(event -> moveSalesPeriod(1));
        salesPeriod.addActionListener(event -> {
            updateSalesDateControls();
            refreshSalesSummary();
        });
        updateSalesDateControls();
        summary.add(controls, BorderLayout.WEST);
        summary.add(totalBlock, BorderLayout.EAST);
        refreshSalesSummary();
        return summary;
    }

    private void updateSalesDateControls() {
        salesDateDisplay.setText(selectedSalesDate.format(SALES_DATE_FORMAT));
        boolean daySelected = "Day".equals(salesPeriod.getSelectedItem());
        calendarButton.setVisible(daySelected);
        previousPeriodButton.getParent().setVisible(!daySelected);
        previousPeriodButton.getParent().revalidate();
    }

    private void moveSalesPeriod(int direction) {
        String period = (String) salesPeriod.getSelectedItem();
        if ("Week".equals(period)) {
            selectedSalesDate = selectedSalesDate.plusWeeks(direction);
        } else if ("Month".equals(period)) {
            selectedSalesDate = selectedSalesDate.plusMonths(direction);
        }
        updateSalesDateControls();
        refreshSalesSummary();
    }

    private void showSalesCalendar() {
        if (!"Day".equals(salesPeriod.getSelectedItem())) {
            return;
        }
        JPopupMenu popup = new JPopupMenu();
        JPanel calendar = new JPanel(new BorderLayout(4, 6));
        calendar.setBorder(new EmptyBorder(8, 8, 8, 8));
        calendar.setPreferredSize(new Dimension(250, 230));

        YearMonth[] displayedMonth = {YearMonth.from(selectedSalesDate)};
        JPanel monthHeader = new JPanel(new BorderLayout());
        JButton previousMonth = new JButton("<");
        JButton nextMonth = new JButton(">");
        JLabel monthLabel = new JLabel("", SwingConstants.CENTER);
        monthLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        monthHeader.add(previousMonth, BorderLayout.WEST);
        monthHeader.add(monthLabel, BorderLayout.CENTER);
        monthHeader.add(nextMonth, BorderLayout.EAST);
        calendar.add(monthHeader, BorderLayout.NORTH);

        JPanel days = new JPanel(new GridLayout(0, 7, 2, 2));
        calendar.add(days, BorderLayout.CENTER);
        Runnable updateMonth = () -> {
            YearMonth month = displayedMonth[0];
            monthLabel.setText(month.getMonth().getDisplayName(TextStyle.FULL, Locale.getDefault())
                    + " " + month.getYear());
            days.removeAll();
            for (DayOfWeek day : DayOfWeek.values()) {
                JLabel label = new JLabel(day.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                        SwingConstants.CENTER);
                label.setFont(new Font("SansSerif", Font.BOLD, 10));
                days.add(label);
            }
            LocalDate monthFirstDay = month.atDay(1);
            int offset = monthFirstDay.getDayOfWeek().getValue() - DayOfWeek.MONDAY.getValue();
            for (int index = 0; index < offset; index++) {
                days.add(new JLabel());
            }
            for (int day = 1; day <= month.lengthOfMonth(); day++) {
                LocalDate date = month.atDay(day);
                JButton dayButton = new JButton(String.valueOf(day));
                dayButton.setMargin(new Insets(2, 2, 2, 2));
                if (date.equals(selectedSalesDate)) {
                    dayButton.setBackground(new Color(218, 240, 239));
                }
                dayButton.addActionListener(event -> {
                    selectedSalesDate = date;
                    popup.setVisible(false);
                    updateSalesDateControls();
                    refreshSalesSummary();
                });
                days.add(dayButton);
            }
            days.revalidate();
            days.repaint();
        };
        previousMonth.addActionListener(event -> {
            displayedMonth[0] = displayedMonth[0].minusMonths(1);
            updateMonth.run();
        });
        nextMonth.addActionListener(event -> {
            displayedMonth[0] = displayedMonth[0].plusMonths(1);
            updateMonth.run();
        });
        updateMonth.run();
        popup.add(calendar);
        popup.show(calendarButton, 0, calendarButton.getHeight());
    }

    private JPanel createFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(BG);
        footer.setBorder(new EmptyBorder(5, 30, 22, 30));

        JLabel hint = new JLabel("Select a receipt to inspect its full details.");
        hint.setFont(new Font("SansSerif", Font.PLAIN, 11));
        hint.setForeground(GRAY);
        footer.add(hint, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        viewButton.setEnabled(false);
        styleButton(viewButton, true);
        viewButton.addActionListener(event -> showSelectedReceipt());
        JButton closeButton = new JButton("Close");
        styleButton(closeButton, false);
        closeButton.addActionListener(event -> dispose());
        actions.add(viewButton);
        actions.add(closeButton);
        footer.add(actions, BorderLayout.EAST);
        return footer;
    }

    private void refreshReceipts() {
        model.setRowCount(0);
        displayedReceipts.clear();
        List<POSReceiptDatabase.Receipt> receipts = POSReceiptDatabase.findAll();
        for (int index = receipts.size() - 1; index >= 0; index--) {
            POSReceiptDatabase.Receipt receipt = receipts.get(index);
            displayedReceipts.add(receipt);
            model.addRow(new Object[]{
                    receipt.receiptNumber(),
                    receipt.createdAt().format(DATE_FORMAT),
                    receipt.staff(),
                    receipt.paymentMethod(),
                    String.format("₱%.2f", receipt.total()),
                    "Edit"
            });
        }
        count.setText(String.valueOf(displayedReceipts.size()));
        viewButton.setEnabled(false);
        refreshSalesSummary();
    }

    private void showSelectedReceipt() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0 || selectedRow >= displayedReceipts.size()) {
            return;
        }
        POSReceiptDatabase.Receipt receipt = displayedReceipts.get(selectedRow);
        JComponent receiptContent;
        if (POSReceiptTemplate.isHtml(receipt.receiptText())) {
            JEditorPane receiptPane = POSReceiptTemplate.createPane(receipt.receiptText());
            receiptPane.setPreferredSize(new Dimension(360, 620));
            receiptContent = receiptPane;
        } else {
            JTextArea receiptText = new JTextArea(receipt.receiptText());
            receiptText.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
            receiptText.setEditable(false);
            receiptText.setLineWrap(false);
            receiptText.setBorder(new EmptyBorder(14, 14, 14, 14));
            receiptContent = receiptText;
        }
        JScrollPane scroll = new JScrollPane(receiptContent);
        scroll.setPreferredSize(new Dimension(430, 520));
        JOptionPane.showMessageDialog(this, scroll, receipt.receiptNumber(), JOptionPane.PLAIN_MESSAGE);
    }

    private void editReceiptDate(int row) {
        if (row < 0 || row >= displayedReceipts.size()) {
            return;
        }
        POSReceiptDatabase.Receipt receipt = displayedReceipts.get(row);
        LocalDate currentDate = receipt.createdAt().toLocalDate();
        Date initialDate = Date.from(currentDate.atStartOfDay(
                java.time.ZoneId.systemDefault()).toInstant());
        JSpinner datePicker = new JSpinner(new SpinnerDateModel(initialDate, null, null,
                java.util.Calendar.DAY_OF_MONTH));
        datePicker.setEditor(new JSpinner.DateEditor(datePicker, "MMM dd, yyyy"));
        int result = JOptionPane.showConfirmDialog(this, datePicker,
                "Set receipt date - " + receipt.receiptNumber(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }
        LocalDate selectedDate = ((Date) datePicker.getValue()).toInstant()
                .atZone(java.time.ZoneId.systemDefault()).toLocalDate();
        if (!POSReceiptDatabase.setReceiptDate(receipt.receiptNumber(), selectedDate)) {
            JOptionPane.showMessageDialog(this, "The receipt date could not be updated.",
                    "Date update failed", JOptionPane.WARNING_MESSAGE);
            return;
        }
        refreshReceipts();
    }

    private void refreshSalesSummary() {
        LocalDate selectedDate = selectedSalesDate;
        LocalDate startDate;
        LocalDate endDate;
        String period = (String) salesPeriod.getSelectedItem();
        if ("Week".equals(period)) {
            startDate = selectedDate.with(DayOfWeek.MONDAY);
            endDate = startDate.plusDays(6);
        } else if ("Month".equals(period)) {
            YearMonth month = YearMonth.from(selectedDate);
            startDate = month.atDay(1);
            endDate = month.atEndOfMonth();
        } else {
            startDate = selectedDate;
            endDate = selectedDate;
        }
        double total = POSReceiptDatabase.findAll().stream()
                .filter(receipt -> {
                    LocalDate receiptDate = receipt.createdAt().toLocalDate();
                    return !receiptDate.isBefore(startDate) && !receiptDate.isAfter(endDate);
                })
                .mapToDouble(POSReceiptDatabase.Receipt::total)
                .sum();
        salesTotal.setText(String.format("₱%.2f", total));
        salesRange.setText(startDate.equals(endDate)
                ? DAY_FORMAT.format(startDate)
                : DAY_FORMAT.format(startDate) + " - " + DAY_FORMAT.format(endDate));
    }

    private static JLabel createLabel(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    private final class EditDateRenderer extends JButton implements TableCellRenderer {
        private EditDateRenderer() {
            setText("Edit");
            styleButton(this, false);
        }

        @Override
        public Component getTableCellRendererComponent(JTable source, Object value, boolean selected,
                boolean focused, int row, int column) {
            return this;
        }
    }

    private final class EditDateEditor extends AbstractCellEditor implements TableCellEditor {
        private final JButton button = new JButton("Edit");
        private int row;

        private EditDateEditor() {
            styleButton(button, false);
            button.addActionListener(event -> {
                int receiptRow = row;
                fireEditingStopped();
                SwingUtilities.invokeLater(() -> editReceiptDate(receiptRow));
            });
        }

        @Override
        public Object getCellEditorValue() {
            return "Edit";
        }

        @Override
        public Component getTableCellEditorComponent(JTable source, Object value,
                boolean selected, int row, int column) {
            this.row = source.convertRowIndexToModel(row);
            return button;
        }
    }

    private static void styleButton(JButton button, boolean primary) {
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setBackground(primary ? DARK_BLUE : Color.WHITE);
        button.setForeground(primary ? Color.WHITE : TEXT);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(primary ? DARK_BLUE : new Color(205, 220, 228)),
                new EmptyBorder(8, 14, 8, 14)));
    }
}
