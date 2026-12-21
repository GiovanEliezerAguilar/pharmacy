package finalproject;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public final class InventoryManagementUI {

    private static final String[] MEDICINE_CATEGORIES = {
            "Pain Relief", "Antibiotics", "Digestive", "Heart", "Allergy"
    };
    private static final Color BACKGROUND = new Color(226, 245, 232);
    private static final Color GREEN = new Color(92, 166, 112);
    private static final Color TEXT_GREEN = new Color(55, 105, 70);
    private static final Color BORDER = new Color(215, 225, 218);
    private static final int LOW_STOCK_LIMIT = 10;

    private InventoryManagementUI() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> createAndShowGui("admin"));
    }

    public static void createAndShowGui(String username) {
        JFrame frame = new JFrame("ApotheCare Inventory - Staff: " + username);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(980, 620);
        frame.setLocationRelativeTo(null);
        frame.setContentPane(createContent(frame));
        frame.setVisible(true);
    }

    private static JPanel createContent(JFrame frame) {
        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBackground(BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JPanel header = new JPanel(new BorderLayout(8, 0));
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        JLabel title = new JLabel("Inventory Management");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(TEXT_GREEN);
        header.add(title, BorderLayout.WEST);
        JLabel subtitle = new JLabel("Manage medicines, pricing, and stock levels");
        subtitle.setForeground(new Color(100, 110, 105));
        header.add(subtitle, BorderLayout.CENTER);
        content.add(header, BorderLayout.NORTH);

        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"Barcode", "Medicine", "Category", "Price", "Stock", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model);
        table.setRowHeight(30);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.getTableHeader().setReorderingAllowed(false);
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);
        refreshTable(model);

        JTextField searchField = new JTextField();
        searchField.setPreferredSize(new Dimension(260, 34));
        searchField.setToolTipText("Search by barcode, medicine, or category");
        searchField.getDocument().addDocumentListener((SimpleDocumentListener) event ->
                sorter.setRowFilter(searchField.getText().trim().isEmpty()
                        ? null : RowFilter.regexFilter("(?i)" + quote(searchField.getText()))));

        JLabel lowStockLabel = new JLabel();
        refreshLowStockLabel(lowStockLabel);
        JPanel toolbar = new JPanel(new BorderLayout(8, 0));
        toolbar.setOpaque(false);
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        searchPanel.setOpaque(false);
        searchPanel.add(new JLabel("Search: "));
        searchPanel.add(searchField);
        toolbar.add(searchPanel, BorderLayout.WEST);
        lowStockLabel.setForeground(new Color(180, 90, 55));
        toolbar.add(lowStockLabel, BorderLayout.EAST);

        JPanel tablePanel = new JPanel(new BorderLayout(0, 8));
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        tablePanel.add(toolbar, BorderLayout.NORTH);
        tablePanel.add(new JScrollPane(table), BorderLayout.CENTER);
        content.add(tablePanel, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton addButton = createActionButton("Add Medicine");
        addButton.addActionListener(event -> showItemDialog(frame, model, null, lowStockLabel));
        JButton editButton = createActionButton("Edit Selected");
        editButton.addActionListener(event -> editSelected(frame, table, model, lowStockLabel));
        JButton adjustButton = createActionButton("Adjust Stock");
        adjustButton.addActionListener(event -> adjustSelectedStock(frame, table, model, lowStockLabel));
        JButton deleteButton = createActionButton("Delete Selected");
        deleteButton.addActionListener(event -> deleteSelected(frame, table, model, lowStockLabel));
        actions.add(addButton);
        actions.add(editButton);
        actions.add(adjustButton);
        actions.add(deleteButton);
        content.add(actions, BorderLayout.SOUTH);
        return content;
    }

    private static JButton createActionButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(GREEN);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        return button;
    }

    private static void showItemDialog(JFrame frame, DefaultTableModel model, InventoryDatabase.Medicine existing,
            JLabel lowStockLabel) {
        JTextField barcode = new JTextField(existing == null ? "" : existing.barcode());
        JTextField name = new JTextField(existing == null ? "" : existing.name());
        JComboBox<String> category = new JComboBox<>(MEDICINE_CATEGORIES);
        if (existing != null) {
            category.setSelectedItem(existing.category());
        }
        JTextField price = new JTextField(existing == null ? "" : String.valueOf(existing.price()));
        JTextField stock = new JTextField(existing == null ? "" : String.valueOf(existing.stock()));
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Barcode:")); form.add(barcode);
        form.add(new JLabel("Medicine:")); form.add(name);
        form.add(new JLabel("Category:")); form.add(category);
        form.add(new JLabel("Price:")); form.add(price);
        form.add(new JLabel("Stock:")); form.add(stock);
        int result = JOptionPane.showConfirmDialog(frame, form,
                existing == null ? "Add Medicine" : "Edit Medicine",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;
        try {
            if (barcode.getText().trim().isEmpty() || name.getText().trim().isEmpty()) {
                throw new IllegalArgumentException();
            }
            double parsedPrice = Double.parseDouble(price.getText().trim());
            int parsedStock = Integer.parseInt(stock.getText().trim());
            if (parsedPrice < 0 || parsedStock < 0) throw new IllegalArgumentException();
            String selectedCategory = (String) category.getSelectedItem();
            if (existing == null) {
                InventoryDatabase.add(new InventoryDatabase.Medicine(barcode.getText().trim(), name.getText().trim(),
                    name.getText().trim(), selectedCategory, parsedPrice, parsedStock));
            } else {
                existing.update(barcode.getText().trim(), name.getText().trim(), existing.barcodeName(),
                    selectedCategory, parsedPrice, parsedStock);
            }
            refreshTable(model);
            refreshLowStockLabel(lowStockLabel);
        } catch (IllegalArgumentException exception) {
            JOptionPane.showMessageDialog(frame, "Enter valid text, price, and non-negative stock.",
                    "Invalid medicine", JOptionPane.WARNING_MESSAGE);
        }
    }

    private static void editSelected(JFrame frame, JTable table, DefaultTableModel model, JLabel lowStockLabel) {
        InventoryDatabase.Medicine item = selectedItem(table);
        if (item == null) return;
        showItemDialog(frame, model, item, lowStockLabel);
    }

    private static void adjustSelectedStock(JFrame frame, JTable table, DefaultTableModel model, JLabel lowStockLabel) {
        InventoryDatabase.Medicine item = selectedItem(table);
        if (item == null) return;
        String value = JOptionPane.showInputDialog(frame, "New stock quantity:", item.stock());
        if (value == null) return;
        try {
            int stock = Integer.parseInt(value.trim());
            if (stock < 0) throw new NumberFormatException();
            item.update(item.barcode(), item.name(), item.barcodeName(), item.category(), item.price(), stock);
            refreshTable(model);
            refreshLowStockLabel(lowStockLabel);
        } catch (NumberFormatException exception) {
            JOptionPane.showMessageDialog(frame, "Stock must be a non-negative whole number.",
                    "Invalid stock", JOptionPane.WARNING_MESSAGE);
        }
    }

    private static void deleteSelected(JFrame frame, JTable table, DefaultTableModel model, JLabel lowStockLabel) {
        InventoryDatabase.Medicine item = selectedItem(table);
        if (item == null) return;
        int result = JOptionPane.showConfirmDialog(frame, "Delete " + item.name() + "?",
                "Confirm deletion", JOptionPane.YES_NO_OPTION);
        if (result == JOptionPane.YES_OPTION) {
            InventoryDatabase.delete(item);
            refreshTable(model);
            refreshLowStockLabel(lowStockLabel);
        }
    }

    private static InventoryDatabase.Medicine selectedItem(JTable table) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(table, "Select a medicine first.", "No selection", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        return InventoryDatabase.findAll().get(table.convertRowIndexToModel(selectedRow));
    }

    private static void refreshTable(DefaultTableModel model) {
        model.setRowCount(0);
        for (InventoryDatabase.Medicine item : InventoryDatabase.findAll()) {
            model.addRow(new Object[]{item.barcode(), item.name(), item.category(),
                String.format("$%.2f", item.price()), item.stock(),
                item.stock() <= LOW_STOCK_LIMIT ? "Low stock" : "In stock"});
        }
    }

    private static void refreshLowStockLabel(JLabel label) {
        long count = InventoryDatabase.findAll().stream().filter(item -> item.stock() <= LOW_STOCK_LIMIT).count();
        label.setText(count + " low-stock item" + (count == 1 ? "" : "s"));
    }

    private static String quote(String value) {
        return java.util.regex.Pattern.quote(value);
    }

    @FunctionalInterface
    private interface SimpleDocumentListener extends javax.swing.event.DocumentListener {
        void update(javax.swing.event.DocumentEvent event);

        @Override default void insertUpdate(javax.swing.event.DocumentEvent event) { update(event); }
        @Override default void removeUpdate(javax.swing.event.DocumentEvent event) { update(event); }
        @Override default void changedUpdate(javax.swing.event.DocumentEvent event) { update(event); }
    }
}