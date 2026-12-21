package finalproject;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.print.PrinterException;
import java.net.URL;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.ButtonModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.ImageIcon;
import javax.swing.JEditorPane;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.ComboPopup;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

// Main point-of-sale screen for product selection, checkout, and customer sales.
public class POSpharmacy extends JFrame {

	
	private static final String FONT_FAMILY = "Segoe UI";
	private static final Color BACKGROUND = new Color(236, 243, 250);
	private static final Color PANEL_BACKGROUND = Color.WHITE;
	private static final Color CARD_BACKGROUND = new Color(247, 250, 254);
	private static final Color BLUE = new Color(37, 110, 190);
	private static final Color BLUE_HOVER = new Color(52, 129, 210);
	private static final Color BLUE_PRESSED = new Color(26, 84, 148);
	private static final Color HOVER_BACKGROUND = new Color(228, 240, 252);
	private static final Color PRESSED_BACKGROUND = new Color(204, 225, 247);
	private static final Color SOFT_BLUE = new Color(232, 242, 252);
	private static final Color TEXT_BLUE = new Color(28, 58, 92);
	private static final Color MUTED_TEXT = new Color(100, 116, 139);
	private static final Color BORDER = new Color(217, 227, 238);
	private static final Color ACCENT_BORDER = new Color(140, 184, 230);
	private static final Color MEDICINE_HOVER = new Color(234, 244, 255);
	private static final Color MEDICINE_PRESSED = new Color(212, 230, 250);
	private static final Color READONLY_FIELD = new Color(240, 244, 248);
	private static final int CARD_WIDTH = 240;
	private static final int CARD_HEIGHT = 214;

	private static final int INVENTORY_REFRESH_SECONDS = 10;
	private static final int CHECKOUT_DISCOUNT_ROW = 0;
	private static final int CHECKOUT_ELIGIBILITY_ROW = 1;
	private static final int CHECKOUT_TOTALS_ROW = 2;
	private static final int CHECKOUT_PAYMENT_ROW = 3;
	private static final int CHECKOUT_ROW_GAP = 4;
	private static final int CHECKOUT_PADDING = 10;
	private static final List<String> PRESCRIPTION_CATEGORIES = List.of(
			"Pain Relief", "Antibiotics", "Digestive", "Heart", "Allergy");
	private static final List<String> NON_PRESCRIPTION_CATEGORIES = List.of(
			"Pain Relief", "Digestive", "Allergy", "Vitamins", "First Aid", "Personal Care",
			"Baby Care", "Hygiene", "Medical Devices");
	private final JPanel productGrid = new JPanel(new GridBagLayout());
	private final JPanel productCategoryNavigation = new JPanel();
	private final String staffUsername;
	private final JLabel itemCountLabel = new JLabel("0 items");
	private final JLabel cartCountLabel = new JLabel("0 items");
	private final JLabel subtotalLabel = new JLabel("₱0.00");
	private final JLabel discountLabel = new JLabel("₱0.00");
	private final JLabel totalLabel = new JLabel("₱0.00");
	private final JTextField discountField = new RoundedTextField("0", 5);
	private final DefaultListModel<String> cartListModel = new DefaultListModel<>();
	private final List<POSInventoryDatabase.Medicine> cart = new ArrayList<>();
	private final List<POSInventoryDatabase.Medicine> cartDisplayItems = new ArrayList<>();
	private JFrame currentFrame;
	private String currentSearchText = "";
	private String currentProductType = "All Products";
	private String currentProductCategory = "All";
	private String loadedQueueTicketNumber;
	private String lastPaymentMethod = "Cash";
	private double lastPaymentReceived;
	private double lastChange;
	private int secondsUntilInventoryRefresh = INVENTORY_REFRESH_SECONDS;
	private double discountAmount;
	private boolean discountEditAuthorized;

	public static void main(String[] args) {
		ApplicationLauncher.launchAll();
	}

	public static void createAndShowGui() {
		createAndShowGui("admin");
	}

	public static void createAndShowGui(String username) {
		POSpharmacy pos = new POSpharmacy(username);
		pos.showWindow();
	}

	private POSpharmacy(String username) {
		staffUsername = username;
	}

	private void showWindow() {
		currentFrame = new JFrame("ApotheCare Point of Sale - Staff: " + staffUsername);
		currentFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		currentFrame.setUndecorated(true);
		currentFrame.setSize(1400, 900);
		currentFrame.setLocationRelativeTo(null);
		currentFrame.setResizable(false);
		currentFrame.setContentPane(buildContent());
		currentFrame.setVisible(true);
	}

	private JPanel buildContent() {
		JPanel content = new JPanel(new BorderLayout(0, 10));
		content.setBackground(BACKGROUND);
		content.setBorder(new EmptyBorder(12, 14, 12, 14));

		JPanel mainArea = new JPanel(new BorderLayout(12, 0));
		mainArea.setOpaque(false);
		mainArea.add(createSidebar(), BorderLayout.WEST);

		JPanel workspace = new JPanel(new BorderLayout(0, 10));
		workspace.setOpaque(false);
		workspace.add(createSearchAndCategories(), BorderLayout.NORTH);
		workspace.add(createProductsSection(), BorderLayout.CENTER);
		mainArea.add(workspace, BorderLayout.CENTER);
		mainArea.add(createCartSection(), BorderLayout.EAST);
		content.add(mainArea, BorderLayout.CENTER);
		return content;
	}

	private JPanel createSidebar() {
		JPanel sidebar = new RoundedPanel(new BorderLayout(0, 16), 24, PANEL_BACKGROUND, BORDER);
		sidebar.setPreferredSize(new Dimension(172, 0));
		sidebar.setBorder(new EmptyBorder(18, 12, 14, 12));

		JPanel brand = new JPanel(new BorderLayout(0, 8));
		brand.setOpaque(false);
		brand.setBorder(new EmptyBorder(0, 0, 6, 0));
		URL logoUrl = POSpharmacy.class.getResource("/cashierlog.png");
		if (logoUrl != null) {
			ImageIcon logoIcon = new ImageIcon(logoUrl);
			Image scaledLogo = logoIcon.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
			brand.add(new JLabel(new ImageIcon(scaledLogo), SwingConstants.CENTER), BorderLayout.NORTH);
		}
		
		JPanel navigation = new JPanel();
		navigation.setLayout(new BoxLayout(navigation, BoxLayout.Y_AXIS));
		navigation.setOpaque(false);
		navigation.add(createSidebarButton("POS", true, event -> {
			currentProductType = "All Products";
			currentProductCategory = "All";
			refreshProductCategoryNavigation();
			filterProducts(currentSearchText, currentProductType, currentProductCategory);
		}));
		navigation.add(Box.createVerticalStrut(8));
		productCategoryNavigation.setLayout(new BoxLayout(productCategoryNavigation, BoxLayout.Y_AXIS));
		productCategoryNavigation.setOpaque(false);
		navigation.add(productCategoryNavigation);
		refreshProductCategoryNavigation();
		navigation.add(Box.createVerticalStrut(12));
		navigation.add(createSidebarButton("Inventory", false,
				event -> POSInventoryManagementUI.createAndShowGui(staffUsername)));
		navigation.add(Box.createVerticalStrut(8));
		navigation.add(createSidebarButton("Receipt History", false,
				event -> POSReceiptHistoryUI.createAndShowGui(staffUsername)));
		sidebar.add(brand, BorderLayout.NORTH);
		sidebar.add(navigation, BorderLayout.CENTER);

		RoundedButton logoutButton = createSidebarButton("Logout", true, event -> confirmLogout());
		logoutButton.useDanger();
		logoutButton.setHorizontalAlignment(SwingConstants.CENTER);
		logoutButton.setVerticalInset(0);
		sidebar.add(logoutButton, BorderLayout.SOUTH);
		return sidebar;
	}

