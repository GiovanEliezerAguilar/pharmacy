package finalproject;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.net.URL;
import java.util.Arrays;
import java.util.List;
import java.util.TreeSet;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.text.JTextComponent;

// Lets authorized staff manage products, prices, and inventory stock.
public final class POSInventoryManagementUI {

    private static final String[] PRODUCT_TYPES = {
        POSInventoryDatabase.PRESCRIPTION, POSInventoryDatabase.NON_PRESCRIPTION
    };
    private static final Color BACKGROUND = new Color(235, 244, 252);
    private static final Color PANEL_BACKGROUND = new Color(199, 219, 239);
    private static final Color BLUE = new Color(45, 119, 190);
    private static final Color HOVER_BACKGROUND = new Color(245, 249, 253);
    private static final Color TEXT_BLUE = new Color(35, 76, 112);
    private static final Color BORDER = new Color(210, 224, 238);
    private static final Color MUTED = new Color(100, 110, 105);
    private static final Color HINT = new Color(135, 145, 150);
    private static final Color LOW_STOCK = new Color(180, 90, 55);
    private static final Color LIST_SELECTION = new Color(220, 237, 251);
    private static final int LOW_STOCK_LIMIT = 10;
    private static final int INVENTORY_CARD_COLUMNS = 4;
    private static final int FIELD_HEIGHT = 38;
    private static final String ALL_CATEGORIES = "All Categories";
    private static final String ALL_PRODUCT_TYPES = "All Products";
    private static JFrame openInventoryWindow;
    
    private static final String FONT_FAMILY = pickFontFamily();

