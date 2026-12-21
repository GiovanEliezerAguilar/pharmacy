package finalproject;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import com.formdev.flatlaf.FlatLightLaf;

public class LoginUI {

    private static final int FRAME_W = 1000;
    private static final int FRAME_H = 600;

    private static final int CARD_X = 494;
    private static final int CARD_Y = 0;
    private static final int CARD_W = 477;
    private static final int CARD_H = 581;

    public static void main(String[] args) {

        FlatLightLaf.setup();

        SwingUtilities.invokeLater(LoginUI::createAndShowGui);
    }

    public static void createAndShowGui() {

        JFrame frame = new JFrame("ApotheCare");

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        frame.setUndecorated(true);

        JLayeredPane content = buildMainPanel(frame);
        content.setPreferredSize(new Dimension(FRAME_W, FRAME_H));

        frame.setContentPane(content);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);

        frame.setShape(new RoundRectangle2D.Double(
            0, 0, frame.getWidth(), frame.getHeight(), CORNER_RADIUS, CORNER_RADIUS));


        frame.setVisible(true);
    }
    
    private static final int CORNER_RADIUS = 21;
    
    private static JLayeredPane buildMainPanel(JFrame frame) {

        JLayeredPane root = new JLayeredPane();
        root.setPreferredSize(new Dimension(FRAME_W, FRAME_H));
        root.setLayout(null);

        LoginUIStyle.BackgroundPanel background =
                new LoginUIStyle.BackgroundPanel("/loginbg.png");

        background.setBounds(0, 0, FRAME_W, FRAME_H);
        root.add(background, Integer.valueOf(0));

        enableWindowDrag(frame, background);

        JComponent form = buildLoginForm(frame);
        form.setBounds(CARD_X, CARD_Y, CARD_W, CARD_H);
        root.add(form, Integer.valueOf(1));

        JButton closeButton = buildCloseButton(frame);
        closeButton.setBounds(FRAME_W - 44, 12, 30, 30);
        root.add(closeButton, Integer.valueOf(2));

        return root;
    }

    private static void enableWindowDrag(JFrame frame, JComponent dragSurface) {

        final Point[] dragOffset = { null };

        dragSurface.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                dragOffset[0] = e.getPoint();
            }
        });

        dragSurface.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (dragOffset[0] == null) {
                    return;
                }
                Point current = frame.getLocation();
                frame.setLocation(
                        current.x + e.getX() - dragOffset[0].x,
                        current.y + e.getY() - dragOffset[0].y
                );
            }
        });
    }

    private static JButton buildCloseButton(JFrame frame) {

        JButton close = new JButton("\u00D7");

        close.setFont(new Font("Segoe UI", Font.BOLD, 18));
        close.setForeground(Color.BLACK);
        close.setBackground(new Color(255, 255, 255, 30));
        close.setContentAreaFilled(true);
        close.setFocusPainted(false);
        close.setBorderPainted(false);
        close.setCursor(new Cursor(Cursor.HAND_CURSOR));

        close.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                close.setBackground(new Color(220, 53, 69, 220));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                close.setBackground(new Color(255, 255, 255, 30));
            }
        });

        close.addActionListener(e -> confirmAndExit(frame));

        return close;
    }

    private static void confirmAndExit(JFrame frame) {
        if (ModernDialogs.confirm(frame, "Confirm Exit",
                "Are you sure you want to exit?", "Exit", "Cancel")) {
            System.exit(0);
        }
    }

    private static JComponent buildLoginForm(JFrame frame) {

        JPanel outer = new JPanel(new GridBagLayout());
        outer.setOpaque(false);

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JLabel hello = new JLabel("Welcome Back to ApotheCare!");
        styleTitle(hello);
        content.add(hello);

        content.add(Box.createVerticalStrut(8));

        JLabel signIn = new JLabel("Login to Continue");
        styleSubtitle(signIn);
        content.add(signIn);

        content.add(Box.createVerticalStrut(34));

        LoginInputFields.PlaceholderTextField username =
                new LoginInputFields.PlaceholderTextField("Enter your username");

        styleTextField(username);

        LoginICONandFIELDS.IconTextField usernameBox =
                new LoginICONandFIELDS.IconTextField(
                        username, LoginICONandFIELDS.Icons.mail());

        usernameBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        usernameBox.setMaximumSize(new Dimension(380, 46));
        content.add(usernameBox);

        content.add(Box.createVerticalStrut(20));

        LoginInputFields.PlaceholderPasswordField password =
                new LoginInputFields.PlaceholderPasswordField("Enter your password");

        styleTextField(password);

        LoginICONandFIELDS.IconTextField passwordBox =
                new LoginICONandFIELDS.IconTextField(
                        password, LoginICONandFIELDS.Icons.lock());

        passwordBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        passwordBox.setMaximumSize(new Dimension(380, 46));
        content.add(passwordBox);

        content.add(Box.createVerticalStrut(10));

        JCheckBox showPassword = new JCheckBox("Show Password");
        showPassword.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        showPassword.setForeground(LoginUIStyle.COLORS.EXIT_TEXT);
        showPassword.setOpaque(false);
        showPassword.setFocusPainted(false);
        showPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(showPassword);

        showPassword.addActionListener(e ->
                password.setPasswordVisible(showPassword.isSelected()));

        content.add(Box.createVerticalStrut(38));

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.X_AXIS));
        buttonPanel.setOpaque(false);
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton login = createButton(
                "LOGIN", LoginUIStyle.COLORS.BLUE, Color.WHITE, true);

        JButton exit = createButton(
                "EXIT", Color.WHITE, LoginUIStyle.COLORS.EXIT_TEXT, false);

        buttonPanel.add(login);
        buttonPanel.add(Box.createHorizontalStrut(12));
        buttonPanel.add(exit);

        content.add(buttonPanel);

        content.add(Box.createVerticalStrut(16));

        JButton createStaffAccount = new JButton("Create staff account (manager approval)");
        createStaffAccount.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        createStaffAccount.setForeground(LoginUIStyle.COLORS.BLUE);
        createStaffAccount.setContentAreaFilled(false);
        createStaffAccount.setBorderPainted(false);
        createStaffAccount.setFocusPainted(false);
        createStaffAccount.setCursor(new Cursor(Cursor.HAND_CURSOR));
        createStaffAccount.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(createStaffAccount);

        createStaffAccount.addActionListener(e -> {
            frame.dispose();
            new RegisterPanelUI().setVisible(true);
        });

        login.addActionListener(e -> {

            if (username.isEmpty()) {
                showWarning(frame, "Please enter your username.");
                username.requestFocus();
                return;
            }

            if (password.isEmpty()) {
                showWarning(frame, "Please enter your password.");
                password.requestFocus();
                return;
            }


            String enteredUsername = username.getText().trim();
            String enteredPassword = new String(password.getPassword());
            boolean validLogin = LoginStaffAuthService.login(
                    enteredUsername, enteredPassword);

            if (!validLogin) {
                long lockoutSeconds = LoginStaffAuthService
                    .getLoginLockoutSeconds(enteredUsername);
                showWarning(frame, lockoutSeconds > 0
                    ? "Too many failed attempts. Try again in "
                        + lockoutSeconds + " seconds."
                    : "Invalid username or password.");
                password.requestFocus();
                return;
            }

            ModernDialogs.message(frame, "Login successful",
                    "Welcome, " + enteredUsername + ".", ModernDialogs.Kind.SUCCESS);

            frame.dispose();
            POSpharmacy.createAndShowGui(enteredUsername);
        });

        username.addActionListener(e -> password.requestFocusInWindow());
        password.addActionListener(e -> login.doClick());

        exit.addActionListener(e -> confirmAndExit(frame));

        outer.add(content, new GridBagConstraints());

        return outer;
    }

    private static void styleTitle(JLabel label) {

        label.setFont(new Font("Segoe UI", Font.BOLD, 24));
        label.setForeground(LoginUIStyle.COLORS.DARK_TEXT);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private static void styleSubtitle(JLabel label) {

        label.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        label.setForeground(new Color(120, 128, 135));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private static void styleTextField(JTextField field) {

        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setHorizontalAlignment(JTextField.LEFT);
        field.setBorder(BorderFactory.createEmptyBorder(5, 2, 5, 10));
        field.setBackground(Color.WHITE);
        field.setForeground(LoginUIStyle.COLORS.DARK_TEXT);
    }

    private static JButton createButton(
            String text, Color background, Color foreground, boolean primary) {

        JButton button = new JButton(text);

        Dimension size = new Dimension(primary ? 190 : 120, 46);
        button.setPreferredSize(size);
        button.setMinimumSize(size);
        button.setMaximumSize(size);

        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFocusPainted(false);
        button.setBorderPainted(false);

        button.putClientProperty("JButton.buttonType", "roundRect");
        button.putClientProperty("JButton.arc", 25);

        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        Color hover = background.equals(LoginUIStyle.COLORS.BLUE)
                ? new Color(10, 105, 200)
                : new Color(240, 240, 240);

        button.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(hover);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(background);
            }
        });

        return button;
    }

    private static void showWarning(JFrame frame, String message) {
        ModernDialogs.message(frame, "Login", message, ModernDialogs.Kind.WARNING);
    }
}