	private void refreshProductCategoryNavigation() {
		productCategoryNavigation.removeAll();
		addProductTypeNavigation(POSInventoryDatabase.PRESCRIPTION, PRESCRIPTION_CATEGORIES);
		addProductTypeNavigation(POSInventoryDatabase.NON_PRESCRIPTION, NON_PRESCRIPTION_CATEGORIES);
		productCategoryNavigation.revalidate();
		productCategoryNavigation.repaint();
	}

	private void addProductTypeNavigation(String productType, List<String> categories) {
		boolean selectedType = productType.equals(currentProductType);
		JButton typeButton = createSidebarButton(productType, selectedType, event -> {
			currentProductType = productType;
			currentProductCategory = "All";
			refreshProductCategoryNavigation();
			filterProducts(currentSearchText, currentProductType, currentProductCategory);
		});
		productCategoryNavigation.add(typeButton);

		if (selectedType) {
			for (String category : categories) {
				boolean selectedCategory = category.equals(currentProductCategory);
				JButton categoryButton = createSidebarButton(category, selectedCategory, event -> {
					currentProductCategory = category;
					refreshProductCategoryNavigation();
					filterProducts(currentSearchText, currentProductType, currentProductCategory);
				}, 12);
				productCategoryNavigation.add(categoryButton);
			}
		}
	}

	private RoundedButton createSidebarButton(String text, boolean selected, ActionListener action) {
		return createSidebarButton(text, selected, action, 0);
	}

	private RoundedButton createSidebarButton(String text, boolean selected, ActionListener action, int indent) {
		RoundedButton button = new RoundedButton(text);
		button.setAlignmentX(Component.CENTER_ALIGNMENT);
		button.setMaximumSize(new Dimension(Integer.MAX_VALUE, indent > 0 ? 36 : 42));
		button.setHorizontalAlignment(SwingConstants.LEFT);
		button.setMargin(new Insets(7, 14 + indent, 7, 8));
		button.setFont(new Font(FONT_FAMILY, indent > 0 ? Font.PLAIN : Font.BOLD, indent > 0 ? 12 : 13));
		button.setVerticalInset(2);
		if (selected) {
			button.usePrimary();
		} else {
			button.useNav();
		}
		if (action != null) {
			button.addActionListener(action);
		}
		return button;
	}

	private void confirmLogout() {
		if (ModernDialogs.confirm(currentFrame, "Confirm logout",
				"Are you sure you want to log out?", "Log Out", "Cancel")) {
			currentFrame.dispose();
			LoginUI.createAndShowGui();
		}
	}

	private JPanel createSearchAndCategories() {
		JPanel area = new JPanel(new BorderLayout(0, 8));
		area.setOpaque(false);
		JLabel loggedInLabel = new JLabel("Welcome to POS: " + staffUsername, SwingConstants.RIGHT);
		loggedInLabel.setFont(new Font(FONT_FAMILY, Font.BOLD, 12));
		loggedInLabel.setForeground(TEXT_BLUE);
		area.add(loggedInLabel, BorderLayout.NORTH);

		JTextField searchField = new RoundedTextField();
		searchField.setFont(new Font(FONT_FAMILY, Font.PLAIN, 14));
		searchField.setBorder(new EmptyBorder(6, 16, 6, 16));
		searchField.setToolTipText("Search medicines by name or barcode");
		searchField.setPreferredSize(new Dimension(0, 44));
		final String searchHint = "Search medicines...";
		final boolean[] showingSearchHint = {true};
		searchField.setText(searchHint);
		searchField.setForeground(MUTED_TEXT);
		searchField.addFocusListener(new FocusAdapter() {
			@Override
			public void focusGained(FocusEvent event) {
				if (showingSearchHint[0]) {
					searchField.setText("");
					searchField.setForeground(TEXT_BLUE);
					showingSearchHint[0] = false;
				}
			}

			@Override
			public void focusLost(FocusEvent event) {
				if (searchField.getText().trim().isEmpty()) {
					showingSearchHint[0] = true;
					searchField.setText(searchHint);
					searchField.setForeground(MUTED_TEXT);
				}
			}
		});
		searchField.getDocument().addDocumentListener(new DocumentListener() {
			@Override
			public void insertUpdate(DocumentEvent event) {
				updateSearchResults(searchField, showingSearchHint[0]);
			}

			@Override
			public void removeUpdate(DocumentEvent event) {
				updateSearchResults(searchField, showingSearchHint[0]);
			}

			@Override
			public void changedUpdate(DocumentEvent event) {
				updateSearchResults(searchField, showingSearchHint[0]);
			}
		});
		JPanel searchRow = new JPanel(new BorderLayout(8, 0));
		searchRow.setOpaque(false);
		searchRow.add(searchField, BorderLayout.CENTER);
		area.add(searchRow, BorderLayout.CENTER);
		return area;
	}

	private void updateSearchResults(JTextField searchField, boolean showingSearchHint) {
		String searchText = showingSearchHint ? "" : searchField.getText();
		currentSearchText = searchText;
		filterProducts(searchText, currentProductType, currentProductCategory);
	}

	private JPanel createProductsSection() {
		JPanel area = new JPanel(new BorderLayout(0, 10));
		area.setOpaque(false);

		JPanel stockSection = createSection("Available Medicines", itemCountLabel);
		productGrid.setOpaque(false);
		productGrid.setBorder(new EmptyBorder(5, 10, 10, 10));
		filterProducts("", currentProductType, currentProductCategory);
		startInventoryRefreshTimer();
		stockSection.add(createStyledScrollPane(productGrid), BorderLayout.CENTER);
		area.add(stockSection, BorderLayout.CENTER);
		return area;
	}

	private void startInventoryRefreshTimer() {
		Timer inventoryTimer = new Timer(1000, event -> {
			secondsUntilInventoryRefresh--;
			if (secondsUntilInventoryRefresh <= 0) {
				filterProducts(currentSearchText, currentProductType, currentProductCategory);
				secondsUntilInventoryRefresh = INVENTORY_REFRESH_SECONDS;
			}
		});
		inventoryTimer.start();
	}

