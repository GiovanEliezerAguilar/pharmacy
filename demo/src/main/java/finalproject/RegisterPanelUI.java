package finalproject;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.geom.RoundRectangle2D;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

// Provides the staff account registration form.
public class RegisterPanelUI extends JFrame {
    private static final int FRAME_W = 1000;
    private static final int FRAME_H = 600;
    private static final int FORM_X = 494;
    private static final int FORM_W = 477;
    private static final int FORM_H = 581;

    public RegisterPanelUI() {
        setTitle("ApotheCare - Create Staff Account");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setUndecorated(true);

        JLayeredPane root = new JLayeredPane();
        root.setPreferredSize(new Dimension(FRAME_W, FRAME_H));
        root.setLayout(null);

        LoginUIStyle.BackgroundPanel background =
                new LoginUIStyle.BackgroundPanel("/loginbg.png");
        background.setBounds(0, 0, FRAME_W, FRAME_H);
        root.add(background, Integer.valueOf(0));

        JPanel form = buildRegistrationForm();
        form.setBounds(FORM_X, 0, FORM_W, FORM_H);
        root.add(form, Integer.valueOf(1));

        JButton close = new JButton("\u00D7");
        close.setFont(new Font("Segoe UI", Font.BOLD, 18));
        close.setForeground(Color.BLACK);
        close.setBackground(new Color(255, 255, 255, 30));
        close.setContentAreaFilled(true);
        close.setFocusPainted(false);
        close.setBorderPainted(false);
        close.putClientProperty("JButton.buttonType", "roundRect");
        close.putClientProperty("JButton.arc", 20);
        close.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        close.setBounds(FRAME_W - 44, 12, 30, 30);
        close.addActionListener(event -> confirmAndExit());
        root.add(close, Integer.valueOf(2));

        setContentPane(root);
        pack();
        setLocationRelativeTo(null);
        setResizable(false);
        setShape(new RoundRectangle2D.Double(
                0, 0, getWidth(), getHeight(), 21, 21));
    }

