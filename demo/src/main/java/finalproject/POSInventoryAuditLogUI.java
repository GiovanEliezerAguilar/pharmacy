package finalproject;

import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

// Shows managers who changed inventory, what changed, and why.
public final class POSInventoryAuditLogUI extends JFrame {

    private static final Color BLUE = new Color(38, 120, 190);
    private static final Color DARK_BLUE = new Color(25, 82, 145);
    private static final Color GREEN = new Color(45, 160, 115);
    private static final Color BG = new Color(242, 249, 252);
    private static final Color TEXT = new Color(35, 55, 70);
    private static final Color GRAY = new Color(100, 116, 128);
    private static final DateTimeFormatter TIMESTAMP =
            DateTimeFormatter.ofPattern("MMM d, yyyy h:mm:ss a");

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"DATE & TIME", "USER", "ACTION", "PRODUCT", "DETAILS / REASON"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private POSInventoryAuditLogUI(String username) {
        setTitle("ApoTheCare | Inventory Audit Log");
        setSize(1100, 650);
        setMinimumSize(new Dimension(900, 520));
        setResizable(false);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);
        root.add(header(username), BorderLayout.NORTH);
        root.add(content(), BorderLayout.CENTER);
        root.add(footer(), BorderLayout.SOUTH);
        setContentPane(root);
        refreshEntries();
    }

    public static void createAndShowGui(String username) {
        SwingUtilities.invokeLater(() -> {
            if (!"Manager".equalsIgnoreCase(LoginStaffAuthService.getRole(username))) {
                JOptionPane.showMessageDialog(null, "Only a manager can open the inventory audit log.",
                        "Access denied", JOptionPane.WARNING_MESSAGE);
                return;
            }
            new POSInventoryAuditLogUI(username).setVisible(true);
        });
    }

    private JPanel header(String username) {
        JPanel header = gradient(DARK_BLUE, GREEN);
        header.setBorder(new EmptyBorder(18, 30, 18, 30));

        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.add(label("ApoTheCare", new Font("Georgia", Font.BOLD, 25), Color.WHITE));
        brand.add(label("PHARMACY - INVENTORY AUDIT", new Font("SansSerif", Font.BOLD, 9),
                new Color(220, 240, 250)));
        header.add(brand, BorderLayout.WEST);

        JPanel badge = new JPanel();
        badge.setBackground(new Color(255, 255, 255, 40));
        badge.setBorder(new EmptyBorder(7, 12, 7, 12));
        badge.add(label("VIEWING AS  " + username, new Font("SansSerif", Font.BOLD, 10), Color.WHITE));
        header.add(badge, BorderLayout.EAST);
        return header;
    }

    private static JPanel gradient(Color start, Color end) {
        JPanel panel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D graphics2D = (Graphics2D) graphics.create();
                graphics2D.setPaint(new GradientPaint(0, 0, start, getWidth(), 0, end));
                graphics2D.fillRect(0, 0, getWidth(), getHeight());
                graphics2D.dispose();
            }
        };
        panel.setOpaque(false);
        return panel;
    }

    private JPanel content() {
        JPanel content = new JPanel(new BorderLayout(0, 15));
        content.setBackground(BG);
        content.setBorder(new EmptyBorder(24, 30, 10, 30));

        JPanel title = new JPanel();
        title.setOpaque(false);
        title.setLayout(new BoxLayout(title, BoxLayout.Y_AXIS));
        title.add(label("Inventory Audit Log", new Font("SansSerif", Font.BOLD, 22), TEXT));
        title.add(label("Review inventory changes and manager-approved staff access.",
                new Font("SansSerif", Font.PLAIN, 12), GRAY));
        content.add(title, BorderLayout.NORTH);

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(14, 14, 14, 14));

        JTable table = new JTable(model);
        table.setRowHeight(40);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.setForeground(TEXT);
        table.setBackground(Color.WHITE);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(new Color(218, 240, 239));
        table.setGridColor(new Color(220, 232, 236));
        table.setAutoCreateRowSorter(true);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 10));
        table.getTableHeader().setBackground(DARK_BLUE);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setPreferredSize(new Dimension(0, 38));
        table.getTableHeader().setReorderingAllowed(false);
        table.getColumnModel().getColumn(0).setPreferredWidth(155);
        table.getColumnModel().getColumn(1).setPreferredWidth(100);
        table.getColumnModel().getColumn(2).setPreferredWidth(180);
        table.getColumnModel().getColumn(3).setPreferredWidth(170);
        table.getColumnModel().getColumn(4).setPreferredWidth(450);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);
        card.add(scroll, BorderLayout.CENTER);
        content.add(card, BorderLayout.CENTER);
        return content;
    }

    private JPanel footer() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(new Color(248, 252, 253));
        footer.setBorder(new EmptyBorder(12, 30, 18, 30));
        footer.add(label("Audit history is recorded as inventory changes occur",
                new Font("SansSerif", Font.PLAIN, 11), GREEN), BorderLayout.WEST);

        JButton refresh = new JButton("REFRESH");
        refresh.setFont(new Font("SansSerif", Font.BOLD, 11));
        refresh.setForeground(Color.WHITE);
        refresh.setBackground(BLUE);
        refresh.setFocusPainted(false);
        refresh.setBorderPainted(false);
        refresh.setPreferredSize(new Dimension(115, 38));
        refresh.addActionListener(event -> refreshEntries());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        actions.setOpaque(false);
        actions.add(refresh);
        footer.add(actions, BorderLayout.EAST);
        return footer;
    }

    private void refreshEntries() {
        model.setRowCount(0);
        List<POSInventoryDatabase.AuditEntry> entries = POSInventoryDatabase.findAuditEntries();
        for (POSInventoryDatabase.AuditEntry entry : entries) {
            model.addRow(new Object[]{
                    entry.timestamp().format(TIMESTAMP),
                    entry.actor(),
                    entry.action(),
                    entry.product() + (entry.barcode().isBlank() ? "" : " (" + entry.barcode() + ")"),
                    entry.details()
            });
        }
    }

    private static JLabel label(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }
}
