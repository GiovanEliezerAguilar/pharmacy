package finalproject;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;

// Lets receiving-counter staff call and complete paid or unpaid queue tickets.
public class ReceivingUI extends JFrame {

    

    private static final Color BLUE = new Color(38, 120, 190);
    private static final Color DARK_BLUE = new Color(25, 82, 145);
    private static final Color GREEN = new Color(45, 160, 115);
    private static final Color DARK_GREEN = new Color(32, 125, 91);
    private static final Color BG = new Color(242, 249, 252);
    private static final Color TEXT = new Color(35, 55, 70);
    private static final Color GRAY = new Color(100, 116, 128);
    private static final Color ORANGE = new Color(218, 126, 45);

    private static final Font TITLE =
            new Font("SansSerif", Font.BOLD, 22);

    private static final Font BUTTON_FONT =
            new Font("SansSerif", Font.BOLD, 12);

    

    static class Order {
        String ticket, service, status;

        Order(KioskQueueTicket ticket) {
            this.ticket = ticket.ticketNumber();
            this.service = ticket.service();
            this.status = ticket.paid() ? "Paid / Waiting" : "Unpaid";
        }
    }

    private final List<Order> orders = new ArrayList<>();

    private DefaultTableModel model;
    private JTable table;
    private JLabel serving, count;
    private JButton call, finish, cancelUnpaid;
    private Order current;


    public ReceivingUI() {
        setTitle("ApoTheCare | Receiving Counter");
        setUndecorated(true);
        setSize(1050, 700);
        setMinimumSize(new Dimension(900, 600));
        setResizable(false);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);

        root.add(header(), BorderLayout.NORTH);
        root.add(content(), BorderLayout.CENTER);
        root.add(footer(), BorderLayout.SOUTH);

        add(root);

        call.addActionListener(this::callPatient);
        finish.addActionListener(this::finishPatient);

        loadQueue();