    private POSInventoryManagementUI() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> createAndShowGui("Manager"));
    }

    private static String pickFontFamily() {
        List<String> available = Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        for (String family : new String[]{"Segoe UI", "Nunito", "Poppins", "Calibri", "Helvetica Neue"}) {
            if (available.contains(family)) {
                return family;
            }
        }
        return Font.SANS_SERIF;
    }

    private static Font font(int style, int size) {
        return new Font(FONT_FAMILY, style, size);
    }

    public static void createAndShowGui(String username) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> createAndShowGui(username));
            return;
        }
        if (openInventoryWindow != null && openInventoryWindow.isDisplayable()) {
            openInventoryWindow.toFront();
            openInventoryWindow.requestFocus();
            return;
        }

        String actor = username == null || username.isBlank() ? "Unknown" : username;
        JFrame frame = new JFrame("ApotheCare Inventory - " + actor);
        openInventoryWindow = frame;
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(980, 620);
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);
        frame.setContentPane(createContent(frame, actor));
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent event) {
                if (openInventoryWindow == frame) {
                    openInventoryWindow = null;
                }
            }
        });
        frame.setVisible(true);
    }

    private static JPanel createContent(JFrame frame, String actor) {
        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBackground(BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        Pill header = new Pill(new BorderLayout(10, 0), PANEL_BACKGROUND, BORDER, 1.5f, 26);
        header.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        JLabel title = new JLabel("Product Inventory Management");
        title.setFont(font(Font.BOLD, 22));
        title.setForeground(TEXT_BLUE);
        header.add(title, BorderLayout.WEST);
        boolean manager = "Manager".equalsIgnoreCase(LoginStaffAuthService.getRole(actor));
        JLabel subtitle = new JLabel(manager
                ? "Manager access - edit inventory and review changes"
                : "Staff access - view inventory; manager approval is required to edit");
        subtitle.setFont(font(Font.PLAIN, 13));
        subtitle.setForeground(MUTED);
        header.add(subtitle, BorderLayout.CENTER);
        content.add(header, BorderLayout.NORTH);

        HintField searchField = new HintField("Search medicines...");
        searchField.setToolTipText("Search by barcode, product, category, or type");
        Pill searchBox = fieldPill(searchField, new SearchIcon(), 250, FIELD_HEIGHT);

        JComboBox<String> categoryFilter = new JComboBox<>(getCategoryOptions());
        JComponent categoryBox = comboPill(categoryFilter, 175, FIELD_HEIGHT);
        JComboBox<String> typeFilter = new JComboBox<>(new String[]{
                ALL_PRODUCT_TYPES, PRODUCT_TYPES[0], PRODUCT_TYPES[1]});
        JComponent typeBox = comboPill(typeFilter, 170, FIELD_HEIGHT);

        JLabel lowStockLabel = new JLabel();
        lowStockLabel.setFont(font(Font.BOLD, 12));
        lowStockLabel.setForeground(LOW_STOCK);
        refreshLowStockLabel(lowStockLabel);
        Pill lowStockBadge = new Pill(new BorderLayout(), new Color(255, 238, 230), null, 0f, 32);
        lowStockBadge.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
        lowStockBadge.add(lowStockLabel, BorderLayout.CENTER);

        JPanel cards = new JPanel(new GridLayout(0, INVENTORY_CARD_COLUMNS, 10, 10));
        cards.setOpaque(false);
        JScrollPane cardScroll = new JScrollPane(cards);
        cardScroll.setBorder(BorderFactory.createEmptyBorder());
        cardScroll.setOpaque(false);
        
        
        cardScroll.getViewport().setOpaque(true);
        cardScroll.getViewport().setBackground(PANEL_BACKGROUND);
        cardScroll.setBackground(PANEL_BACKGROUND);
        cardScroll.getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
        cardScroll.getVerticalScrollBar().setUnitIncrement(16);
        POSInventoryDatabase.Medicine[] selectedMedicine = {null};

        JPanel toolbar = new JPanel(new BorderLayout(8, 0));
        toolbar.setOpaque(false);
        JPanel filtersPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filtersPanel.setOpaque(false);
        filtersPanel.add(searchBox);
        filtersPanel.add(createFilterLabel("Category"));
        filtersPanel.add(categoryBox);
        filtersPanel.add(createFilterLabel("Type"));
        filtersPanel.add(typeBox);
        toolbar.add(filtersPanel, BorderLayout.WEST);
        JPanel badgeHolder = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 3));
        badgeHolder.setOpaque(false);
        badgeHolder.add(lowStockBadge);
        toolbar.add(badgeHolder, BorderLayout.EAST);

        Pill inventoryPanel = new Pill(new BorderLayout(0, 10), PANEL_BACKGROUND, BORDER, 1.5f, 26);
        inventoryPanel.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        inventoryPanel.add(toolbar, BorderLayout.NORTH);
        inventoryPanel.add(cardScroll, BorderLayout.CENTER);
        content.add(inventoryPanel, BorderLayout.CENTER);

        Runnable refreshInventory = () -> refreshInventory(cards, searchField, categoryFilter,
                typeFilter, lowStockLabel, selectedMedicine);
        searchField.getDocument().addDocumentListener((SimpleDocumentListener) (DocumentEvent event) ->
                refreshInventory.run());
        categoryFilter.addActionListener(event -> refreshInventory.run());
        typeFilter.addActionListener(event -> refreshInventory.run());
        refreshInventory.run();

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton addButton = createActionButton("Add Medicine");
        String[] managerApprovalId = {null};
        addButton.addActionListener(event -> {
            if (authorizeEdit(frame, actor, managerApprovalId)) {
                showItemDialog(frame, null, actor, managerApprovalId[0], refreshInventory);
            }
        });
        JButton editButton = createActionButton("Edit Selected");
        editButton.addActionListener(event -> {
            if (authorizeEdit(frame, actor, managerApprovalId)) {
                editSelected(frame, selectedMedicine[0], actor, managerApprovalId[0], refreshInventory);
            }
        });
        JButton adjustButton = createActionButton("Adjust Stock");
        adjustButton.addActionListener(event -> {
            if (authorizeEdit(frame, actor, managerApprovalId)) {
                adjustSelectedStock(frame, selectedMedicine[0], actor, managerApprovalId[0], refreshInventory);
            }
        });
        JButton deleteButton = createActionButton("Delete Selected");
        deleteButton.addActionListener(event -> {
            if (authorizeEdit(frame, actor, managerApprovalId)) {
                deleteSelected(frame, selectedMedicine[0], actor, managerApprovalId[0], refreshInventory);
            }
        });
        JButton auditButton = createActionButton("Audit Log");
        auditButton.setVisible(manager);
        auditButton.addActionListener(event -> POSInventoryAuditLogUI.createAndShowGui(actor));
        actions.add(addButton);
        actions.add(editButton);
        actions.add(adjustButton);
        actions.add(deleteButton);
        actions.add(auditButton);
        for (JButton button : new JButton[]{addButton, editButton, adjustButton, deleteButton, auditButton}) {
            makeRoundedButton(button);
        }
        content.add(actions, BorderLayout.SOUTH);
        return content;
    }

    private static JLabel createFilterLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(font(Font.BOLD, 12));
        label.setForeground(TEXT_BLUE);
        return label;
    }

    private static JLabel createFormLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(font(Font.BOLD, 13));
        label.setForeground(TEXT_BLUE);
        return label;
    }

    private static boolean authorizeEdit(JFrame frame, String actor, String[] managerApprovalId) {
        if ("Manager".equalsIgnoreCase(LoginStaffAuthService.getRole(actor))) {
            return true;
        }
        if (managerApprovalId[0] != null) {
            return true;
        }
        String managerId = ModernDialogs.input(frame, "Manager approval",
                "Enter the manager ID to grant inventory edit access for this session:");
        if (managerId == null) {
            return false;
        }
        if (!POSInventoryDatabase.grantInventoryPermission(actor, managerId.trim())) {
            ModernDialogs.message(frame, "Manager approval failed", "A valid manager ID is required.");
            return false;
        }
        managerApprovalId[0] = managerId.trim();
        ModernDialogs.message(frame, "Manager approval", "Edit access granted for this inventory session.");
        return true;
    }

    private static void makeRoundedButton(JButton button) {
        button.setBorderPainted(false);
        button.setContentAreaFilled(true);
        button.setOpaque(true);
        button.putClientProperty("JButton.buttonType", "roundRect");
        button.putClientProperty("JButton.arc", 999);
    }

    private static JButton createActionButton(String text) {
        JButton button = new JButton(text);
        button.setFont(font(Font.BOLD, 13));
        button.setMargin(new Insets(8, 18, 8, 18));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBackground(BLUE);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent event) {
                button.setBackground(HOVER_BACKGROUND);
                button.setForeground(TEXT_BLUE);
            }

            @Override
            public void mouseExited(MouseEvent event) {
                button.setBackground(BLUE);
                button.setForeground(Color.WHITE);
            }
        });
        return button;
    }

    private static void showItemDialog(JFrame frame, POSInventoryDatabase.Medicine existing,
            String actor, String managerApprovalId, Runnable refreshInventory) {
        HintField barcode = new HintField("Scan or type barcode");
        barcode.setText(existing == null ? "" : existing.barcode());
        HintField name = new HintField("Medicine name");
        name.setText(existing == null ? "" : existing.name());
        JComboBox<String> category = new JComboBox<>(POSInventoryDatabase.CATEGORIES.toArray(String[]::new));
        JComboBox<String> productType = new JComboBox<>(PRODUCT_TYPES);
        if (existing != null) {
            category.setSelectedItem(existing.category());
            productType.setSelectedItem(existing.productType());
        }
        HintField imagePath = new HintField("No image selected");
        imagePath.setText(existing == null ? "" : existing.imagePath());
        imagePath.setEditable(false);
        JButton chooseImageButton = createActionButton("Choose Image");
        makeRoundedButton(chooseImageButton);
        chooseImageButton.addActionListener(event -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Choose product image");
            chooser.setFileFilter(new FileNameExtensionFilter("Image files", "png", "jpg", "jpeg", "gif", "bmp"));
            if (chooser.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
                imagePath.setText(chooser.getSelectedFile().getAbsolutePath());
            }
        });
        JPanel imagePicker = new JPanel(new BorderLayout(6, 0));
        imagePicker.setOpaque(false);
        imagePicker.add(fieldPill(imagePath, null, 100, FIELD_HEIGHT), BorderLayout.CENTER);
        imagePicker.add(chooseImageButton, BorderLayout.EAST);
        HintField price = new HintField("0.00");
        price.setText(existing == null ? "" : String.valueOf(existing.price()));
        HintField stock = existing == null ? new HintField("0") : null;
        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.setOpaque(false);
        form.add(createFormLabel("Barcode")); form.add(fieldPill(barcode, null, 200, FIELD_HEIGHT));
        form.add(createFormLabel("Product")); form.add(fieldPill(name, null, 200, FIELD_HEIGHT));
        form.add(createFormLabel("Category")); form.add(comboPill(category, 200, FIELD_HEIGHT));
        form.add(createFormLabel("Type")); form.add(comboPill(productType, 200, FIELD_HEIGHT));
        form.add(createFormLabel("Product image")); form.add(imagePicker);
        form.add(createFormLabel("Price")); form.add(fieldPill(price, null, 200, FIELD_HEIGHT));
        if (existing == null) {
            form.add(createFormLabel("Stock")); form.add(fieldPill(stock, null, 200, FIELD_HEIGHT));
        }
        boolean ok = ModernDialogs.form(frame,
                existing == null ? "Add Product" : "Edit Product", form,
                existing == null ? "Add" : "Save");
        if (!ok) return;
        try {
            if (barcode.getText().trim().isEmpty() || name.getText().trim().isEmpty()) {
                throw new IllegalArgumentException();
            }
            double parsedPrice = Double.parseDouble(price.getText().trim());
            int parsedStock = existing == null ? Integer.parseInt(stock.getText().trim()) : existing.stock();
            if (parsedPrice < 0 || parsedStock < 0) throw new IllegalArgumentException();
            String selectedCategory = (String) category.getSelectedItem();
            boolean saved;
            if (existing == null) {
                saved = POSInventoryDatabase.add(new POSInventoryDatabase.Medicine(barcode.getText().trim(), name.getText().trim(),
                    name.getText().trim(), selectedCategory, parsedPrice, parsedStock,
                    (String) productType.getSelectedItem(), imagePath.getText().trim()), actor, managerApprovalId);
            } else {
                saved = POSInventoryDatabase.update(existing, barcode.getText().trim(), name.getText().trim(),
                    existing.barcodeName(), selectedCategory, parsedPrice,
                    (String) productType.getSelectedItem(), imagePath.getText().trim(), actor, managerApprovalId);
            }
            if (!saved) {
                ModernDialogs.message(frame, "Permission denied", "Inventory edit was not authorized.");
                return;
            }
            refreshInventory.run();
        } catch (IllegalArgumentException exception) {
            ModernDialogs.message(frame, "Invalid medicine",
                    "Enter valid text, price, and non-negative stock.");
        }
    }

    private static void editSelected(JFrame frame, POSInventoryDatabase.Medicine item,
            String actor, String managerApprovalId, Runnable refreshInventory) {
        if (item == null) return;
        showItemDialog(frame, item, actor, managerApprovalId, refreshInventory);
    }

    private static void adjustSelectedStock(JFrame frame, POSInventoryDatabase.Medicine item,
            String actor, String managerApprovalId, Runnable refreshInventory) {
        if (item == null) return;
        HintField stockField = new HintField("0");
        stockField.setText(String.valueOf(item.stock()));
        JTextArea reasonField = new JTextArea(3, 24);
        reasonField.setLineWrap(true);
        reasonField.setWrapStyleWord(true);
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);
        addFormRow(form, createFormLabel("New stock quantity"));
        addFormRow(form, fieldPill(stockField, null, 200, FIELD_HEIGHT));
        form.add(Box.createVerticalStrut(10));
        addFormRow(form, createFormLabel("Reason for stock change"));
        addFormRow(form, areaPill(reasonField, "Why is the stock changing?", 92));
        if (!ModernDialogs.form(frame, "Adjust Stock", form, "Save")) return;
        try {
            int stock = Integer.parseInt(stockField.getText().trim());
            if (stock < 0) throw new NumberFormatException();
            String reason = reasonField.getText().trim();
            if (reason.isEmpty()) {
                ModernDialogs.message(frame, "Reason required", "Enter a reason for changing stock.");
                return;
            }
            if (!POSInventoryDatabase.adjustStock(item, stock, reason, actor, managerApprovalId)) {
                ModernDialogs.message(frame, "Permission denied", "Inventory edit was not authorized.");
                return;
            }
            refreshInventory.run();
        } catch (NumberFormatException exception) {
            ModernDialogs.message(frame, "Invalid stock", "Stock must be a non-negative whole number.");
        }
    }

    private static void addFormRow(JPanel form, JComponent row) {
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (!(row instanceof JLabel)) {
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        }
        form.add(row);
        form.add(Box.createVerticalStrut(4));
    }

    private static void deleteSelected(JFrame frame, POSInventoryDatabase.Medicine item,
            String actor, String managerApprovalId, Runnable refreshInventory) {
        if (item == null) return;
        boolean confirmed = ModernDialogs.confirm(frame, "Confirm deletion",
                "Delete " + item.name() + "?", "Yes, delete", "No");
        if (confirmed) {
            JTextArea reasonField = new JTextArea(3, 24);
            reasonField.setLineWrap(true);
            reasonField.setWrapStyleWord(true);
            JPanel reasonForm = new JPanel(new BorderLayout(0, 8));
            reasonForm.setOpaque(false);
            reasonForm.add(createFormLabel("Reason for deleting this medicine"), BorderLayout.NORTH);
            reasonForm.add(areaPill(reasonField, "Why is this medicine being removed?", 92), BorderLayout.CENTER);
            if (!ModernDialogs.form(frame, "Deletion reason", reasonForm, "Delete")) return;
            String reason = reasonField.getText().trim();
            if (reason.isEmpty()) {
                ModernDialogs.message(frame, "Reason required",
                        "Enter a reason for deleting this medicine.");
                return;
            }
            if (!POSInventoryDatabase.delete(item, reason, actor, managerApprovalId)) {
                ModernDialogs.message(frame, "Permission denied", "Inventory edit was not authorized.");
                return;
            }
            refreshInventory.run();
        }
    }

    private static void refreshInventory(JPanel cards, JTextField searchField,
            JComboBox<String> categoryFilter, JComboBox<String> typeFilter,
            JLabel lowStockLabel, POSInventoryDatabase.Medicine[] selectedMedicine) {
        refreshLowStockLabel(lowStockLabel);
        String query = searchField.getText().trim().toLowerCase(java.util.Locale.ROOT);
        String selectedCategory = (String) categoryFilter.getSelectedItem();
        String selectedType = (String) typeFilter.getSelectedItem();
        List<POSInventoryDatabase.Medicine> medicines = POSInventoryDatabase.findAll();
        if (selectedMedicine[0] != null && !medicines.contains(selectedMedicine[0])) {
            selectedMedicine[0] = null;
        }

        cards.removeAll();
        boolean selectedVisible = false;
        for (POSInventoryDatabase.Medicine medicine : medicines) {
            if (!matchesSearch(medicine, query)
                    || (!ALL_CATEGORIES.equals(selectedCategory)
                            && !medicine.category().equals(selectedCategory))
                    || (!ALL_PRODUCT_TYPES.equals(selectedType)
                            && !medicine.productType().equals(selectedType))) {
                continue;
            }
            boolean selected = medicine == selectedMedicine[0];
            selectedVisible |= selected;
            cards.add(createMedicineCard(medicine, selected, () -> {
                selectedMedicine[0] = medicine;
                refreshInventory(cards, searchField, categoryFilter, typeFilter,
                        lowStockLabel, selectedMedicine);
            }));
        }
        if (!selectedVisible) {
            selectedMedicine[0] = null;
        }
        if (cards.getComponentCount() == 0) {
            JLabel emptyState = new JLabel("No products match your search.", SwingConstants.CENTER);
            emptyState.setFont(font(Font.PLAIN, 14));
            emptyState.setForeground(TEXT_BLUE);
            cards.add(emptyState);
        }
        cards.revalidate();
        cards.repaint();
    }

    private static String[] getCategoryOptions() {
        TreeSet<String> categories = new TreeSet<>(POSInventoryDatabase.CATEGORIES);
        for (POSInventoryDatabase.Medicine medicine : POSInventoryDatabase.findAll()) {
            categories.add(medicine.category());
        }
        String[] options = new String[categories.size() + 1];
        options[0] = ALL_CATEGORIES;
        int index = 1;
        for (String category : categories) {
            options[index++] = category;
        }
        return options;
    }

    private static boolean matchesSearch(POSInventoryDatabase.Medicine medicine, String query) {
        return query.isEmpty()
                || medicine.barcode().toLowerCase(java.util.Locale.ROOT).contains(query)
                || medicine.name().toLowerCase(java.util.Locale.ROOT).contains(query)
                || medicine.barcodeName().toLowerCase(java.util.Locale.ROOT).contains(query)
                || medicine.category().toLowerCase(java.util.Locale.ROOT).contains(query)
                || medicine.productType().toLowerCase(java.util.Locale.ROOT).contains(query);
    }

    private static JPanel createMedicineCard(POSInventoryDatabase.Medicine medicine, boolean selected,
            Runnable selectMedicine) {
        Color restingLine = selected ? BLUE : BORDER;
        float restingWidth = selected ? 2.5f : 1.5f;
        Pill card = new Pill(new BorderLayout(5, 4), Color.WHITE, restingLine, restingWidth, 22);
        card.setPreferredSize(new Dimension(205, 164));
        card.setBorder(BorderFactory.createEmptyBorder(8, 9, 8, 9));
        card.setToolTipText("Select " + medicine.name() + " to edit or adjust stock");
        card.add(createProductImage(medicine), BorderLayout.NORTH);

        JPanel details = new JPanel();
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        details.setOpaque(false);
        JLabel name = new JLabel(medicine.name());
        name.setFont(font(Font.BOLD, 13));
        name.setForeground(TEXT_BLUE);
        JLabel barcode = new JLabel(medicine.barcode() + "  |  " + medicine.category());
        barcode.setFont(font(Font.PLAIN, 11));
        barcode.setForeground(MUTED);
        JLabel type = new JLabel(medicine.productType());
        type.setFont(font(Font.PLAIN, 11));
        type.setForeground(MUTED);
        details.add(name);
        details.add(Box.createVerticalStrut(2));
        details.add(barcode);
        details.add(type);
        card.add(details, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        JLabel price = new JLabel(String.format("₱%.2f", medicine.price()));
        price.setFont(font(Font.BOLD, 15));
        price.setForeground(BLUE);
        JLabel stock = new JLabel("Stock: " + medicine.stock());
        stock.setFont(font(Font.BOLD, 11));
        stock.setForeground(medicine.stock() <= LOW_STOCK_LIMIT ? LOW_STOCK : MUTED);
        bottom.add(price, BorderLayout.WEST);
        bottom.add(stock, BorderLayout.EAST);
        card.add(bottom, BorderLayout.SOUTH);

        MouseAdapter selectionListener = new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent event) {
                if (!selected) {
                    card.setLine(new Color(150, 187, 223), 2f);
                }
            }

            @Override
            public void mouseExited(MouseEvent event) {
                Point point = SwingUtilities.convertPoint(
                        (Component) event.getSource(), event.getPoint(), card);
                if (!card.contains(point)) {
                    card.setLine(restingLine, restingWidth);
                }
            }

            @Override
            public void mouseClicked(MouseEvent event) {
                selectMedicine.run();
            }
        };
        addSelectionListener(card, selectionListener);
        return card;
    }

    private static JLabel createProductImage(POSInventoryDatabase.Medicine medicine) {
        RoundedImage image = new RoundedImage("No image");
        image.setPreferredSize(new Dimension(0, 62));
        String path = medicine.imagePath();
        if (path == null || path.isBlank()) {
            return image;
        }

        URL imageUrl = path.startsWith("/")
                ? POSInventoryManagementUI.class.getResource(path)
                : null;
        ImageIcon source = imageUrl != null ? new ImageIcon(imageUrl) : new ImageIcon(path);
        if (source.getIconWidth() > 0 && source.getIconHeight() > 0) {
            Image scaled = source.getImage().getScaledInstance(150, 58, Image.SCALE_SMOOTH);
            image.setText("");
            image.setIcon(new ImageIcon(scaled));
        }
        return image;
    }

    private static void addSelectionListener(Component component, MouseAdapter listener) {
        component.addMouseListener(listener);
        if (component instanceof Container container) {
            for (Component child : container.getComponents()) {
                addSelectionListener(child, listener);
            }
        }
    }

    private static void refreshLowStockLabel(JLabel label) {
        long count = POSInventoryDatabase.findAll().stream().filter(item -> item.stock() <= LOW_STOCK_LIMIT).count();
        label.setText(count + " low-stock item" + (count == 1 ? "" : "s"));
    }

    
    
    

     
    private static Pill fieldPill(JTextComponent field, Component leading, int width, int height) {
        Pill pill = new Pill(new BorderLayout(8, 0), Color.WHITE, BORDER, 1.5f, height);
        pill.setPreferredSize(new Dimension(width, height));
        pill.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 12));
        if (leading != null) {
            pill.add(leading, BorderLayout.WEST);
        }
        pill.add(field, BorderLayout.CENTER);
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent event) {
                pill.setLine(BLUE, 2f);
            }

            @Override
            public void focusLost(FocusEvent event) {
                pill.setLine(BORDER, 1.5f);
            }
        });
        return pill;
    }

     
    private static Pill areaPill(JTextArea area, String hint, int height) {
        area.setOpaque(false);
        area.setFont(font(Font.PLAIN, 14));
        area.setForeground(TEXT_BLUE);
        area.setCaretColor(BLUE);
        area.setBorder(BorderFactory.createEmptyBorder());
        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        Pill pill = new Pill(new BorderLayout(), Color.WHITE, BORDER, 1.5f, 24);
        pill.setPreferredSize(new Dimension(200, height));
        pill.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 10));
        pill.add(scroll, BorderLayout.CENTER);
        area.setToolTipText(hint);
        area.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent event) {
                pill.setLine(BLUE, 2f);
            }

            @Override
            public void focusLost(FocusEvent event) {
                pill.setLine(BORDER, 1.5f);
            }
        });
        return pill;
    }

     
    private static Pill comboPill(JComboBox<String> combo, int width, int height) {
        combo.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton arrow = new JButton() {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(BLUE);
                        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        int cx = getWidth() / 2;
                        int cy = getHeight() / 2;
                        g2.drawLine(cx - 4, cy - 2, cx, cy + 2);
                        g2.drawLine(cx, cy + 2, cx + 4, cy - 2);
                        g2.dispose();
                    }
                };
                arrow.setBorder(BorderFactory.createEmptyBorder());
                arrow.setContentAreaFilled(false);
                arrow.setFocusPainted(false);
                arrow.setFocusable(false);
                arrow.setCursor(new Cursor(Cursor.HAND_CURSOR));
                return arrow;
            }

            @Override
            public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
                
            }

            @Override
            protected javax.swing.plaf.basic.ComboPopup createPopup() {
                BasicComboPopup popup = (BasicComboPopup) super.createPopup();
                popup.setBorder(BorderFactory.createLineBorder(BORDER));
                return popup;
            }
        });
        combo.setBorder(BorderFactory.createEmptyBorder());
        combo.setOpaque(false);
        combo.setFont(font(Font.PLAIN, 14));
        combo.setCursor(new Cursor(Cursor.HAND_CURSOR));
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setFont(font(Font.PLAIN, 14));
                setForeground(TEXT_BLUE);
                setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 12));
                if (index == -1) {
                    setOpaque(false);
                } else {
                    setOpaque(true);
                    setBackground(isSelected ? LIST_SELECTION : Color.WHITE);
                }
                return this;
            }
        });

        Pill pill = new Pill(new BorderLayout(), Color.WHITE, BORDER, 1.5f, height);
        pill.setPreferredSize(new Dimension(width, height));
        pill.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 2));
        pill.add(combo, BorderLayout.CENTER);
        combo.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent event) {
                pill.setLine(BLUE, 2f);
            }

            @Override
            public void focusLost(FocusEvent event) {
                pill.setLine(BORDER, 1.5f);
            }
        });
        return pill;
    }

     
    private static final class Pill extends JPanel {
        private final Color fill;
        private final int arc;
        private Color line;
        private float stroke;

        Pill(LayoutManager layout, Color fill, Color line, float stroke, int arc) {
            super(layout);
            this.fill = fill;
            this.line = line;
            this.stroke = stroke;
            this.arc = arc;
            setOpaque(false);
        }

        void setLine(Color color, float width) {
            this.line = color;
            this.stroke = width;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), arc, arc));
            if (line != null && stroke > 0) {
                g2.setColor(line);
                g2.setStroke(new BasicStroke(stroke));
                g2.draw(new RoundRectangle2D.Float(stroke / 2f, stroke / 2f,
                        getWidth() - stroke, getHeight() - stroke, arc, arc));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

     
    private static final class HintField extends JTextField {
        private final String hint;

        HintField(String hint) {
            this.hint = hint;
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder());
            setFont(font(Font.PLAIN, 14));
            setForeground(TEXT_BLUE);
            setCaretColor(BLUE);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty() && hint != null) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(HINT);
                g2.setFont(getFont());
                FontMetrics metrics = g2.getFontMetrics();
                int y = (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent();
                g2.drawString(hint, getInsets().left, y);
                g2.dispose();
            }
        }
    }

     
    private static final class SearchIcon extends JComponent {
        SearchIcon() {
            setPreferredSize(new Dimension(18, 18));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(BLUE);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int x = (getWidth() - 16) / 2;
            int y = (getHeight() - 16) / 2;
            g2.drawOval(x, y, 10, 10);
            g2.drawLine(x + 9, y + 9, x + 15, y + 15);
            g2.dispose();
        }
    }

     
    private static final class RoundedImage extends JLabel {
        RoundedImage(String text) {
            super(text, SwingConstants.CENTER);
            setOpaque(false);
            setFont(font(Font.PLAIN, 12));
            setForeground(MUTED);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            RoundRectangle2D.Float shape = new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 16, 16);
            g2.setColor(new Color(245, 249, 253));
            g2.fill(shape);
            g2.clip(shape); 
            super.paintComponent(g2);
            g2.dispose();
        }
    }

    @FunctionalInterface
    private interface SimpleDocumentListener extends javax.swing.event.DocumentListener {
        void update(javax.swing.event.DocumentEvent event);

        @Override default void insertUpdate(javax.swing.event.DocumentEvent event) { update(event); }
        @Override default void removeUpdate(javax.swing.event.DocumentEvent event) { update(event); }
        @Override default void changedUpdate(javax.swing.event.DocumentEvent event) { update(event); }
    }
}