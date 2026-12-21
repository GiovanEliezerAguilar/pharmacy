    package finalproject;

    import java.awt.BorderLayout;
    import java.awt.CardLayout;
    import java.awt.Color;
    import java.awt.Component;
    import java.awt.Cursor;
    import java.awt.Dialog;
    import java.awt.Font;
    import java.awt.Graphics;
    import java.awt.Graphics2D;
    import java.awt.GridLayout;
    import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URL;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.KeyStroke;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

    // Displays kiosk products, supports search and categories, and manages the cart.
    public final class KioskMenuUI {

        private static final int FRAME_W = 1100;
        private static final int FRAME_H = 800;

        private static final Color BRAND_GREEN = KioskAlphaMain.DARK_BLUE;
        private static final Color BRAND_GREEN_HOVER = KioskAlphaMain.DARK_BLUE.darker();
        private static final Color TEXT_DARK = KioskAlphaMain.TEXT_BLUE;
        private static final Color CARD_WHITE = Color.WHITE;
        private static final Color PLACEHOLDER_GRAY = new Color(232, 236, 234);
        
        private static final Color IMAGE_BLUE = new Color(64, 137, 226);

        
        private static final int HELP_X = 735, HELP_Y = 20, HELP_W = 337, HELP_H = 58;

        
        private static final int BACK_X = 57, BACK_Y = 700, BACK_W = 130, BACK_H = 40;

        private static final int CAT_X = 45, CAT_Y = 130, CAT_W = 150, CAT_H = 50, CAT_GAP = 60;

        private static final int SEARCH_X = 285, SEARCH_Y = 128, SEARCH_W = 470, SEARCH_H = 32;

        private static final int TITLE_X = 231, TITLE_Y = 180, TITLE_W = 325, TITLE_H = 38;
        private static final int SORT_X = 622, SORT_Y = 190, SORT_W = 140, SORT_H = 30;

        private static final int GRID_X = 225, GRID_Y = 228, GRID_W = 540, GRID_H = 535;

        private static final int BADGE_X = 1000, BADGE_Y = 141, BADGE_SIZE = 41;
        private static final int CART_X = 786, CART_Y = 206, CART_W = 264, CART_H = 228;
        private static final int TOTAL_X = 872, TOTAL_Y = 441, TOTAL_W = 165, TOTAL_H = 32;
        private static final int CONFIRM_X = 800, CONFIRM_Y = 498, CONFIRM_W = 236, CONFIRM_H = 55;

        private static final int QUEUE_X = 782, QUEUE_Y = 612, QUEUE_W = 271, QUEUE_H = 118;

        private static JLabel queueNumberDisplay;

                private static final String[] CATEGORIES = POSInventoryDatabase.findAll().stream()
                    .filter(medicine -> POSInventoryDatabase.NON_PRESCRIPTION.equals(medicine.productType()))
                    .map(POSInventoryDatabase.Medicine::category)
                    .distinct()
                    .toArray(String[]::new);

        private KioskMenuUI() {
        }

        

        private record Product(String barcode, String name, String category, double price, String imagePath) {
        }

        
        
        
        private static final class MenuState {
            String category = CATEGORIES[0];
            String search = "";
            String sortMode = "Featured";
            final Map<Product, Integer> cart = new LinkedHashMap<>();
        }

        

        public static JPanel createPanel() {

            MenuState state = new MenuState();

            
            
            BackgroundPanel panel = new BackgroundPanel();
            panel.setLayout(null);
            panel.setBounds(0, 0, FRAME_W, FRAME_H);

            
            JButton needHelpButton = createInvisibleZone(HELP_W, HELP_H, HELP_H);
            needHelpButton.setBounds(HELP_X, HELP_Y, HELP_W, HELP_H);
            needHelpButton.addActionListener(event -> showAssistanceRequestedDialog(panel));
            panel.add(needHelpButton);

            
            JLabel cartBadge = new JLabel("0", SwingConstants.CENTER);
            JPanel cartItemsPanel = new JPanel();
            JLabel totalLabel = new JLabel("", SwingConstants.RIGHT);

            
            
            JButton backToServicesButton = createModernBackButton();
            backToServicesButton.setBounds(BACK_X, BACK_Y, BACK_W, BACK_H);
            backToServicesButton.addActionListener(event -> {
                if (showLeaveMenuConfirmation(panel)) {
                    state.cart.clear();
                    refreshCartPanel(state, cartItemsPanel, cartBadge, totalLabel);

                    KioskAlphaMain.backend.stopQueueTimer();
                    KioskAlphaMain.backend.startChooseTimer();
                    KioskAlphaMain.cardLayout.show(KioskAlphaMain.cards, "CHOOSE");
                }
            });
            panel.add(backToServicesButton);

            
            
            SliceTitle categoryTitle = new SliceTitle(panel.getImage(), state.category);
            categoryTitle.setBounds(TITLE_X, TITLE_Y, TITLE_W, TITLE_H);
            panel.add(categoryTitle);

            
            JTextField searchField = new JTextField();
            searchField.setFont(new Font("SansSerif", Font.PLAIN, 16));
            searchField.setForeground(new Color(60, 60, 60));
            searchField.setOpaque(false);
            searchField.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));
            searchField.setBounds(SEARCH_X, SEARCH_Y, SEARCH_W, SEARCH_H);
            panel.add(searchField);

            
            JComboBox<String> sortBox = new JComboBox<>(new String[]{"Featured", "Price: Low to High"});
            sortBox.setFont(new Font("SansSerif", Font.PLAIN, 12));
            sortBox.setBounds(SORT_X, SORT_Y, SORT_W, SORT_H);
            panel.add(sortBox);

            
            CardLayout categoryLayout = new CardLayout();
            JPanel categoryHost = new JPanel(categoryLayout);
            categoryHost.setBackground(CARD_WHITE);
            categoryHost.setBounds(GRID_X, GRID_Y, GRID_W, GRID_H);
            panel.add(categoryHost);

            Map<String, JPanel> gridByCategory = new LinkedHashMap<>();
            for (String category : CATEGORIES) {
                JPanel grid = new JPanel(new GridLayout(0, 3, 12, 12));
                grid.setBackground(CARD_WHITE);

                JPanel gridWrapper = new JPanel(new BorderLayout());
                gridWrapper.setBackground(CARD_WHITE);
                gridWrapper.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
                gridWrapper.add(grid, BorderLayout.NORTH);

                JScrollPane scrollPane = new JScrollPane(gridWrapper);
                scrollPane.setBorder(null);
                scrollPane.getViewport().setBackground(CARD_WHITE);
                scrollPane.getVerticalScrollBar().setUnitIncrement(16);
                categoryHost.add(scrollPane, category);

                gridByCategory.put(category, grid);
            }

            
            Map<String, JButton> categoryButtons = new LinkedHashMap<>();
            int buttonY = CAT_Y;
            for (String category : CATEGORIES) {
                JButton categoryButton = new JButton("<html><div style='width:115px'>" + category + "</div></html>");
                categoryButton.setFont(new Font("SansSerif", Font.BOLD, 13));
                categoryButton.setBounds(CAT_X, buttonY, CAT_W, CAT_H);
                categoryButton.setHorizontalAlignment(SwingConstants.LEFT);
                categoryButton.setMargin(new java.awt.Insets(0, 12, 0, 0));
                categoryButton.setFocusPainted(false);
                categoryButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
                categoryButton.addActionListener(event -> {
                    state.category = category;
                    categoryTitle.setText(category);
                    categoryLayout.show(categoryHost, category);
                    restyleCategoryButtons(categoryButtons, state.category);
                    refreshProductGrid(state, gridByCategory.get(state.category), cartItemsPanel, cartBadge, totalLabel);
                });
                panel.add(categoryButton);
                categoryButtons.put(category, categoryButton);
                buttonY += CAT_GAP;
            }
            restyleCategoryButtons(categoryButtons, state.category);
            categoryLayout.show(categoryHost, state.category);

            
            searchField.getDocument().addDocumentListener(new DocumentListener() {
                private void onChange() {
                    state.search = searchField.getText();
                    refreshProductGrid(state, gridByCategory.get(state.category), cartItemsPanel, cartBadge, totalLabel);
                }

                @Override
                public void insertUpdate(DocumentEvent e) {
                    onChange();
                }

                @Override
                public void removeUpdate(DocumentEvent e) {
                    onChange();
                }

                @Override
                public void changedUpdate(DocumentEvent e) {
                    onChange();
                }
            });

            sortBox.addActionListener(event -> {
                state.sortMode = (String) sortBox.getSelectedItem();
                refreshProductGrid(state, gridByCategory.get(state.category), cartItemsPanel, cartBadge, totalLabel);
            });

            
            
            for (String category : CATEGORIES) {
                refreshProductGrid(state, gridByCategory.get(category), cartItemsPanel, cartBadge, totalLabel, category);
            }

            
            cartBadge.setFont(new Font("SansSerif", Font.BOLD, 17));
            cartBadge.setForeground(BRAND_GREEN);
            cartBadge.setBounds(BADGE_X, BADGE_Y, BADGE_SIZE, BADGE_SIZE);
            panel.add(cartBadge);

            cartItemsPanel.setLayout(new BoxLayout(cartItemsPanel, BoxLayout.Y_AXIS));
            cartItemsPanel.setBackground(CARD_WHITE);

            JScrollPane cartScroll = new JScrollPane(cartItemsPanel);
            cartScroll.setBorder(null);
            cartScroll.getViewport().setBackground(CARD_WHITE);
            cartScroll.getVerticalScrollBar().setUnitIncrement(16);
            cartScroll.setBounds(CART_X, CART_Y, CART_W, CART_H);
            panel.add(cartScroll);

            
            totalLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
            totalLabel.setForeground(IMAGE_BLUE);
            totalLabel.setBounds(TOTAL_X, TOTAL_Y, TOTAL_W, TOTAL_H);
            panel.add(totalLabel);

            JLabel queueNumberDisplay = new JLabel("", SwingConstants.CENTER);
            queueNumberDisplay.setFont(new Font("SansSerif", Font.BOLD, 16));
            queueNumberDisplay.setForeground(TEXT_DARK);
            queueNumberDisplay.setBounds(QUEUE_X, QUEUE_Y, QUEUE_W, QUEUE_H);
            KioskMenuUI.queueNumberDisplay = queueNumberDisplay;
            panel.add(queueNumberDisplay);

            
            JButton confirmButton = createInvisibleZone(CONFIRM_W, CONFIRM_H, CONFIRM_H);
            confirmButton.setBounds(CONFIRM_X, CONFIRM_Y, CONFIRM_W, CONFIRM_H);
            confirmButton.addActionListener(event -> {
                if (state.cart.isEmpty()) {
                    JOptionPane.showMessageDialog(
                            panel,
                            "Your cart is empty. Please add at least one item before confirming.",
                            "Cart Empty",
                            JOptionPane.WARNING_MESSAGE
                    );
                    return;
                }

                boolean finalized = showOrderSummaryDialog(panel, state);
                if (finalized) {
                    List<KioskQueueTicket.CartItem> ticketCart = state.cart.entrySet().stream()
                        .map(entry -> new KioskQueueTicket.CartItem(
                            entry.getKey().barcode(), entry.getValue()))
                        .toList();
                    String ticketNumber = KioskAlphaMain.backend.createNextTicketNumber(ticketCart);
                    showQueueNumber(ticketNumber);
                    state.cart.clear();
                    refreshCartPanel(state, cartItemsPanel, cartBadge, totalLabel);
                    KioskAlphaMain.cardLayout.show(KioskAlphaMain.cards, "QUEUE");
                    KioskAlphaMain.queueNumberLabel.setText(ticketNumber);
                    KioskAlphaMain.queueNumberLabel.revalidate();
                    KioskAlphaMain.queueNumberLabel.repaint();
                    KioskAlphaMain.backend.startQueueTimer();
                }
                
            });
            panel.add(confirmButton);

            refreshCartPanel(state, cartItemsPanel, cartBadge, totalLabel);

            return panel;
        }

        static void showQueueNumber(String ticketNumber) {
            queueNumberDisplay.setText(
                "<html><div style='text-align:center'>Your Queue No<br>"
                    + "<span style='font-size:30px'>"
                    + ticketNumber
                    + "</span></div></html>");
        }

        static void showNextQueueNumber() {
            showQueueNumber(KioskAlphaMain.backend.getNextTicketNumber());
        }

    
        private static JButton createModernBackButton() {
            JButton button = new JButton("‹  BACK");
            button.setFont(new Font("SansSerif", Font.BOLD, 14));
            button.setForeground(Color.WHITE);
            button.setBackground(BRAND_GREEN);
            button.setFocusPainted(false);
            button.setBorderPainted(false);
            button.setOpaque(true);
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));

            button.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    button.setBackground(BRAND_GREEN_HOVER);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    button.setBackground(BRAND_GREEN);
                }
            });

            return button;
        }

    private static boolean showLeaveMenuConfirmation(Component parent) {
        Window owner = SwingUtilities.getWindowAncestor(parent);

        JDialog dialog = new JDialog(owner, "", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        dialog.setResizable(false);
        dialog.setSize(500, 285);
        dialog.setLocationRelativeTo(owner);

        final boolean[] confirmed = { false };   

        JPanel card = new JPanel(null);
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(new Color(220, 230, 225), 1));

        JLabel icon = new JLabel("←", SwingConstants.CENTER);
        icon.setFont(new Font("SansSerif", Font.BOLD, 30));
        icon.setForeground(BRAND_GREEN);
        icon.setBounds(205, 22, 90, 50);
        card.add(icon);

        JLabel title = new JLabel("ARE YOU SURE?", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 26));
        title.setForeground(TEXT_DARK);
        title.setBounds(40, 75, 420, 40);
        card.add(title);

        JLabel message = new JLabel(
                "Going back will cancel your current shopping selection.",
                SwingConstants.CENTER
        );
        message.setFont(new Font("SansSerif", Font.PLAIN, 14));
        message.setForeground(new Color(90, 105, 100));
        message.setBounds(35, 118, 430, 30);
        card.add(message);

        JButton stayButton = new JButton("NO, STAY");
        styleConfirmationButton(stayButton, Color.WHITE, BRAND_GREEN, true);
        stayButton.setBounds(70, 185, 165, 52);
        stayButton.addActionListener(e -> dialog.dispose());
        card.add(stayButton);

        JButton leaveButton = new JButton("YES, GO BACK");
        styleConfirmationButton(leaveButton, BRAND_GREEN, Color.WHITE, false);
        leaveButton.setBounds(265, 185, 165, 52);
        leaveButton.addActionListener(e -> {
            confirmed[0] = true;      
            dialog.dispose();
        });
        card.add(leaveButton);

        dialog.setContentPane(card);
        dialog.setVisible(true);

        return confirmed[0];          
    }

    private static void showAssistanceRequestedDialog(Component parent) {
        Window owner = SwingUtilities.getWindowAncestor(parent);

        JDialog dialog = new JDialog(owner, "", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        dialog.setResizable(false);
        dialog.setSize(500, 285);
        dialog.setLocationRelativeTo(owner);

        JPanel card = new JPanel(null);
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(new Color(220, 230, 225), 1));

        JLabel icon = new JLabel("?", SwingConstants.CENTER);
        icon.setFont(new Font("SansSerif", Font.BOLD, 30));
        icon.setForeground(BRAND_GREEN);
        icon.setBounds(205, 22, 90, 50);
        card.add(icon);

        JLabel title = new JLabel("ASSISTANCE REQUESTED", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 23));
        title.setForeground(TEXT_DARK);
        title.setBounds(30, 75, 440, 40);
        card.add(title);

        JLabel message = new JLabel(
                "<html><div style='text-align:center'>Please wait for a staff member<br>to assist you.</div></html>",
                SwingConstants.CENTER
        );
        message.setFont(new Font("SansSerif", Font.PLAIN, 14));
        message.setForeground(new Color(90, 105, 100));
        message.setBounds(35, 118, 430, 42);
        card.add(message);

        JButton okButton = new JButton("OK, GOT IT");
        styleConfirmationButton(okButton, BRAND_GREEN, Color.WHITE, false);
        okButton.setBounds(167, 185, 165, 52);
        okButton.addActionListener(event -> dialog.dispose());
        card.add(okButton);

        dialog.setContentPane(card);
        dialog.getRootPane().setDefaultButton(okButton);
        dialog.getRootPane().registerKeyboardAction(
                event -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );
        dialog.setVisible(true);
    }

        private static void styleConfirmationButton(
                JButton button, Color background, Color foreground, boolean outlined) {

            button.setFont(new Font("SansSerif", Font.BOLD, 13));
            button.setBackground(background);
            button.setForeground(foreground);
            button.setFocusPainted(false);
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));
            button.setBorder(outlined
                    ? BorderFactory.createLineBorder(BRAND_GREEN, 2)
                    : BorderFactory.createEmptyBorder());

            button.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    button.setBackground(outlined
                            ? new Color(242, 248, 245)
                            : BRAND_GREEN_HOVER);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    button.setBackground(background);
                }
            });
        }
        private static void refreshProductGrid(MenuState state, JPanel grid, JPanel cartItemsPanel,
                                                JLabel cartBadge, JLabel totalLabel) {
            refreshProductGrid(state, grid, cartItemsPanel, cartBadge, totalLabel, state.category);
        }

        private static void refreshProductGrid(MenuState state, JPanel grid, JPanel cartItemsPanel,
                                                JLabel cartBadge, JLabel totalLabel, String category) {

            List<Product> visible = POSInventoryDatabase.findAll().stream()
                .filter(medicine -> POSInventoryDatabase.NON_PRESCRIPTION.equals(medicine.productType()))
                .filter(medicine -> medicine.category().equals(category))
                .filter(medicine -> state.search.isBlank()
                    || medicine.name().toLowerCase().contains(state.search.toLowerCase()))
                    .map(medicine -> new Product(medicine.barcode(), medicine.name(), medicine.category(),
                        medicine.price(), medicine.imagePath()))
                    .collect(Collectors.toCollection(ArrayList::new));

            if ("Price: Low to High".equals(state.sortMode)) {
                visible.sort(Comparator.comparingDouble(Product::price));
            }
            

            grid.removeAll();
            for (Product product : visible) {
                grid.add(buildProductCard(product, state, cartItemsPanel, cartBadge, totalLabel));
            }
            grid.revalidate();
            grid.repaint();
        }

        private static JPanel buildProductCard(Product product, MenuState state, JPanel cartItemsPanel,
                                                JLabel cartBadge, JLabel totalLabel) {

            JPanel card = new JPanel(null);
            card.setBackground(CARD_WHITE);
            card.setBorder(BorderFactory.createLineBorder(new Color(225, 228, 226)));
            card.setPreferredSize(new java.awt.Dimension(160, 210));

            JLabel productImage = new JLabel();
            productImage.setOpaque(true);
            productImage.setBackground(PLACEHOLDER_GRAY);
            productImage.setHorizontalAlignment(SwingConstants.CENTER);
            productImage.setBounds(10, 10, 140, 90);
            if (!product.imagePath().isBlank()) {
                URL resourceUrl = KioskMenuUI.class.getResource(product.imagePath());
                ImageIcon source = resourceUrl == null
                        ? new ImageIcon(product.imagePath())
                        : new ImageIcon(resourceUrl);
                if (source.getIconWidth() > 0 && source.getIconHeight() > 0) {
                    Image scaledImage = source.getImage().getScaledInstance(140, 90, Image.SCALE_SMOOTH);
                    productImage.setIcon(new ImageIcon(scaledImage));
                }
            }
            card.add(productImage);

            JLabel nameLabel = new JLabel("<html><div style='width:140px'>" + product.name() + "</div></html>");
            nameLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
            nameLabel.setBounds(10, 105, 140, 45);
            card.add(nameLabel);

            JLabel priceLabel = new JLabel(formatPrice(product.price()));
            priceLabel.setFont(new Font("Serif", Font.BOLD, 15));
            priceLabel.setForeground(BRAND_GREEN);
            priceLabel.setBounds(10, 150, 140, 22);
            card.add(priceLabel);

            JButton addButton = new JButton("ADD TO CART");
            addButton.setFont(new Font("Serif", Font.BOLD, 11));
            stylePillButton(addButton);
            addButton.setBounds(10, 175, 140, 26);
            addButton.addActionListener(event -> {
                state.cart.merge(product, 1, Integer::sum);
                refreshCartPanel(state, cartItemsPanel, cartBadge, totalLabel);
            });
            card.add(addButton);

            return card;
        }

        

        private static void refreshCartPanel(MenuState state, JPanel cartItemsPanel, JLabel cartBadge, JLabel totalLabel) {

            cartItemsPanel.removeAll();

            double total = 0;
            int itemCount = 0;
            for (Map.Entry<Product, Integer> entry : state.cart.entrySet()) {
                Product product = entry.getKey();
                int quantity = entry.getValue();
                total += product.price() * quantity;
                itemCount += quantity;
                cartItemsPanel.add(buildCartRow(product, quantity, state, cartItemsPanel, cartBadge, totalLabel));
            }

            cartBadge.setText(String.valueOf(itemCount));
            totalLabel.setText(formatPrice(total));

            cartItemsPanel.revalidate();
            cartItemsPanel.repaint();
        }

        private static JPanel buildCartRow(Product product, int quantity, MenuState state, JPanel cartItemsPanel,
                                            JLabel cartBadge, JLabel totalLabel) {

            JPanel row = new JPanel(null);
            row.setBackground(CARD_WHITE);
            row.setPreferredSize(new java.awt.Dimension(240, 70));
            row.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 70));
            row.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(235, 235, 235)));

            JLabel nameLabel = new JLabel("<html><div style='width:225px'>" + product.name() + "</div></html>");
            nameLabel.setFont(new Font("Serif", Font.PLAIN, 12));
            nameLabel.setBounds(8, 5, 230, 30);
            row.add(nameLabel);

            JButton minusButton = new JButton("-");
            minusButton.setFont(new Font("Serif", Font.BOLD, 13));
            minusButton.setMargin(new java.awt.Insets(0, 0, 0, 0));
            minusButton.setBounds(8, 38, 26, 26);
            minusButton.addActionListener(event -> {
                int updated = state.cart.getOrDefault(product, 0) - 1;
                if (updated <= 0) {
                    state.cart.remove(product);
                } else {
                    state.cart.put(product, updated);
                }
                refreshCartPanel(state, cartItemsPanel, cartBadge, totalLabel);
            });
            row.add(minusButton);

            JLabel qtyLabel = new JLabel(String.valueOf(quantity), SwingConstants.CENTER);
            qtyLabel.setFont(new Font("Serif", Font.BOLD, 13));
            qtyLabel.setBounds(38, 38, 26, 26);
            row.add(qtyLabel);

            JButton plusButton = new JButton("+");
            plusButton.setFont(new Font("Serif", Font.BOLD, 13));
            plusButton.setMargin(new java.awt.Insets(0, 0, 0, 0));
            plusButton.setBounds(68, 38, 26, 26);
            plusButton.addActionListener(event -> {
                state.cart.merge(product, 1, Integer::sum);
                refreshCartPanel(state, cartItemsPanel, cartBadge, totalLabel);
            });
            row.add(plusButton);

            JLabel lineTotal = new JLabel(formatPrice(product.price() * quantity), SwingConstants.RIGHT);
            lineTotal.setFont(new Font("Serif", Font.BOLD, 13));
            lineTotal.setForeground(BRAND_GREEN);
            lineTotal.setBounds(105, 40, 125, 22);
            row.add(lineTotal);

            return row;
        }

        

        
        
        
        private static boolean showOrderSummaryDialog(Component parent, MenuState state) {

            Window owner = SwingUtilities.getWindowAncestor(parent);

            JDialog dialog = new JDialog(owner, "", Dialog.ModalityType.APPLICATION_MODAL);
            dialog.setUndecorated(true);
            dialog.setResizable(false);
            dialog.setSize(540, 570);
            dialog.setLocationRelativeTo(owner);
            dialog.setBackground(new Color(0, 0, 0, 0));

            JPanel background = new JPanel(new BorderLayout()) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(Color.WHITE);
                    g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 24, 24);

                    g2.setColor(new Color(225, 230, 236));
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 24, 24);
                    g2.dispose();

                    super.paintComponent(g);
                }
            };

            background.setOpaque(false);
            background.setBorder(BorderFactory.createEmptyBorder(22, 26, 24, 26));

            
            JPanel header = new JPanel(new BorderLayout());
            header.setOpaque(false);

            JPanel titleBlock = new JPanel();
            titleBlock.setOpaque(false);
            titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));

            JLabel title = new JLabel("Order Summary");
            title.setFont(new Font("SansSerif", Font.BOLD, 25));
            title.setForeground(TEXT_DARK);

            JLabel subtitle = new JLabel("Review your items before placing your order.");
            subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
            subtitle.setForeground(new Color(115, 125, 135));
            subtitle.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));

            titleBlock.add(title);
            titleBlock.add(subtitle);

            JButton closeButton = new JButton("×");
            closeButton.setFont(new Font("SansSerif", Font.PLAIN, 25));
            closeButton.setForeground(new Color(120, 130, 140));
            closeButton.setFocusPainted(false);
            closeButton.setBorderPainted(false);
            closeButton.setContentAreaFilled(false);
            closeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
            closeButton.setPreferredSize(new java.awt.Dimension(38, 38));
            closeButton.addActionListener(e -> dialog.dispose());

            header.add(titleBlock, BorderLayout.WEST);
            header.add(closeButton, BorderLayout.EAST);

            background.add(header, BorderLayout.NORTH);

            
            JPanel itemsPanel = new JPanel();
            itemsPanel.setOpaque(false);
            itemsPanel.setLayout(new BoxLayout(itemsPanel, BoxLayout.Y_AXIS));
            itemsPanel.setBorder(BorderFactory.createEmptyBorder(18, 0, 10, 0));

            double total = 0;

            for (Map.Entry<Product, Integer> entry : state.cart.entrySet()) {
                Product product = entry.getKey();
                int quantity = entry.getValue();
                double lineTotal = product.price() * quantity;
                total += lineTotal;

                JPanel row = new JPanel(new BorderLayout(12, 0));
                row.setOpaque(true);
                row.setBackground(new Color(247, 249, 251));
                row.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(232, 235, 239)),
                        BorderFactory.createEmptyBorder(12, 14, 12, 14)));
                row.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 72));

                JPanel info = new JPanel();
                info.setOpaque(false);
                info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

                JLabel nameLabel = new JLabel(product.name());
                nameLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
                nameLabel.setForeground(new Color(45, 55, 65));

                JLabel unitLabel = new JLabel(
                        formatPrice(product.price()) + " each  •  Qty " + quantity);
                unitLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
                unitLabel.setForeground(new Color(120, 130, 140));
                unitLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));

                info.add(nameLabel);
                info.add(unitLabel);

                JLabel lineTotalLabel = new JLabel(formatPrice(lineTotal));
                lineTotalLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
                lineTotalLabel.setForeground(IMAGE_BLUE);
                lineTotalLabel.setHorizontalAlignment(SwingConstants.RIGHT);

                row.add(info, BorderLayout.CENTER);
                row.add(lineTotalLabel, BorderLayout.EAST);

                itemsPanel.add(row);
                itemsPanel.add(Box.createVerticalStrut(8));
            }

            JScrollPane scrollPane = new JScrollPane(itemsPanel);
            scrollPane.setBorder(null);
            scrollPane.setOpaque(false);
            scrollPane.getViewport().setOpaque(false);
            scrollPane.getVerticalScrollBar().setUnitIncrement(12);

            background.add(scrollPane, BorderLayout.CENTER);

            
            JPanel bottom = new JPanel();
            bottom.setOpaque(false);
            bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));

            JSeparator separator = new JSeparator();
            separator.setForeground(new Color(225, 230, 235));
            separator.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 1));
            bottom.add(separator);
            bottom.add(Box.createVerticalStrut(14));

            JPanel totalRow = new JPanel(new BorderLayout());
            totalRow.setOpaque(false);

            JLabel totalText = new JLabel("Total");
            totalText.setFont(new Font("SansSerif", Font.BOLD, 16));
            totalText.setForeground(new Color(70, 80, 90));

            JLabel totalAmount = new JLabel(formatPrice(total));
            totalAmount.setFont(new Font("SansSerif", Font.BOLD, 24));
            totalAmount.setForeground(TEXT_DARK);

            totalRow.add(totalText, BorderLayout.WEST);
            totalRow.add(totalAmount, BorderLayout.EAST);

            bottom.add(totalRow);
            bottom.add(Box.createVerticalStrut(18));

            boolean[] confirmed = {false};

            JPanel buttonRow = new JPanel(new GridLayout(1, 2, 12, 0));
            buttonRow.setOpaque(false);
            buttonRow.setPreferredSize(new java.awt.Dimension(0, 48));
            buttonRow.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 48));

            JButton cancelButton = new JButton("CANCEL");
            styleModernDialogButton(
                    cancelButton,
                    Color.WHITE,
                    new Color(110, 120, 130),
                    new Color(220, 225, 230));

            cancelButton.addActionListener(event -> {
                confirmed[0] = false;
                dialog.dispose();
            });

            JButton finalizeButton = new JButton("FINALIZE ORDER");
            styleModernDialogButton(
                    finalizeButton,
                    BRAND_GREEN,
                    Color.WHITE,
                    BRAND_GREEN);

            finalizeButton.addActionListener(event -> {
                confirmed[0] = true;
                dialog.dispose();
            });

            buttonRow.add(cancelButton);
            buttonRow.add(finalizeButton);

            bottom.add(buttonRow);
            background.add(bottom, BorderLayout.SOUTH);

            dialog.setContentPane(background);
            dialog.setVisible(true);

            return confirmed[0];
        }

        private static void styleModernDialogButton(
                JButton button,
                Color background,
                Color foreground,
                Color borderColor) {

            button.setFont(new Font("SansSerif", Font.BOLD, 13));
            button.setBackground(background);
            button.setForeground(foreground);
            button.setFocusPainted(false);
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));
            button.setBorder(BorderFactory.createLineBorder(borderColor, 1));
            button.setOpaque(true);

            button.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    button.setBackground(
                            background == Color.WHITE
                                    ? new Color(245, 247, 249)
                                    : BRAND_GREEN_HOVER);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    button.setBackground(background);
                }
            });
        }

        

        private static void restyleCategoryButtons(Map<String, JButton> buttons, String selectedCategory) {
            for (Map.Entry<String, JButton> entry : buttons.entrySet()) {
                JButton button = entry.getValue();
                boolean selected = entry.getKey().equals(selectedCategory);

                button.setBackground(selected
                        ? BRAND_GREEN
                        : new Color(248, 252, 250));
                button.setForeground(selected
                        ? Color.WHITE
                        : TEXT_DARK);

                
                button.setBorderPainted(false);
                button.setContentAreaFilled(false);
                button.setOpaque(false);

                button.putClientProperty("categorySelected", selected);

                button.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
                    @Override
                    public void paint(Graphics g, javax.swing.JComponent c) {
                        JButton b = (JButton) c;
                        Graphics2D g2 = (Graphics2D) g.create();

                        g2.setRenderingHint(
                                RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON
                        );

                        boolean active = Boolean.TRUE.equals(
                                b.getClientProperty("categorySelected")
                        );

                        Color bg = active
                                ? BRAND_GREEN
                                : new Color(248, 252, 250);

                        Color border = active
                                ? BRAND_GREEN
                                : new Color(205, 224, 216);

                        int arc = 18;

                        g2.setColor(bg);
                        g2.fillRoundRect(
                                0, 0,
                                b.getWidth() - 1,
                                b.getHeight() - 1,
                                arc, arc
                        );

                        g2.setColor(border);
                        g2.drawRoundRect(
                                0, 0,
                                b.getWidth() - 1,
                                b.getHeight() - 1,
                                arc, arc
                        );

                        g2.dispose();

                        
                        super.paint(g, c);
                    }
                });

                button.repaint();
            }
        }

        private static void stylePillButton(JButton button) {
            button.setFocusPainted(false);
            button.setBorderPainted(false);
            button.setBackground(BRAND_GREEN);
            button.setForeground(Color.WHITE);
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));

            button.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    button.setBackground(BRAND_GREEN_HOVER);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    button.setBackground(BRAND_GREEN);
                }
            });
        }

        private static String formatPrice(double amount) {
            return String.format("\u20b1%.2f", amount);
        }

        

        
        
        private static JButton createInvisibleZone(int width, int height, int arc) {

            JButton button = new JButton() {
                private boolean hovering = false;

                {
                    addMouseListener(new MouseAdapter() {
                        @Override
                        public void mouseEntered(MouseEvent e) {
                            hovering = true;
                            repaint();
                        }

                        @Override
                        public void mouseExited(MouseEvent e) {
                            hovering = false;
                            repaint();
                        }
                    });
                }

                @Override
                protected void paintComponent(Graphics g) {
                    if (hovering) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(new Color(255, 255, 255, 60));
                        g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
                        g2.dispose();
                    }
                }
            };

            button.setBounds(0, 0, width, height);
            button.setContentAreaFilled(false);
            button.setBorderPainted(false);
            button.setFocusPainted(false);
            button.setOpaque(false);
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));

            return button;
        }

        
        
        private static class BackgroundPanel extends JPanel {

            private final Image image;

            BackgroundPanel() {
                setOpaque(true);
                setBackground(Color.WHITE);
                java.net.URL url = KioskMenuUI.class.getResource("/kioskM.png");
                if (url == null) {
                    throw new IllegalStateException(
                            "kiosk_menu.png not found on the classpath. Put it in the same "
                                    + "source folder as kiosk1.png and erm4.png, then refresh/clean the project.");
                }
                image = new ImageIcon(url).getImage();
            }

            Image getImage() {
                return image;
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                int panelW = getWidth();
                int panelH = getHeight();
                int imgW = image.getWidth(this);
                int imgH = image.getHeight(this);

                if (imgW <= 0 || imgH <= 0) {
                    return;
                }

                double scale = Math.min(
                        (double) panelW / imgW,
                        (double) panelH / imgH
                );

                int drawW = (int) Math.ceil(imgW * scale);
                int drawH = (int) Math.ceil(imgH * scale);
                int drawX = (panelW - drawW) / 2;
                int drawY = (panelH - drawH) / 2;

                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(
                        RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_BILINEAR
                );
                g2.drawImage(image, drawX, drawY, drawW, drawH, this);
                g2.dispose();
            }
        }

        
        
        
        private static class SliceTitle extends JComponent {

            private final Image image;
            private String text;

            SliceTitle(Image image, String text) {
                this.image = image;
                this.text = text;
                setOpaque(true);
            }

            void setText(String text) {
                this.text = text;
                repaint();
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                int x = getX();
                int y = getY();
                g2.drawImage(image, 0, 0, getWidth(), getHeight(),
                        x, y, x + getWidth(), y + getHeight(), null);

                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setFont(new Font("SansSerif", Font.BOLD, 27));
                g2.setColor(IMAGE_BLUE);
                int baseline = (getHeight() + g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent()) / 2;
                g2.drawString(text, 2, baseline);
                g2.dispose();
            }
        }
    }