        Timer queueRefreshTimer = new Timer(10000, e -> {
            if (current == null) loadQueue();
        });
        queueRefreshTimer.start();
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent event) {
                queueRefreshTimer.stop();
                ApplicationLauncher.closeAllWindows();
            }
        });
    }


    private JPanel header() {
        JPanel p = gradient(DARK_BLUE, GREEN);
        p.setBorder(new EmptyBorder(18, 30, 18, 30));

        JPanel brand = column();
        brand.add(label(
                "ApoTheCare",
                new Font("Georgia", Font.BOLD, 25),
                Color.WHITE
        ));
        brand.add(label(
                "PHARMACY • RECEIVING COUNTER",
                new Font("SansSerif", Font.BOLD, 9),
                new Color(220, 240, 250)
        ));

        JPanel right = new JPanel(new FlowLayout(
                FlowLayout.RIGHT, 10, 0
        ));
        right.setOpaque(false);
        right.add(badge("●  COUNTER OPEN"));

        JPanel now = card(Color.WHITE);
        now.setBorder(new EmptyBorder(8, 15, 8, 15));

        JPanel nowText = column();
        nowText.add(label("NOW RECEIVING",
                new Font("SansSerif", Font.BOLD, 9), GRAY));

        serving = label("---",
                new Font("SansSerif", Font.BOLD, 17),
                DARK_GREEN);

        nowText.add(serving);
        now.add(nowText);
        right.add(now);

        JButton close = new JButton("\u00D7");
        close.setFont(new Font("SansSerif", Font.BOLD, 22));
        close.setForeground(Color.WHITE);
        close.setBackground(new Color(255, 255, 255, 45));
        close.setFocusPainted(false);
        close.setBorderPainted(false);
        close.setContentAreaFilled(false);
        close.setCursor(new Cursor(Cursor.HAND_CURSOR));
        close.setPreferredSize(new Dimension(38, 38));
        close.addActionListener(event -> {
            if (ModernDialogs.confirm(this, "Close receiving counter",
                    "Are you sure you want to close the receiving counter?",
                    "Close", "Cancel")) {
                dispose();
            }
        });
        right.add(close);

        p.add(brand, BorderLayout.WEST);
        p.add(right, BorderLayout.EAST);

        return p;
    }

   

    private JPanel content() {
        JPanel main = new JPanel(new BorderLayout(0, 15));
        main.setBackground(BG);
        main.setBorder(new EmptyBorder(25, 30, 10, 30));

        
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JPanel title = column();
        title.add(label("Receiving Queue", TITLE, TEXT));
        title.add(label(
                "Call waiting tickets and process customer orders.",
                new Font("SansSerif", Font.PLAIN, 12),
                GRAY
        ));

    
        JPanel waiting = gradient(
                new Color(231, 244, 252),
                new Color(232, 248, 240)
        );
        waiting.setBorder(new EmptyBorder(8, 15, 8, 15));

        JPanel waitText = column();
        waitText.add(label(
                "WAITING",
                new Font("SansSerif", Font.BOLD, 9),
                DARK_BLUE
        ));

        count = label(
                "0",
                new Font("SansSerif", Font.BOLD, 18),
                DARK_GREEN
        );

        waitText.add(count);
        waiting.add(waitText);

        top.add(title, BorderLayout.WEST);
        top.add(waiting, BorderLayout.EAST);

        main.add(top, BorderLayout.NORTH);

       
        JPanel tableCard = card(Color.WHITE);
        tableCard.setBorder(new EmptyBorder(18, 18, 18, 18));

        JPanel tableTitle = new JPanel(new BorderLayout());
        tableTitle.setOpaque(false);

        tableTitle.add(label(
                "Patient Queue",
                new Font("SansSerif", Font.BOLD, 14),
                DARK_GREEN
        ), BorderLayout.WEST);

        tableTitle.add(label(
                "Select a ticket to begin receiving",
                new Font("SansSerif", Font.PLAIN, 11),
                GRAY
        ), BorderLayout.EAST);

        tableCard.add(tableTitle, BorderLayout.NORTH);

        createTable();

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));
        scroll.getViewport().setBackground(Color.WHITE);

        tableCard.add(scroll, BorderLayout.CENTER);
        main.add(tableCard, BorderLayout.CENTER);

        return main;
    }

    

    private void createTable() {

        model = new DefaultTableModel(
                new String[]{
                        "QUEUE NO.",
                        "SERVICE",
                        "STATUS"
                }, 0
        ) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(52);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setForeground(TEXT);
        table.setBackground(Color.WHITE);
        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );
        table.setSelectionBackground(
                new Color(218, 240, 239)
        );
        table.setSelectionForeground(TEXT);
        table.setGridColor(new Color(205, 225, 230));

        table.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 10)
        );
        table.getTableHeader().setBackground(DARK_BLUE);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setPreferredSize(
                new Dimension(0, 40)
        );
        table.getTableHeader().setReorderingAllowed(false);

        table.getColumnModel().getColumn(0).setPreferredWidth(150);
        table.getColumnModel().getColumn(1).setPreferredWidth(520);
        table.getColumnModel().getColumn(2).setPreferredWidth(180);

      
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(JLabel.CENTER);
        center.setForeground(DARK_BLUE);
        center.setFont(new Font("SansSerif", Font.BOLD, 14));

        table.getColumnModel()
                .getColumn(0)
                .setCellRenderer(center);

        
        table.getColumnModel()
                .getColumn(2)
                .setCellRenderer(new DefaultTableCellRenderer() {
                    public Component getTableCellRendererComponent(
                            JTable t, Object value, boolean selected,
                            boolean focused, int row, int column) {

                        JLabel l = (JLabel) super
                                .getTableCellRendererComponent(
                                        t, value, selected,
                                        focused, row, column
                                );

                        l.setHorizontalAlignment(JLabel.CENTER);
                        l.setFont(BUTTON_FONT);

                        l.setForeground(
                                String.valueOf(value)
                                        .startsWith("Receiving")
                                        ? ORANGE
                                        : "Unpaid".equals(String.valueOf(value))
                                                ? ORANGE
                                                : GREEN
                        );

                        return l;
                    }
                });
        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                updateCancelButton();
            }
        });
    }

    

    private JPanel footer() {

        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(new Color(248, 252, 253));
        p.setBorder(new EmptyBorder(15, 30, 20, 30));

        p.add(label(
                "●  Ready to serve patients",
                new Font("SansSerif", Font.PLAIN, 11),
                GREEN
        ), BorderLayout.WEST);

        JPanel buttons = new JPanel(new FlowLayout(
                FlowLayout.RIGHT, 9, 0
        ));
        buttons.setOpaque(false);

        JButton display = button(
                "QUEUE DISPLAY",
                DARK_BLUE,
                150
        );

        call = button(
                "CALL RECEIVE",
                BLUE,
                155
        );

        finish = button(
                "RECEIVE & FINISH",
                DARK_GREEN,
                170
        );

        cancelUnpaid = button(
                "CANCEL UNPAID",
                ORANGE,
                145
        );
        cancelUnpaid.setEnabled(false);
        cancelUnpaid.addActionListener(this::cancelUnpaidTicket);
        finish.setEnabled(false);

        display.addActionListener(e -> KioskQueueDisplay.createAndShowGui());

        buttons.add(display);
        buttons.add(call);
        buttons.add(cancelUnpaid);
        buttons.add(finish);

        p.add(buttons, BorderLayout.EAST);

        return p;
    }

    private void updateCancelButton() {
        int row = table.getSelectedRow();
        cancelUnpaid.setEnabled(row >= 0
                && row < orders.size()
                && "Unpaid".equals(orders.get(table.convertRowIndexToModel(row)).status));
    }

    private void cancelUnpaidTicket(ActionEvent event) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);
        if (modelRow >= orders.size()) {
            return;
        }
        Order selectedOrder = orders.get(modelRow);
        if (!"Unpaid".equals(selectedOrder.status)) {
            message("Only unpaid waiting tickets can be canceled.", "Cancellation Unavailable");
            return;
        }

        if (!ModernDialogs.confirm(this, "Cancel unpaid ticket",
                "Cancel ticket " + selectedOrder.ticket + " at the customer's request?",
                "Cancel Ticket", "Keep Ticket")) {
            return;
        }

        String managerId = ModernDialogs.input(this, "Manager approval",
                "Enter manager ID to approve ticket cancellation:");
        if (!LoginStaffAuthService.isManagerIdValid(managerId)) {
            message("Cancellation denied. A valid manager ID is required.", "Manager Approval Failed");
            return;
        }

        if (!KioskQueueDatabase.cancelUnpaidTicket(selectedOrder.ticket)) {
            message("This ticket is no longer waiting or is no longer unpaid.",
                    "Cancellation Unavailable");
            loadQueue();
            return;
        }

        loadQueue();
        message("Unpaid ticket " + selectedOrder.ticket + " was canceled.",
                "Ticket Canceled");
    }

    

    private void callPatient(ActionEvent e) {

        if (orders.isEmpty()) {
            message(
                    "There are currently no patients waiting.",
                    "Queue Empty"
            );
            return;
        }

        int row = table.getSelectedRow();
        if (row < 0) {
            row = -1;
            for (int index = 0; index < orders.size(); index++) {
                if ("Paid / Waiting".equals(orders.get(index).status)) {
                    row = index;
                    break;
                }
            }
            if (row < 0) {
                message(
                        "There are no paid tickets waiting to be called.",
                        "Payment Required"
                );
                return;
            }
        } else {
            row = table.convertRowIndexToModel(row);
        }

        current = orders.get(row);
        if (!"Paid / Waiting".equals(current.status)) {
            message(
                    "Ticket " + current.ticket + " must be paid before it can be called.",
                    "Payment Required"
            );
            current = null;
            return;
        }

        if (KioskQueueDatabase.callTicket(
                current.ticket
        ) == null) {

            message(
                    "This ticket is no longer waiting in the queue.",
                    "Queue Updated"
            );

            current = null;
            loadQueue();
            return;
        }

        current.status = "Receiving / Dispensing...";
        orders.remove(current);

        serving.setText(current.ticket);

        call.setEnabled(false);
        finish.setEnabled(true);

        refresh();

        message(
                "Ticket " + current.ticket +
                "\n\nService:\n" +
                current.service,
                "Receiving Patient"
        );
    }

    private void finishPatient(ActionEvent e) {

        if (current == null) return;

        message(
                "Ticket " + current.ticket +
                " has been successfully completed." +
                "\n\nMedicines have been dispensed.",
                "Transaction Complete"
        );

        current = null;
        serving.setText("---");

        call.setEnabled(true);
        finish.setEnabled(false);

        loadQueue();
    }

    

    private void loadQueue() {

        orders.clear();

        for (KioskQueueTicket q : KioskQueueDatabase.findAll()) {
            orders.add(new Order(q));
        }

        refresh();
    }

    private void refresh() {

        model.setRowCount(0);

        for (Order o : orders) {
            model.addRow(new Object[]{
                    o.ticket,
                    o.service,
                    o.status
            });
        }

        if (count != null) {
            count.setText(
                    String.valueOf(orders.size())
            );
        }
        if (cancelUnpaid != null) {
            updateCancelButton();
        }
    }

    

    private static JPanel column() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(
                p, BoxLayout.Y_AXIS
        ));
        return p;
    }

    private static JPanel card(Color color) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(color);
        return p;
    }

    private static JPanel gradient(
            Color start,
            Color end
    ) {
        JPanel p = new JPanel() {
            protected void paintComponent(Graphics g) {

                Graphics2D g2 =
                        (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setPaint(new GradientPaint(
                        0, 0, start,
                        getWidth(), 0, end
                ));

                g2.fillRect(
                        0, 0,
                        getWidth(),
                        getHeight()
                );

                g2.dispose();
            }
        };

        p.setOpaque(false);
        p.setLayout(new BorderLayout());

        return p;
    }

    private static JLabel label(
            String text,
            Font font,
            Color color
    ) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    private static JPanel badge(String text) {

        JPanel p = new JPanel();
        p.setBackground(
                new Color(255, 255, 255, 40)
        );

        p.setBorder(new EmptyBorder(
                7, 12, 7, 12
        ));

        p.add(label(
                text,
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        9
                ),
                Color.WHITE
        ));

        return p;
    }

    

    private static JButton button(
            String text,
            Color color,
            int width
    ) {

        JButton b = new JButton(text) {

            protected void paintComponent(Graphics g) {

                Graphics2D g2 =
                        (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                Color start = color;
                Color end =
                        color == DARK_BLUE
                                ? BLUE
                                : GREEN;

                if (!isEnabled()) {
                    start = new Color(180, 195, 184);
                    end = new Color(160, 180, 170);

                } else if (getModel().isPressed()) {
                    start = DARK_BLUE;
                    end = DARK_GREEN;

                } else if (getModel().isRollover()) {
                    start = new Color(50, 140, 205);
                    end = new Color(55, 180, 125);
                }

                g2.setPaint(new GradientPaint(
                        0, 0, start,
                        getWidth(), 0, end
                ));

                g2.fillRoundRect(
                        0, 0,
                        getWidth(),
                        getHeight(),
                        20, 20
                );

                g2.dispose();

                super.paintComponent(g);
            }
        };

        b.setFont(BUTTON_FONT);
        b.setForeground(Color.WHITE);
        b.setPreferredSize(
                new Dimension(width, 42)
        );
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setCursor(new Cursor(
                Cursor.HAND_CURSOR
        ));

        return b;
    }

    

    private void message(
            String text,
            String title
    ) {
        ModernDialogs.message(this, title, text);
    }

    

    public static void createAndShowGui() {
        SwingUtilities.invokeLater(
                () -> new ReceivingUI().setVisible(true)
        );
    }

    public static void main(String[] args) {
        createAndShowGui();
    }
}