    private JPanel buildRegistrationForm() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setOpaque(false);

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(24, 20, 18, 20));
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Create staff account");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(LoginUIStyle.COLORS.DARK_TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(title);

        JLabel subtitle = new JLabel("Manager approval required");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(120, 128, 135));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(Box.createVerticalStrut(5));
        content.add(subtitle);
        content.add(Box.createVerticalStrut(17));

        LoginInputFields.PlaceholderTextField fullName =
                new LoginInputFields.PlaceholderTextField("Full name");
        LoginInputFields.PlaceholderTextField username =
                new LoginInputFields.PlaceholderTextField("Choose a username");
        LoginInputFields.PlaceholderTextField managerId =
                new LoginInputFields.PlaceholderTextField("Manager ID");

        content.add(createInputRow(fullName, LoginICONandFIELDS.Icons.user()));
        content.add(Box.createVerticalStrut(9));
        content.add(createInputRow(username, LoginICONandFIELDS.Icons.mail()));
        content.add(Box.createVerticalStrut(9));
        content.add(createInputRow(managerId, LoginICONandFIELDS.Icons.badge()));

        JLabel role = new JLabel("ACCOUNT ROLE     STAFF");
        role.setFont(new Font("Segoe UI", Font.BOLD, 12));
        role.setForeground(LoginUIStyle.COLORS.BLUE);
        role.setBorder(new EmptyBorder(12, 0, 0, 0));
        role.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(role);
        content.add(Box.createVerticalStrut(13));

        JButton createAccount = createButton("CREATE ACCOUNT");
        createAccount.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(createAccount);

        JButton backToLogin = new JButton("Back to sign in");
        backToLogin.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        backToLogin.setForeground(LoginUIStyle.COLORS.BLUE);
        backToLogin.setBackground(Color.WHITE);
        backToLogin.setPreferredSize(new Dimension(190, 38));
        backToLogin.setMinimumSize(new Dimension(190, 38));
        backToLogin.setMaximumSize(new Dimension(190, 38));
        backToLogin.setBorderPainted(false);
        backToLogin.setFocusPainted(false);
        backToLogin.putClientProperty("JButton.buttonType", "roundRect");
        backToLogin.putClientProperty("JButton.arc", 25);
        backToLogin.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        backToLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(Box.createVerticalStrut(9));
        content.add(backToLogin);

        createAccount.addActionListener(event -> createAccount(fullName, username, managerId));
        backToLogin.addActionListener(event -> {
            dispose();
            LoginUI.createAndShowGui();
        });

        outer.add(content, new GridBagConstraints());
        return outer;
    }

    private JPanel createInputRow(JTextField field, Icon icon) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setHorizontalAlignment(JTextField.LEFT);
        field.setBorder(BorderFactory.createEmptyBorder(5, 2, 5, 10));
        field.setBackground(LoginUIStyle.COLORS.WHITE);
        field.setForeground(LoginUIStyle.COLORS.DARK_TEXT);

        LoginICONandFIELDS.IconTextField input =
                new LoginICONandFIELDS.IconTextField(field, icon);
        input.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.add(input);
        return row;
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);
        Dimension size = new Dimension(190, 46);
        button.setPreferredSize(size);
        button.setMinimumSize(size);
        button.setMaximumSize(size);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBackground(LoginUIStyle.COLORS.BLUE);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.putClientProperty("JButton.buttonType", "roundRect");
        button.putClientProperty("JButton.arc", 25);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void createAccount(JTextField fullName, JTextField username,
            JTextField managerId) {
        String enteredFullName = fullName.getText().trim();
        String enteredUsername = username.getText().trim();
        String enteredManagerId = managerId.getText().trim();

        if (enteredFullName.isEmpty() || enteredUsername.isEmpty()
                || enteredManagerId.isEmpty()) {
            showWarning("Complete all fields before creating the account.");
            return;
        }

        String generatedPassword = generatePassword();
        LoginStaffAuthService.RegistrationResult result =
            LoginStaffAuthService.registerStaffWithResult(enteredManagerId,
                        enteredFullName, enteredUsername, generatedPassword);
        if (result != LoginStaffAuthService.RegistrationResult.SUCCESS) {
            showRegistrationError(result);
            return;
        }

        ModernDialogs.message(this, "Account created",
                "Staff account created.\nUsername: " + enteredUsername
                        + "\nPassword: " + generatedPassword,
                ModernDialogs.Kind.SUCCESS);
        dispose();
        LoginUI.createAndShowGui();
    }

    private void showRegistrationError(LoginStaffAuthService.RegistrationResult result) {
        String message;
        switch (result) {
            case LOCKED:
                message = "Too many invalid manager IDs. Try again in "
                        + LoginStaffAuthService.getRegistrationLockoutSeconds()
                        + " seconds.";
                break;
            case INVALID_MANAGER_ID:
                message = "A valid manager ID is required to create staff accounts.";
                break;
            case INVALID_FULL_NAME:
                message = "Enter a name of 2-60 characters using letters, spaces, apostrophes, periods, or hyphens.";
                break;
            case INVALID_USERNAME:
                message = "Username must be 3-20 characters and use only letters, numbers, periods, underscores, or hyphens.";
                break;
            case INVALID_PASSWORD:
                message = "The generated password is invalid. Please try again.";
                break;
            case USERNAME_TAKEN:
                message = "That username already exists. Please choose another one.";
                break;
            default:
                return;
        }
        showWarning(message);
    }

    private void showWarning(String message) {
        ModernDialogs.message(this, "Unable to create account",
                message, ModernDialogs.Kind.WARNING);
    }

    private String generatePassword() {
        java.security.SecureRandom random = new java.security.SecureRandom();
        StringBuilder password = new StringBuilder("password");
        for (int digit = 0; digit < 3; digit++) {
            password.append(random.nextInt(10));
        }
        return password.toString();
    }

    private void confirmAndExit() {
        if (ModernDialogs.confirm(this, "Confirm Exit",
                "Are you sure you want to exit?", "Exit", "Cancel")) {
            System.exit(0);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RegisterPanelUI().setVisible(true));
    }
}