	private JPanel createCartSection() {
		JPanel section = createSection("Current Cart", cartCountLabel);
		section.setPreferredSize(new Dimension(340, 0));

		JList<String> cartList = new JList<>(cartListModel);
		cartList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
		cartList.setFixedCellHeight(38);
		cartList.setOpaque(false);
		CartCellRenderer cartRenderer = new CartCellRenderer();
		cartList.setCellRenderer(cartRenderer);
		MouseAdapter cartHoverTracker = new MouseAdapter() {
			@Override
			public void mouseMoved(MouseEvent event) {
				int index = cartList.locationToIndex(event.getPoint());
				Rectangle bounds = index >= 0 ? cartList.getCellBounds(index, index) : null;
				if (bounds == null || !bounds.contains(event.getPoint())) {
					index = -1;
				}
				cartRenderer.setHoverIndex(index);
				cartList.repaint();
			}

			@Override
			public void mouseExited(MouseEvent event) {
				cartRenderer.setHoverIndex(-1);
				cartList.repaint();
			}
		};
		cartList.addMouseListener(cartHoverTracker);
		cartList.addMouseMotionListener(cartHoverTracker);

		JTextField ticketNumberField = new RoundedTextField();
		ticketNumberField.setToolTipText("Enter a queue ticket number");
		RoundedButton loadTicketButton = new RoundedButton("Load");
		loadTicketButton.usePrimary();
		loadTicketButton.addActionListener(event -> loadQueueTicket(ticketNumberField));
		ticketNumberField.addActionListener(event -> loadQueueTicket(ticketNumberField));
		JPanel ticketLookupRow = new JPanel(new BorderLayout(6, 0));
		ticketLookupRow.setOpaque(false);
		ticketLookupRow.add(ticketNumberField, BorderLayout.CENTER);
		ticketLookupRow.add(loadTicketButton, BorderLayout.EAST);
		JPanel ticketLookup = new JPanel(new BorderLayout(0, 4));
		ticketLookup.setOpaque(false);
		JLabel ticketLookupLabel = new JLabel("Load queue ticket");
		ticketLookupLabel.setFont(new Font(FONT_FAMILY, Font.BOLD, 12));
		ticketLookupLabel.setForeground(MUTED_TEXT);
		ticketLookup.add(ticketLookupLabel, BorderLayout.NORTH);
		ticketLookup.add(ticketLookupRow, BorderLayout.CENTER);

		JPanel cartListHolder = new RoundedPanel(new BorderLayout(), 16, CARD_BACKGROUND, BORDER);
		cartListHolder.setBorder(new EmptyBorder(4, 4, 4, 4));
		cartListHolder.add(createStyledScrollPane(cartList), BorderLayout.CENTER);

		JPanel cartContents = new JPanel(new BorderLayout(0, 8));
		cartContents.setOpaque(false);
		cartContents.setBorder(new EmptyBorder(8, 0, 4, 0));
		cartContents.add(ticketLookup, BorderLayout.NORTH);
		cartContents.add(cartListHolder, BorderLayout.CENTER);
		section.add(cartContents, BorderLayout.CENTER);

		JPanel cartFooter = new JPanel();
		cartFooter.setLayout(new BoxLayout(cartFooter, BoxLayout.Y_AXIS));
		cartFooter.setOpaque(false);
		JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 6));
		controls.setOpaque(false);
		RoundedButton removeButton = new RoundedButton("Remove");
		removeButton.useDanger();
		removeButton.addActionListener(event -> {
			int[] selectedIndices = cartList.getSelectedIndices();
			if (selectedIndices.length == 0) {
				ModernDialogs.message(currentFrame, "No items selected",
						"Select items to remove from the cart first.");
				return;
			}
			StringBuilder selectedItems = new StringBuilder("Remove these items?\n\n");
			for (int selectedIndex : selectedIndices) {
				selectedItems.append("- ").append(cartListModel.get(selectedIndex)).append("\n");
			}
			if (!ModernDialogs.confirm(currentFrame, "Confirm cart removal", selectedItems.toString(),
					"Remove", "Cancel")) {
				return;
			}
			String managerId = ModernDialogs.input(currentFrame, "Manager approval",
					"Enter manager ID to approve removal:");
			if (!LoginStaffAuthService.isManagerIdValid(managerId)) {
				ModernDialogs.message(currentFrame, "Manager approval failed",
						"Removal denied. A valid manager ID is required.");
				return;
			}
			List<POSInventoryDatabase.Medicine> selectedMedicines = new ArrayList<>();
			for (int selectedIndex : selectedIndices) {
				selectedMedicines.add(cartDisplayItems.get(selectedIndex));
			}
			cart.removeIf(medicine -> selectedMedicines.stream().anyMatch(selected -> selected == medicine));
			refreshCartList();
			updateTotals();
		});
		controls.add(removeButton);

		RoundedButton clearButton = new RoundedButton("Clear");
		clearButton.useSoft();
		clearButton.addActionListener(event -> {
			cart.clear();
			loadedQueueTicketNumber = null;
			refreshCartList();
			resetDiscountAuthorization();
			updateTotals();
		});
		controls.add(clearButton);
		cartFooter.add(controls);
		cartFooter.add(createCheckoutBar());
		section.add(cartFooter, BorderLayout.SOUTH);
		return section;
	}

	private JPanel createSection(String titleText, JLabel countLabel) {
		JPanel section = new RoundedPanel(new BorderLayout(), 24, PANEL_BACKGROUND, BORDER);
		section.setBorder(new EmptyBorder(14, 14, 14, 14));

		JPanel heading = new JPanel(new BorderLayout());
		heading.setOpaque(false);
		JLabel title = new JLabel(titleText);
		title.setFont(new Font(FONT_FAMILY, Font.BOLD, 16));
		title.setForeground(TEXT_BLUE);
		heading.add(title, BorderLayout.WEST);
		if (countLabel != null) {
			countLabel.setFont(new Font(FONT_FAMILY, Font.BOLD, 12));
			countLabel.setForeground(BLUE);
			heading.add(countLabel, BorderLayout.EAST);
		}
		section.add(heading, BorderLayout.NORTH);
		return section;
	}

	private JScrollPane createStyledScrollPane(Component view) {
		JScrollPane scrollPane = new JScrollPane(view);
		scrollPane.setBorder(null);
		scrollPane.setOpaque(false);
		scrollPane.getViewport().setOpaque(false);
		scrollPane.getVerticalScrollBar().setUI(new ModernScrollBarUI());
		scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(12, 0));
		scrollPane.getVerticalScrollBar().setOpaque(false);
		scrollPane.getVerticalScrollBar().setUnitIncrement(16);
		scrollPane.getHorizontalScrollBar().setUI(new ModernScrollBarUI());
		scrollPane.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 12));
		scrollPane.getHorizontalScrollBar().setOpaque(false);
		return scrollPane;
	}

	private JLabel createMutedLabel(String text) {
		JLabel label = new JLabel(text);
		label.setFont(new Font(FONT_FAMILY, Font.PLAIN, 13));
		label.setForeground(MUTED_TEXT);
		return label;
	}

	private void filterProducts(String searchText, String productType, String category) {
		productGrid.removeAll();
		String query = searchText == null ? "" : searchText.trim().toLowerCase();
		int visibleProducts = 0;
		for (POSInventoryDatabase.Medicine medicine : POSInventoryDatabase.findAll()) {
			boolean matchesSearch = query.isEmpty()
					|| medicine.name().toLowerCase().contains(query)
					|| medicine.barcodeName().toLowerCase().contains(query);
			boolean matchesType = productType.equals("All Products") || medicine.productType().equals(productType);
			boolean matchesCategory = category.equals("All") || medicine.category().equals(category);
			if (matchesSearch && matchesType && matchesCategory) {
				GridBagConstraints constraints = new GridBagConstraints();
				constraints.gridx = visibleProducts % 3;
				constraints.gridy = visibleProducts / 3;
				constraints.insets = new Insets(5, 5, 5, 5);
				constraints.anchor = GridBagConstraints.NORTHWEST;
				productGrid.add(createMedicineCard(medicine), constraints);
				visibleProducts++;
			}
		}
		GridBagConstraints rightSpace = new GridBagConstraints();
		rightSpace.gridx = 3;
		rightSpace.gridy = 0;
		rightSpace.weightx = 1;
		rightSpace.fill = GridBagConstraints.HORIZONTAL;
		productGrid.add(Box.createHorizontalGlue(), rightSpace);

		int rows = (visibleProducts + 2) / 3;
		GridBagConstraints bottomSpace = new GridBagConstraints();
		bottomSpace.gridx = 0;
		bottomSpace.gridy = rows;
		bottomSpace.gridwidth = 3;
		bottomSpace.weighty = 1;
		bottomSpace.fill = GridBagConstraints.VERTICAL;
		productGrid.add(Box.createVerticalGlue(), bottomSpace);
		productGrid.setPreferredSize(new Dimension(3 * (CARD_WIDTH + 10) + 20,
				Math.max(1, rows) * (CARD_HEIGHT + 10) + 20));
		itemCountLabel.setText(visibleProducts + " items");
		productGrid.revalidate();
		productGrid.repaint();
	}

	private JPanel createMedicineCard(POSInventoryDatabase.Medicine medicine) {
		RoundedPanel card = new RoundedPanel(new BorderLayout(5, 6), 18, CARD_BACKGROUND, BORDER);
		card.setPreferredSize(new Dimension(CARD_WIDTH, CARD_HEIGHT));
		card.setBorder(new EmptyBorder(10, 10, 10, 10));
		card.add(createMedicineImage(medicine), BorderLayout.NORTH);

		JPanel detailsPanel = new JPanel();
		detailsPanel.setLayout(new BoxLayout(detailsPanel, BoxLayout.Y_AXIS));
		detailsPanel.setOpaque(false);
		JLabel name = new JLabel(medicine.name());
		name.setFont(new Font(FONT_FAMILY, Font.BOLD, 13));
		name.setForeground(TEXT_BLUE);
		detailsPanel.add(name);

		JLabel details = new JLabel(medicine.barcodeName());
		details.setFont(new Font(FONT_FAMILY, Font.PLAIN, 11));
		details.setForeground(MUTED_TEXT);
		detailsPanel.add(Box.createVerticalStrut(2));
		detailsPanel.add(details);

		boolean prescription = POSInventoryDatabase.PRESCRIPTION.equals(medicine.productType());
		PillLabel typeTag = prescription
				? new PillLabel("Rx", new Color(236, 229, 251), new Color(94, 62, 160))
				: new PillLabel("OTC", new Color(220, 244, 232), new Color(28, 112, 72));
		detailsPanel.add(Box.createVerticalStrut(5));
		detailsPanel.add(typeTag);
		card.add(detailsPanel, BorderLayout.CENTER);

		JPanel bottom = new JPanel(new BorderLayout());
		bottom.setOpaque(false);
		JLabel price = new JLabel(String.format("₱%.2f", medicine.price()));
		price.setFont(new Font(FONT_FAMILY, Font.BOLD, 16));
		price.setForeground(BLUE);
		bottom.add(price, BorderLayout.WEST);
		PillLabel stock = createStockPill(medicine);
		bottom.add(stock, BorderLayout.EAST);

		card.add(bottom, BorderLayout.SOUTH);
		MouseAdapter addMedicineListener = new MouseAdapter() {
			@Override
			public void mouseEntered(MouseEvent event) {
				card.setBackground(MEDICINE_HOVER);
				card.setBorderColor(ACCENT_BORDER);
			}

			@Override
			public void mouseExited(MouseEvent event) {
				Point point = SwingUtilities.convertPoint(
						(Component) event.getSource(), event.getPoint(), card);
				if (!card.contains(point)) {
					card.setBackground(CARD_BACKGROUND);
					card.setBorderColor(BORDER);
				}
			}

			@Override
			public void mousePressed(MouseEvent event) {
				card.setBackground(MEDICINE_PRESSED);
				card.setBorderColor(BLUE);
			}

			@Override
			public void mouseReleased(MouseEvent event) {
				Point point = SwingUtilities.convertPoint(
						(Component) event.getSource(), event.getPoint(), card);
				boolean inside = card.contains(point);
				card.setBackground(inside ? MEDICINE_HOVER : CARD_BACKGROUND);
				card.setBorderColor(inside ? ACCENT_BORDER : BORDER);
			}

			@Override
			public void mouseClicked(MouseEvent event) {
				addToCart(medicine);
			}
		};
		addClickListener(card, addMedicineListener);
		card.setCursor(new Cursor(Cursor.HAND_CURSOR));
		return card;
	}

	private PillLabel createStockPill(POSInventoryDatabase.Medicine medicine) {
		String text = "Stock: " + medicine.stock();
		if (medicine.stock() <= 0) {
			return new PillLabel(text, new Color(253, 232, 232), new Color(170, 48, 48));
		}
		if (medicine.stock() <= 10) {
			return new PillLabel(text, new Color(255, 241, 214), new Color(150, 92, 10));
		}
		return new PillLabel(text, new Color(220, 244, 232), new Color(28, 112, 72));
	}

	private JLabel createMedicineImage(POSInventoryDatabase.Medicine medicine) {
		JLabel imageLabel = new RoundedImageLabel();
		imageLabel.setPreferredSize(new Dimension(0, 92));
		imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
		String imagePath = medicine.imagePath();
		if (imagePath != null && !imagePath.isBlank()) {
			URL imageUrl = imagePath.startsWith("/") ? POSpharmacy.class.getResource(imagePath) : null;
			ImageIcon source = imageUrl == null ? new ImageIcon(imagePath) : new ImageIcon(imageUrl);
			if (source.getIconWidth() > 0 && source.getIconHeight() > 0) {
				Image scaled = source.getImage().getScaledInstance(116, 82, Image.SCALE_SMOOTH);
				imageLabel.setIcon(new ImageIcon(scaled));
				return imageLabel;
			}
		}
		imageLabel.setText("No image");
		imageLabel.setFont(new Font(FONT_FAMILY, Font.PLAIN, 12));
		imageLabel.setForeground(MUTED_TEXT);
		return imageLabel;
	}

	private void addClickListener(Component component, MouseAdapter listener) {
		component.addMouseListener(listener);
		if (component instanceof java.awt.Container container) {
			for (Component child : container.getComponents()) {
				addClickListener(child, listener);
			}
		}
	}

	private void addToCart(POSInventoryDatabase.Medicine medicine) {
		long reservedUnits = cart.stream().filter(item -> item == medicine).count();
		if (reservedUnits >= medicine.stock()) {
			ModernDialogs.message(currentFrame, "Out of stock", "This medicine is out of stock.");
			return;
		}
		cart.add(medicine);
		refreshCartList();
		updateTotals();
	}

	private void loadQueueTicket(JTextField ticketNumberField) {
		String ticketNumber = ticketNumberField.getText().trim().toUpperCase(java.util.Locale.ROOT);
		KioskQueueTicket ticket = KioskQueueDatabase.findWaitingTicket(ticketNumber);
		if (ticket == null) {
			ModernDialogs.message(currentFrame, "Ticket not found",
					"No waiting ticket was found with that number.");
			return;
		}
		if (ticket.paid()) {
			ModernDialogs.message(currentFrame, "Ticket already paid",
					"This ticket has already been paid.");
			return;
		}
		boolean nonPrescription = "NON-PRESCRIPTION".equalsIgnoreCase(ticket.service());
		if (nonPrescription && ticket.cartItems().isEmpty()) {
			ModernDialogs.message(currentFrame, "Empty ticket", "This ticket has no saved cart items.");
			return;
		}
		if (!cart.isEmpty() && !ModernDialogs.confirm(currentFrame, "Replace current cart",
				"Replace the current cart with ticket " + ticket.ticketNumber() + "?",
				"Replace", "Cancel")) {
			return;
		}

		List<POSInventoryDatabase.Medicine> loadedItems = new ArrayList<>();
		if (nonPrescription) {
			List<POSInventoryDatabase.Medicine> inventory = POSInventoryDatabase.findAll();
			for (KioskQueueTicket.CartItem cartItem : ticket.cartItems()) {
				POSInventoryDatabase.Medicine medicine = inventory.stream()
						.filter(item -> item.barcode().equals(cartItem.barcode()))
						.findFirst()
						.orElse(null);
				if (medicine == null || !POSInventoryDatabase.NON_PRESCRIPTION.equals(medicine.productType())
						|| cartItem.quantity() < 1 || cartItem.quantity() > medicine.stock()) {
					ModernDialogs.message(currentFrame, "Cannot load ticket",
							"A product on this ticket is unavailable or has insufficient stock.");
					return;
				}
				for (int quantity = 0; quantity < cartItem.quantity(); quantity++) {
					loadedItems.add(medicine);
				}
			}
		}

		cart.clear();
		cart.addAll(loadedItems);
		loadedQueueTicketNumber = ticket.ticketNumber();
		resetDiscountAuthorization();
		refreshCartList();
		updateTotals();
		ticketNumberField.setText(ticket.ticketNumber());
		if (!nonPrescription) {
			ModernDialogs.message(currentFrame, "Prescription ticket loaded",
					"Prescription ticket " + ticket.ticketNumber()
							+ " loaded. Add the prescribed medicines to the cart before payment.");
		}
	}

	private void refreshCartList() {
		cartListModel.clear();
		cartDisplayItems.clear();
		for (POSInventoryDatabase.Medicine medicine : cart) {
			if (cartDisplayItems.stream().anyMatch(item -> item == medicine)) {
				continue;
			}
			cartDisplayItems.add(medicine);
			long quantity = cart.stream().filter(item -> item == medicine).count();
			double lineTotal = medicine.price() * quantity;
			cartListModel.addElement(medicine.name() + "  -  " + String.format("₱%.2f", lineTotal)
					+ " x" + quantity);
		}
	}

	private JPanel createCheckoutBar() {
		JPanel checkout = new RoundedPanel(new GridBagLayout(), 18, CARD_BACKGROUND, BORDER);
		checkout.setBorder(new EmptyBorder(CHECKOUT_PADDING, CHECKOUT_PADDING, CHECKOUT_PADDING, CHECKOUT_PADDING));

		JPanel discountPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 2));
		discountPanel.setOpaque(false);
		discountPanel.add(createMutedLabel("Discount %"));
		discountField.setEditable(false);
		discountField.setToolTipText("Manager approval is required to edit the discount");
		discountField.getDocument().addDocumentListener(new DocumentListener() {
			@Override
			public void insertUpdate(DocumentEvent event) {
				updateTotals();
			}

			@Override
			public void removeUpdate(DocumentEvent event) {
				updateTotals();
			}

			@Override
			public void changedUpdate(DocumentEvent event) {
				updateTotals();
			}
		});
		discountPanel.add(discountField);

		RoundedButton discountButton = new RoundedButton("Discount");
		discountButton.useSecondary();
		discountButton.setToolTipText("Enter a manager ID to edit the discount percentage");
		discountButton.addActionListener(event -> authorizeDiscountEditing());
		discountPanel.add(discountButton);
		addCheckoutRow(checkout, discountPanel, CHECKOUT_DISCOUNT_ROW);

		RoundedButton eligibilityButton = new RoundedButton("PWD / Senior ID");
		eligibilityButton.useSecondary();
		eligibilityButton.setToolTipText("Verify an eligibility ID for a 20% discount");
		eligibilityButton.addActionListener(event -> verifyEligibilityId());
		addCheckoutRow(checkout, eligibilityButton, CHECKOUT_ELIGIBILITY_ROW);

		JPanel totals = new JPanel(new GridLayout(3, 2, 8, 2));
		totals.setOpaque(false);
		totals.setBorder(new EmptyBorder(8, 4, 8, 4));
		totals.add(createMutedLabel("Subtotal"));
		subtotalLabel.setFont(new Font(FONT_FAMILY, Font.PLAIN, 13));
		subtotalLabel.setForeground(TEXT_BLUE);
		subtotalLabel.setHorizontalAlignment(SwingConstants.RIGHT);
		totals.add(subtotalLabel);
		totals.add(createMutedLabel("Discount"));
		discountLabel.setFont(new Font(FONT_FAMILY, Font.PLAIN, 13));
		discountLabel.setForeground(TEXT_BLUE);
		discountLabel.setHorizontalAlignment(SwingConstants.RIGHT);
		totals.add(discountLabel);
		JLabel totalText = new JLabel("Total");
		totalText.setFont(new Font(FONT_FAMILY, Font.BOLD, 16));
		totalText.setForeground(TEXT_BLUE);
		totals.add(totalText);
		totalLabel.setFont(new Font(FONT_FAMILY, Font.BOLD, 22));
		totalLabel.setForeground(BLUE);
		totalLabel.setHorizontalAlignment(SwingConstants.RIGHT);
		totals.add(totalLabel);
		addCheckoutRow(checkout, totals, CHECKOUT_TOTALS_ROW);

		JPanel paymentPanel = new JPanel();
		paymentPanel.setLayout(new BoxLayout(paymentPanel, BoxLayout.Y_AXIS));
		paymentPanel.setOpaque(false);
		JPanel paymentMethodsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
		paymentMethodsPanel.setOpaque(false);

		JRadioButton cashOption = new PillRadioButton("Cash", true);
		JRadioButton cardOption = new PillRadioButton("Card", false);
		ButtonGroup paymentMethods = new ButtonGroup();
		paymentMethods.add(cashOption);
		paymentMethods.add(cardOption);
		paymentMethodsPanel.add(cashOption);
		paymentMethodsPanel.add(cardOption);
		paymentPanel.add(paymentMethodsPanel);

		JPanel paymentInput = new JPanel(new CardLayout());
		paymentInput.setOpaque(false);
		JTextField cashInput = new RoundedTextField(7);
		cashInput.setToolTipText("Cash received from the customer");
		((javax.swing.text.AbstractDocument) cashInput.getDocument()).setDocumentFilter(new DecimalDocumentFilter());
		JPanel cashPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
		cashPanel.setOpaque(false);
		cashPanel.add(createMutedLabel("Received ₱"));
		cashPanel.add(cashInput);
		paymentInput.add(cashPanel, "CASH");

		JComboBox<String> cardOptions = new RoundedComboBox(new String[]{"Visa", "Mastercard", "American Express", "Debit"});
		JTextField cardNumberInput = new RoundedTextField(12);
		cardNumberInput.setToolTipText("Card number");
		((javax.swing.text.AbstractDocument) cardNumberInput.getDocument()).setDocumentFilter(new DigitsOnlyDocumentFilter());
		JPanel cardPanel = new JPanel();
		cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
		cardPanel.setOpaque(false);
		cardOptions.setAlignmentX(Component.LEFT_ALIGNMENT);
		cardPanel.add(cardOptions);
		JPanel cardNumberPanel = new JPanel(new BorderLayout(6, 0));
		cardNumberPanel.setOpaque(false);
		cardNumberPanel.add(createMutedLabel("Card No."), BorderLayout.WEST);
		cardNumberPanel.add(cardNumberInput, BorderLayout.CENTER);
		cardNumberPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
		cardNumberPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, cardNumberInput.getPreferredSize().height));
		cardPanel.add(Box.createVerticalStrut(5));
		cardPanel.add(cardNumberPanel);
		paymentInput.add(cardPanel, "CARD");
		paymentPanel.add(paymentInput);

		CardLayout paymentInputLayout = (CardLayout) paymentInput.getLayout();
		cashOption.addActionListener(event -> paymentInputLayout.show(paymentInput, "CASH"));
		cardOption.addActionListener(event -> paymentInputLayout.show(paymentInput, "CARD"));

		RoundedButton payButton = new RoundedButton("Transact");
		payButton.usePrimary();
		payButton.setFont(new Font(FONT_FAMILY, Font.BOLD, 15));
		payButton.setMargin(new Insets(11, 16, 11, 16));
		payButton.addActionListener(event -> processTransaction(
				cashOption.isSelected(),
				cashInput.getText(),
				(String) cardOptions.getSelectedItem(),
				cardNumberInput.getText()
		));
		payButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, payButton.getPreferredSize().height));
		payButton.setAlignmentX(Component.LEFT_ALIGNMENT);
		paymentPanel.add(Box.createVerticalStrut(6));
		paymentPanel.add(payButton);
		addCheckoutRow(checkout, paymentPanel, CHECKOUT_PAYMENT_ROW);
		return checkout;
	}

	private void addCheckoutRow(JPanel checkout, Component component, int row) {
		GridBagConstraints constraints = new GridBagConstraints();
		constraints.gridx = 0;
		constraints.gridy = row;
		constraints.weightx = 1;
		constraints.fill = GridBagConstraints.HORIZONTAL;
		constraints.anchor = GridBagConstraints.NORTHWEST;
		constraints.insets = new Insets(0, 0, CHECKOUT_ROW_GAP, 0);
		checkout.add(component, constraints);
	}

	private void showReceiptPreview(String receiptText) {
		if (cart.isEmpty()) {
			ModernDialogs.message(currentFrame, "Empty receipt",
					"Add at least one medicine before printing a receipt.");
			return;
		}

		JEditorPane receiptPane = POSReceiptTemplate.createPane(receiptText);
		receiptPane.setPreferredSize(new Dimension(360, 620));
		JScrollPane receiptScroll = createStyledScrollPane(receiptPane);
		receiptScroll.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(BORDER),
				new EmptyBorder(8, 8, 8, 8)));
		receiptScroll.getViewport().setOpaque(true);
		receiptScroll.getViewport().setBackground(new Color(242, 245, 249));
		receiptScroll.setPreferredSize(new Dimension(420, 560));

		if (ModernDialogs.form(currentFrame, "Receipt Preview", receiptScroll,
				"Close", "Print / Save PDF")) {
			printReceipt(receiptText);
		}
	}

	private String createReceiptText(String receiptNumber, LocalDateTime createdAt) {
		List<POSReceiptTemplate.Item> receiptItems = new ArrayList<>();
		for (POSInventoryDatabase.Medicine medicine : cartDisplayItems) {
			long quantity = cart.stream().filter(item -> item == medicine).count();
			receiptItems.add(new POSReceiptTemplate.Item(
					medicine.name(), quantity, medicine.price() * quantity));
		}
		double subtotal = calculateSubtotal();
		double total = Math.max(0, subtotal - discountAmount);
		return POSReceiptTemplate.createHtml(receiptNumber, createdAt, staffUsername,
				loadedQueueTicketNumber, receiptItems, cart.size(), subtotal, discountAmount,
				total, lastPaymentMethod, lastPaymentReceived, lastChange);
	}

	private void printReceipt(String receiptText) {
		JEditorPane receiptPane = POSReceiptTemplate.createPane(receiptText);
		try {
			receiptPane.print();
		} catch (PrinterException exception) {
			ModernDialogs.message(currentFrame, "Print error",
					"The receipt could not be printed: " + exception.getMessage());
		}
	}

	private void authorizeDiscountEditing() {
		String managerId = ModernDialogs.input(currentFrame, "Manager approval",
				"Enter Manager ID to edit the discount:");
		if (managerId == null) {
			return;
		}
		if (!LoginStaffAuthService.isManagerIdValid(managerId.trim())) {
			ModernDialogs.message(currentFrame, "Manager approval failed",
					"Discount editing denied. A valid manager ID is required.");
			return;
		}
		discountEditAuthorized = true;
		discountField.setEditable(true);
		discountField.setToolTipText("Enter a discount from 0 to 100");
		discountField.requestFocusInWindow();
		discountField.selectAll();
	}

	private void verifyEligibilityId() {
		String id = requestDigitsOnly("Enter PWD or Senior Citizen ID:");
		if (id != null && !id.trim().isEmpty()) {
			String managerId = ModernDialogs.input(currentFrame, "Manager approval",
					"Enter Manager ID to approve the discount:");
			if (LoginStaffAuthService.isManagerIdValid(managerId)) {
				discountAmount = calculateSubtotal() * 0.20;
				discountField.setText("20");
				updateTotals();
				ModernDialogs.message(currentFrame, "Discount applied",
						"Manager approved. A 20% discount was applied.");
			}
		}
	}

	private String requestDigitsOnly(String message) {
		JTextField input = new RoundedTextField();
		input.setPreferredSize(new Dimension(320, 38));
		((javax.swing.text.AbstractDocument) input.getDocument()).setDocumentFilter(new DigitsOnlyDocumentFilter());
		JPanel body = new JPanel(new BorderLayout(0, 8));
		body.setOpaque(false);
		JLabel prompt = new JLabel(message);
		prompt.setFont(new Font(FONT_FAMILY, Font.PLAIN, 14));
		prompt.setForeground(MUTED_TEXT);
		body.add(prompt, BorderLayout.NORTH);
		body.add(input, BorderLayout.CENTER);
		return ModernDialogs.form(currentFrame, "PWD / Senior ID", body, "OK") ? input.getText() : null;
	}

	private void processTransaction(boolean cashPayment, String cashText, String cardType, String cardNumber) {
		if (discountEditAuthorized && !isDiscountPercentageValid()) {
			ModernDialogs.message(currentFrame, "Invalid discount", "Enter a discount from 0 to 100.");
			discountField.requestFocusInWindow();
			return;
		}
		if (loadedQueueTicketNumber == null || loadedQueueTicketNumber.isBlank()) {
			ModernDialogs.message(currentFrame, "Ticket required",
					"Load a valid queue ticket before transacting.");
			return;
		}
		if (cart.isEmpty()) {
			ModernDialogs.message(currentFrame, "Empty sale", "Add at least one medicine before transacting.");
			return;
		}

		double total = Math.max(0, calculateSubtotal() - discountAmount);
		if (cashPayment) {
			try {
				double cashReceived = Double.parseDouble(cashText);
				if (cashReceived < total) {
					throw new NumberFormatException();
				}
				double change = cashReceived - total;
				lastPaymentMethod = "Cash";
				lastPaymentReceived = cashReceived;
				lastChange = change;
				ModernDialogs.message(currentFrame, "Payment accepted",
						String.format("Payment accepted.\nChange: ₱%.2f", change));
				completePaidTransaction();
			} catch (NumberFormatException exception) {
				ModernDialogs.message(currentFrame, "Invalid cash",
						"Enter cash equal to or greater than the total.");
			}
			return;
		}

		String digitsOnly = cardNumber.replaceAll("\\s+", "");
		if (!digitsOnly.matches("\\d{12,19}")) {
			ModernDialogs.message(currentFrame, "Invalid card",
					"Enter a valid card number with 12 to 19 digits.");
			return;
		}
		ModernDialogs.message(currentFrame, "Payment accepted",
				String.format("%s payment accepted.\nTotal: ₱%.2f", cardType, total));
		lastPaymentMethod = cardType;
		lastPaymentReceived = total;
		lastChange = 0;
		completePaidTransaction();
	}

	private void completePaidTransaction() {
		double total = Math.max(0, calculateSubtotal() - discountAmount);
		POSReceiptDatabase.Receipt receipt = POSReceiptDatabase.save(staffUsername, lastPaymentMethod,
				total, this::createReceiptText);
		showReceiptPreview(receipt.receiptText());
		completeInventorySale();
		filterProducts(currentSearchText, currentProductType, currentProductCategory);
		if (loadedQueueTicketNumber != null) {
			KioskQueueDatabase.markPaid(loadedQueueTicketNumber);
			loadedQueueTicketNumber = null;
		}
		clearSale();
	}

	private void completeInventorySale() {
		for (POSInventoryDatabase.Medicine medicine : cart) {
			POSInventoryDatabase.removeOneFromStock(medicine, staffUsername);
		}
	}

	private void clearSale() {
		cart.clear();
		loadedQueueTicketNumber = null;
		refreshCartList();
		resetDiscountAuthorization();
		updateTotals();
	}

	private void resetDiscountAuthorization() {
		discountEditAuthorized = false;
		discountField.setEditable(false);
		discountField.setToolTipText("Manager approval is required to edit the discount");
		discountAmount = 0;
		discountField.setText("0");
	}

	private boolean isDiscountPercentageValid() {
		try {
			double percentage = Double.parseDouble(discountField.getText().trim());
			return Double.isFinite(percentage) && percentage >= 0 && percentage <= 100;
		} catch (NumberFormatException exception) {
			return false;
		}
	}

	private double calculateSubtotal() {
		return cart.stream().mapToDouble(POSInventoryDatabase.Medicine::price).sum();
	}

	private void updateTotals() {
		double subtotal = calculateSubtotal();
		if (discountEditAuthorized && isDiscountPercentageValid()) {
			double percentage = Double.parseDouble(discountField.getText().trim());
			discountAmount = subtotal * percentage / 100;
		}
		double total = Math.max(0, subtotal - discountAmount);
		cartCountLabel.setText(cart.size() + (cart.size() == 1 ? " item" : " items"));
		subtotalLabel.setText(String.format("₱%.2f", subtotal));
		discountLabel.setText(String.format("-₱%.2f", discountAmount));
		totalLabel.setText(String.format("₱%.2f", total));
	}

	private static class DigitsOnlyDocumentFilter extends DocumentFilter {
		@Override
		public void insertString(FilterBypass bypass, int offset, String text, AttributeSet attributes)
				throws BadLocationException {
			String digits = text == null ? "" : text.replaceAll("\\D", "");
			if (!digits.isEmpty()) {
				bypass.insertString(offset, digits, attributes);
			}
		}

		@Override
		public void replace(FilterBypass bypass, int offset, int length, String text, AttributeSet attributes)
				throws BadLocationException {
			String digits = text == null ? "" : text.replaceAll("\\D", "");
			bypass.replace(offset, length, digits, attributes);
		}
	}

	private static class DecimalDocumentFilter extends DocumentFilter {
		@Override
		public void insertString(FilterBypass bypass, int offset, String text, AttributeSet attributes)
				throws BadLocationException {
			replace(bypass, offset, 0, text, attributes);
		}

		@Override
		public void replace(FilterBypass bypass, int offset, int length, String text, AttributeSet attributes)
				throws BadLocationException {
			String current = bypass.getDocument().getText(0, bypass.getDocument().getLength());
			String replacement = text == null ? "" : text.replaceAll("[^0-9.]", "");
			String result = current.substring(0, offset) + replacement + current.substring(offset + length);
			if (result.chars().filter(character -> character == '.').count() <= 1) {
				bypass.replace(0, current.length(), result, attributes);
			}
		}
	}

	
	
	

	private static void enableAntialiasing(Graphics2D g2) {
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
	}

	private static class RoundedPanel extends JPanel {
		private final int arc;
		private Color borderColor;

		RoundedPanel(LayoutManager layout, int arc, Color background, Color borderColor) {
			super(layout);
			this.arc = arc;
			this.borderColor = borderColor;
			setOpaque(false);
			setBackground(background);
		}

		void setBorderColor(Color color) {
			this.borderColor = color;
			repaint();
		}

		@Override
		public void setBackground(Color color) {
			super.setBackground(color);
			repaint();
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = (Graphics2D) g.create();
			enableAntialiasing(g2);
			g2.setColor(getBackground());
			g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
			if (borderColor != null) {
				g2.setColor(borderColor);
				g2.setStroke(new BasicStroke(1f));
				g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
			}
			g2.dispose();
			super.paintComponent(g);
		}
	}

	private static class RoundedButton extends JButton {
		private static final Color DANGER = new Color(200, 55, 55);
		private static final Color DANGER_HOVER = new Color(216, 72, 72);
		private static final Color DANGER_PRESSED = new Color(166, 40, 40);

		private Color normalFill;
		private Color hoverFill;
		private Color pressedFill;
		private Color outline;
		private int verticalInset;

		RoundedButton(String text) {
			super(text);
			setContentAreaFilled(false);
			setFocusPainted(false);
			setBorderPainted(false);
			setOpaque(false);
			setRolloverEnabled(true);
			setCursor(new Cursor(Cursor.HAND_CURSOR));
			setFont(new Font(FONT_FAMILY, Font.BOLD, 13));
			setMargin(new Insets(7, 14, 7, 14));
			useSecondary();
		}

		void setVerticalInset(int inset) {
			this.verticalInset = inset;
			repaint();
		}

		private void applyStyle(Color normal, Color hover, Color pressed, Color foreground, Color border) {
			normalFill = normal;
			hoverFill = hover;
			pressedFill = pressed;
			outline = border;
			setForeground(foreground);
			repaint();
		}

		void usePrimary() {
			applyStyle(BLUE, BLUE_HOVER, BLUE_PRESSED, Color.WHITE, null);
		}

		void useSecondary() {
			applyStyle(Color.WHITE, HOVER_BACKGROUND, PRESSED_BACKGROUND, TEXT_BLUE, ACCENT_BORDER);
		}

		void useSoft() {
			applyStyle(SOFT_BLUE, HOVER_BACKGROUND, PRESSED_BACKGROUND, BLUE, null);
		}

		void useNav() {
			applyStyle(null, HOVER_BACKGROUND, PRESSED_BACKGROUND, TEXT_BLUE, null);
		}

		void useDanger() {
			applyStyle(DANGER, DANGER_HOVER, DANGER_PRESSED, Color.WHITE, null);
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = (Graphics2D) g.create();
			enableAntialiasing(g2);
			ButtonModel model = getModel();
			Color fill = normalFill;
			if (isEnabled()) {
				if (model.isPressed()) {
					fill = pressedFill;
				} else if (model.isRollover()) {
					fill = hoverFill;
				}
			}
			int y = verticalInset;
			int height = getHeight() - 1 - verticalInset * 2;
			if (fill != null) {
				g2.setColor(fill);
				g2.fillRoundRect(0, y, getWidth() - 1, height, 14, 14);
			}
			if (outline != null) {
				g2.setColor(outline);
				g2.setStroke(new BasicStroke(1f));
				g2.drawRoundRect(0, y, getWidth() - 1, height, 14, 14);
			}
			g2.dispose();
			super.paintComponent(g);
		}
	}

	private static class RoundedTextField extends JTextField {
		RoundedTextField() {
			super();
			init();
		}

		RoundedTextField(int columns) {
			super(columns);
			init();
		}

		RoundedTextField(String text, int columns) {
			super(text, columns);
			init();
		}

		private void init() {
			setOpaque(false);
			setFont(new Font(FONT_FAMILY, Font.PLAIN, 13));
			setForeground(TEXT_BLUE);
			setCaretColor(TEXT_BLUE);
			setSelectionColor(new Color(190, 215, 244));
			setSelectedTextColor(TEXT_BLUE);
			setBorder(new EmptyBorder(6, 12, 6, 12));
			addFocusListener(new FocusAdapter() {
				@Override
				public void focusGained(FocusEvent event) {
					repaint();
				}

				@Override
				public void focusLost(FocusEvent event) {
					repaint();
				}
			});
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = (Graphics2D) g.create();
			enableAntialiasing(g2);
			g2.setColor(isEditable() ? Color.WHITE : READONLY_FIELD);
			g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
			g2.setColor(isFocusOwner() && isEditable() ? BLUE : BORDER);
			g2.setStroke(new BasicStroke(isFocusOwner() && isEditable() ? 1.6f : 1f));
			g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
			g2.dispose();
			super.paintComponent(g);
		}
	}

	private static class RoundedComboBox extends JComboBox<String> {
		RoundedComboBox(String[] items) {
			super(items);
			setOpaque(false);
			setFont(new Font(FONT_FAMILY, Font.PLAIN, 12));
			setForeground(TEXT_BLUE);
			setBorder(new EmptyBorder(2, 6, 2, 0));
			setCursor(new Cursor(Cursor.HAND_CURSOR));
			setRenderer(new DefaultListCellRenderer() {
				@Override
				public Component getListCellRendererComponent(JList<?> list, Object value, int index,
						boolean isSelected, boolean cellHasFocus) {
					JLabel label = (JLabel) super.getListCellRendererComponent(
							list, value, index, isSelected, cellHasFocus);
					label.setFont(new Font(FONT_FAMILY, Font.PLAIN, 12));
					label.setForeground(TEXT_BLUE);
					label.setBorder(new EmptyBorder(6, 8, 6, 8));
					if (index == -1) {
						label.setOpaque(false);
					} else {
						label.setOpaque(true);
						label.setBackground(isSelected ? HOVER_BACKGROUND : Color.WHITE);
					}
					return label;
				}
			});
			setUI(new BasicComboBoxUI() {
				@Override
				protected JButton createArrowButton() {
					return new ChevronButton();
				}

				@Override
				public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
					
				}

				@Override
				protected ComboPopup createPopup() {
					return new BasicComboPopup(comboBox) {
						@Override
						protected void configurePopup() {
							super.configurePopup();
							setBorder(BorderFactory.createLineBorder(ACCENT_BORDER));
							scroller.getVerticalScrollBar().setUI(new ModernScrollBarUI());
							scroller.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
						}
					};
				}
			});
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = (Graphics2D) g.create();
			enableAntialiasing(g2);
			g2.setColor(Color.WHITE);
			g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
			g2.setColor(hasFocus() ? BLUE : BORDER);
			g2.setStroke(new BasicStroke(1f));
			g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
			g2.dispose();
			super.paintComponent(g);
		}
	}

	private static class ChevronButton extends JButton {
		ChevronButton() {
			setContentAreaFilled(false);
			setBorderPainted(false);
			setFocusPainted(false);
			setOpaque(false);
			setBorder(null);
		}

		@Override
		public Dimension getPreferredSize() {
			return new Dimension(22, 24);
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = (Graphics2D) g.create();
			enableAntialiasing(g2);
			g2.setColor(MUTED_TEXT);
			g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			int centerX = getWidth() / 2;
			int centerY = getHeight() / 2;
			g2.drawLine(centerX - 4, centerY - 2, centerX, centerY + 2);
			g2.drawLine(centerX, centerY + 2, centerX + 4, centerY - 2);
			g2.dispose();
		}
	}

	private static class PillLabel extends JLabel {
		private final Color pillBackground;

		PillLabel(String text, Color background, Color foreground) {
			super(text);
			this.pillBackground = background;
			setOpaque(false);
			setForeground(foreground);
			setFont(new Font(FONT_FAMILY, Font.BOLD, 11));
			setBorder(new EmptyBorder(3, 10, 3, 10));
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = (Graphics2D) g.create();
			enableAntialiasing(g2);
			g2.setColor(pillBackground);
			g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
			g2.dispose();
			super.paintComponent(g);
		}
	}

	private static class PillRadioButton extends JRadioButton {
		PillRadioButton(String text, boolean selected) {
			super(text, selected);
			setOpaque(false);
			setContentAreaFilled(false);
			setBorderPainted(false);
			setFocusPainted(false);
			setRolloverEnabled(true);
			setCursor(new Cursor(Cursor.HAND_CURSOR));
			setFont(new Font(FONT_FAMILY, Font.BOLD, 12));
		}

		@Override
		public Dimension getPreferredSize() {
			FontMetrics metrics = getFontMetrics(getFont());
			return new Dimension(metrics.stringWidth(getText()) + 30, 28);
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = (Graphics2D) g.create();
			enableAntialiasing(g2);
			boolean selected = isSelected();
			boolean hover = getModel().isRollover();
			Color fill = selected ? BLUE : hover ? HOVER_BACKGROUND : SOFT_BLUE;
			g2.setColor(fill);
			g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
			if (!selected) {
				g2.setColor(BORDER);
				g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
			}
			g2.setFont(getFont());
			g2.setColor(selected ? Color.WHITE : TEXT_BLUE);
			FontMetrics metrics = g2.getFontMetrics();
			int textX = (getWidth() - metrics.stringWidth(getText())) / 2;
			int textY = (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent();
			g2.drawString(getText(), textX, textY);
			g2.dispose();
		}
	}

	private static class RoundedImageLabel extends JLabel {
		RoundedImageLabel() {
			setOpaque(false);
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = (Graphics2D) g.create();
			enableAntialiasing(g2);
			g2.setColor(Color.WHITE);
			g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
			g2.setColor(BORDER);
			g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
			g2.dispose();
			super.paintComponent(g);
		}
	}

	private static class CartCellRenderer extends DefaultListCellRenderer {
		private int hoverIndex = -1;

		void setHoverIndex(int index) {
			this.hoverIndex = index;
		}

		@Override
		public Component getListCellRendererComponent(JList<?> list, Object value, int index,
				boolean isSelected, boolean cellHasFocus) {
			JLabel label = (JLabel) super.getListCellRendererComponent(
					list, value, index, isSelected, false);
			label.setFont(new Font(FONT_FAMILY, Font.PLAIN, 13));
			label.setForeground(TEXT_BLUE);
			label.setBorder(new EmptyBorder(6, 12, 6, 12));
			label.setOpaque(true);
			if (isSelected) {
				label.setBackground(PRESSED_BACKGROUND);
			} else if (index == hoverIndex) {
				label.setBackground(HOVER_BACKGROUND);
			} else {
				label.setBackground(CARD_BACKGROUND);
			}
			return label;
		}
	}

	private static class ModernScrollBarUI extends BasicScrollBarUI {
		@Override
		protected void configureScrollBarColors() {
			super.configureScrollBarColors();
			thumbColor = ACCENT_BORDER;
			trackColor = new Color(0, 0, 0, 0);
		}

		private JButton createZeroButton() {
			JButton button = new JButton();
			Dimension zero = new Dimension(0, 0);
			button.setPreferredSize(zero);
			button.setMinimumSize(zero);
			button.setMaximumSize(zero);
			return button;
		}

		@Override
		protected JButton createDecreaseButton(int orientation) {
			return createZeroButton();
		}

		@Override
		protected JButton createIncreaseButton(int orientation) {
			return createZeroButton();
		}

		@Override
		protected void paintTrack(Graphics g, JComponent component, Rectangle trackBounds) {
			
		}

		@Override
		protected void paintThumb(Graphics g, JComponent component, Rectangle thumbBounds) {
			if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) {
				return;
			}
			Graphics2D g2 = (Graphics2D) g.create();
			enableAntialiasing(g2);
			g2.setColor(isDragging ? BLUE : isThumbRollover() ? BLUE_HOVER : ACCENT_BORDER);
			int width = thumbBounds.width - 4;
			int height = thumbBounds.height - 4;
			int arc = Math.min(width, height);
			g2.fillRoundRect(thumbBounds.x + 2, thumbBounds.y + 2, width, height, arc, arc);
			g2.dispose();
		}
	}
}