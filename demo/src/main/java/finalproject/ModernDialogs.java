package finalproject;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.text.JTextComponent;

 







public final class ModernDialogs {

     
    public enum Kind {
        INFO(new Color(45, 119, 190)),
        SUCCESS(new Color(34, 150, 94)),
        WARNING(new Color(224, 140, 20)),
        ERROR(new Color(204, 62, 62)),
        QUESTION(new Color(45, 119, 190)),
        DANGER(new Color(204, 62, 62)),
        NONE(new Color(45, 119, 190)); 

        final Color accent;
        Kind(Color accent) { this.accent = accent; }

        Color tint() { 
            return new Color(
                    255 - (255 - accent.getRed()) * 16 / 100,
                    255 - (255 - accent.getGreen()) * 16 / 100,
                    255 - (255 - accent.getBlue()) * 16 / 100);
        }
    }

    private static final Color BLUE = new Color(45, 119, 190);
    private static final Color TEXT_BLUE = new Color(30, 62, 96);
    private static final Color BORDER = new Color(214, 227, 240);
    private static final Color BODY_TEXT = new Color(78, 92, 108);
    private static final Color FOOTER_FILL = new Color(246, 249, 253);
    private static final Color FIELD_FILL = new Color(248, 251, 254);
    private static final int CARD_ARC = 26;
    private static final int SHADOW = 16;
    private static final int BADGE = 42;

    private ModernDialogs() {}

    

    public static void message(Component parent, String title, String message) {
        message(parent, title, message, infer(title));
    }

    public static void message(Component parent, String title, String message, Kind kind) {
        show(parent, title, messageLabel(message), new String[]{"OK"}, kind, true);
    }

    public static boolean confirm(Component parent, String title, String message,
            String yesText, String noText) {
        String yes = yesText == null ? "" : yesText.toLowerCase(Locale.ROOT);
        Kind kind = yes.contains("delete") || yes.contains("remove") ? Kind.DANGER : Kind.QUESTION;
        return confirm(parent, title, message, yesText, noText, kind);
    }

    public static boolean confirm(Component parent, String title, String message,
            String yesText, String noText, Kind kind) {
        return show(parent, title, messageLabel(message), new String[]{noText, yesText}, kind, true) == 1;
    }

    public static boolean form(Component parent, String title, JComponent body, String okText) {
        return form(parent, title, body, "Cancel", okText);
    }

    public static boolean form(Component parent, String title, JComponent body,
            String cancelText, String okText) {
        widen(body);
        String ok = okText == null ? "" : okText.toLowerCase(Locale.ROOT);
        Kind kind = ok.contains("delete") ? Kind.DANGER : Kind.NONE;
        return show(parent, title, body, new String[]{cancelText, okText}, kind, false) == 1;
    }

     
    public static void view(Component parent, String title, JComponent body, String buttonText) {
        widen(body);
        show(parent, title, body, new String[]{buttonText}, Kind.NONE, false);
    }

    public static String input(Component parent, String title, String message) {
        return input(parent, title, message, false);
    }

     
    public static String inputSecret(Component parent, String title, String message) {
        return input(parent, title, message, true);
    }

    private static String input(Component parent, String title, String message, boolean secret) {
        JTextField field = secret ? new JPasswordField() : new JTextField();
        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.add(messageLabel(message), BorderLayout.NORTH);
        body.add(new FieldBox(field), BorderLayout.CENTER);
        boolean ok = show(parent, title, body, new String[]{"Cancel", "OK"}, Kind.NONE, false) == 1;
        return ok ? field.getText() : null;
    }

    

    private static void widen(JComponent body) {
        Dimension d = body.getPreferredSize();
        body.setPreferredSize(new Dimension(Math.max(420, d.width), d.height));
    }

     
    private static Kind infer(String title) {
        String t = title == null ? "" : title.toLowerCase(Locale.ROOT);
        if (containsAny(t, "failed", "invalid", "error", "denied", "cannot", "not found")) return Kind.ERROR;
        if (containsAny(t, "no items", "empty", "required", "out of stock", "already", "select", "warning"))
            return Kind.WARNING;
        if (containsAny(t, "accepted", "applied", "loaded", "saved", "success", "complete", "added"))
            return Kind.SUCCESS;
        return Kind.INFO;
    }

    private static boolean containsAny(String text, String... needles) {
        for (String n : needles) if (text.contains(n)) return true;
        return false;
    }

    private static JLabel messageLabel(String message) {
        String safe = (message == null ? "" : message)
                .replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replaceAll("(?m)^- ", "&#8226;&nbsp; ")
                .replace("\n", "<br>");
        JLabel label = new JLabel("<html><div style='width:330px'>" + safe + "</div></html>");
        label.setFont(new Font("SansSerif", Font.PLAIN, 14));
        label.setForeground(BODY_TEXT);
        return label;
    }

    private static JTextComponent firstTextComponent(Container root) {
        for (Component c : root.getComponents()) {
            if (c instanceof JTextComponent t && t.isEditable() && t.isEnabled()) return t;
            if (c instanceof Container inner) {
                JTextComponent found = firstTextComponent(inner);
                if (found != null) return found;
            }
        }
        return null;
    }

    

     
    private static final class IconBadge extends JComponent {
        private final Kind kind;

        IconBadge(Kind kind) {
            this.kind = kind;
            setPreferredSize(new Dimension(BADGE, BADGE));
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(kind.tint());
            g2.fillOval(0, 0, BADGE, BADGE);
            g2.setColor(kind.accent);
            g2.setStroke(new BasicStroke(3.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            switch (kind) {
                case SUCCESS -> {
                    g2.drawLine(13, 22, 19, 28);
                    g2.drawLine(19, 28, 30, 15);
                }
                case ERROR -> {
                    g2.drawLine(15, 15, 27, 27);
                    g2.drawLine(27, 15, 15, 27);
                }
                case WARNING, DANGER -> {
                    g2.drawLine(21, 12, 21, 24);
                    g2.drawLine(21, 30, 21, 30);
                }
                case INFO -> {
                    g2.drawLine(21, 13, 21, 13);
                    g2.drawLine(21, 19, 21, 30);
                }
                case QUESTION -> {
                    g2.setFont(new Font("SansSerif", Font.BOLD, 24));
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString("?", (BADGE - fm.stringWidth("?")) / 2,
                            (BADGE - fm.getHeight()) / 2 + fm.getAscent());
                }
                default -> { }
            }
            g2.dispose();
        }
    }

     
    private static final class CloseButton extends JComponent {
        private boolean hover;

        CloseButton(Runnable onClose) {
            setPreferredSize(new Dimension(30, 30));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
                @Override public void mouseClicked(MouseEvent e) { onClose.run(); }
            });
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (hover) {
                g2.setColor(new Color(232, 240, 249));
                g2.fillOval(0, 0, getWidth(), getHeight());
            }
            g2.setColor(hover ? TEXT_BLUE : new Color(140, 156, 174));
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int c = getWidth() / 2, r = 5;
            g2.drawLine(c - r, c - r, c + r, c + r);
            g2.drawLine(c + r, c - r, c - r, c + r);
            g2.dispose();
        }
    }

     
    private static final class FieldBox extends JPanel {
        private boolean focused;

        FieldBox(JTextField field) {
            super(new BorderLayout());
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));
            setPreferredSize(new Dimension(320, 44));
            field.setOpaque(false);
            field.setBorder(BorderFactory.createEmptyBorder());
            field.setFont(new Font("SansSerif", Font.PLAIN, 15));
            field.setForeground(TEXT_BLUE);
            field.setCaretColor(BLUE);
            field.addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { focused = true; repaint(); }
                @Override public void focusLost(FocusEvent e) { focused = false; repaint(); }
            });
            add(field, BorderLayout.CENTER);
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g2.setColor(FIELD_FILL);
            g2.fillRoundRect(0, 0, w, h, h, h);
            g2.setColor(focused ? BLUE : BORDER);
            g2.setStroke(new BasicStroke(focused ? 2f : 1.5f));
            g2.drawRoundRect(1, 1, w - 3, h - 3, h, h);
            g2.dispose();
            super.paintComponent(g);
        }
    }

     
    private static final class RoundedButton extends JButton {
        private final boolean primary;
        private final Color base, hoverColor, pressedColor;
        private boolean hover;

        RoundedButton(String text, boolean primary, Color accent) {
            super(text);
            this.primary = primary;
            this.base = accent;
            this.hoverColor = darker(accent, 0.84f);
            this.pressedColor = darker(accent, 0.68f);
            setFont(new Font("SansSerif", Font.BOLD, 14));
            setForeground(primary ? Color.WHITE : accent);
            setContentAreaFilled(false);
            setOpaque(false);
            setFocusPainted(false);
            setBorder(BorderFactory.createEmptyBorder(10, 28, 10, 28));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
            addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { repaint(); }
                @Override public void focusLost(FocusEvent e) { repaint(); }
            });
        }

        private static Color darker(Color c, float f) {
            return new Color(Math.round(c.getRed() * f), Math.round(c.getGreen() * f), Math.round(c.getBlue() * f));
        }

        @Override public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension(Math.max(108, d.width), Math.max(42, d.height));
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight(), arc = h;
            boolean pressed = getModel().isArmed();
            if (primary) {
                g2.setColor(pressed ? pressedColor : hover ? hoverColor : base);
                g2.fillRoundRect(0, 0, w, h, arc, arc);
                if (isFocusOwner()) { 
                    g2.setColor(new Color(255, 255, 255, 190));
                    g2.setStroke(new BasicStroke(2f));
                    g2.drawRoundRect(3, 3, w - 7, h - 7, arc, arc);
                }
            } else {
                g2.setColor(pressed ? new Color(222, 235, 248) : hover ? new Color(236, 244, 252) : Color.WHITE);
                g2.fillRoundRect(0, 0, w, h, arc, arc);
                g2.setColor(isFocusOwner() ? hoverColor : new Color(base.getRed(), base.getGreen(), base.getBlue(), 190));
                g2.setStroke(new BasicStroke(isFocusOwner() ? 2.5f : 1.8f));
                g2.drawRoundRect(1, 1, w - 3, h - 3, arc, arc);
            }
            g2.dispose();
            super.paintComponent(g); 
        }
    }

     
    private static final class ShadowRoot extends JPanel {
        ShadowRoot(Component card) {
            super(new BorderLayout());
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(SHADOW - 4, SHADOW, SHADOW + 4, SHADOW));
            add(card, BorderLayout.CENTER);
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int x = SHADOW, y = SHADOW - 4, w = getWidth() - 2 * SHADOW, h = getHeight() - 2 * SHADOW;
            for (int i = SHADOW; i >= 1; i--) {
                g2.setColor(new Color(16, 48, 88, 3));
                g2.fillRoundRect(x - i, y - i + 4, w + 2 * i, h + 2 * i, CARD_ARC + 2 * i, CARD_ARC + 2 * i);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

     
    private static final class RoundedCard extends JPanel {
        private Component footer;

        RoundedCard() {
            super(new BorderLayout());
            setOpaque(false);
        }

        void setFooter(Component footer) { this.footer = footer; }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            RoundRectangle2D.Float shape = new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1,
                    CARD_ARC, CARD_ARC);
            g2.setColor(Color.WHITE);
            g2.fill(shape);
            if (footer != null) {
                Graphics2D clipped = (Graphics2D) g2.create();
                clipped.clip(shape); 
                clipped.setColor(FOOTER_FILL);
                clipped.fillRect(0, footer.getY(), getWidth(), getHeight() - footer.getY());
                clipped.setColor(BORDER);
                clipped.drawLine(0, footer.getY(), getWidth(), footer.getY());
                clipped.dispose();
            }
            g2.setColor(BORDER);
            g2.setStroke(new BasicStroke(1.5f));
            g2.draw(shape);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    

    private static int show(Component parent, String title, JComponent body, String[] buttons,
            Kind kind, boolean indentBody) {
        Window owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        if (owner == null && parent instanceof Window w) owner = w;
        JDialog dialog = new JDialog(owner, "", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        dialog.setResizable(false);
        dialog.setBackground(new Color(0, 0, 0, 0)); 

        int[] result = {-1};
        Runnable close = dialog::dispose;

        
        boolean hasBadge = kind != Kind.NONE;
        JPanel header = new JPanel(new BorderLayout(14, 0));
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(24, 28, 6, 18));
        if (hasBadge) header.add(new IconBadge(kind), BorderLayout.WEST);
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 21));
        titleLabel.setForeground(TEXT_BLUE);
        header.add(titleLabel, BorderLayout.CENTER);
        JPanel closeWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        closeWrap.setOpaque(false);
        closeWrap.add(new CloseButton(close));
        header.add(closeWrap, BorderLayout.EAST);

        
        Point[] grab = {null};
        MouseAdapter drag = new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) { grab[0] = e.getPoint(); }
            @Override public void mouseDragged(MouseEvent e) {
                if (grab[0] == null) return;
                Point p = e.getLocationOnScreen();
                dialog.setLocation(p.x - grab[0].x - header.getX() - SHADOW,
                        p.y - grab[0].y - header.getY() - (SHADOW - 4));
            }
        };
        header.addMouseListener(drag);
        header.addMouseMotionListener(drag);

        
        JPanel bodyWrap = new JPanel(new BorderLayout());
        bodyWrap.setOpaque(false);
        bodyWrap.setBorder(BorderFactory.createEmptyBorder(10, indentBody && hasBadge ? 28 + BADGE + 14 : 28,
                24, 28));
        body.setOpaque(false);
        bodyWrap.add(body, BorderLayout.CENTER);

        
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(16, 18, 18, 18));
        JButton primary = null;
        for (int i = 0; i < buttons.length; i++) {
            final int index = i;
            boolean isPrimary = i == buttons.length - 1;
            Color accent = isPrimary && kind == Kind.DANGER ? Kind.DANGER.accent : BLUE;
            JButton b = new RoundedButton(buttons[i], isPrimary, accent);
            b.addActionListener(e -> { result[0] = index; dialog.dispose(); });
            footer.add(b);
            if (isPrimary) primary = b;
        }

        RoundedCard card = new RoundedCard();
        card.add(header, BorderLayout.NORTH);
        card.add(bodyWrap, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);
        card.setFooter(footer);

        dialog.setContentPane(new ShadowRoot(card));
        dialog.getRootPane().setOpaque(false);
        dialog.getRootPane().setDefaultButton(primary);
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);

        
        JTextComponent firstField = firstTextComponent(body);
        dialog.addWindowListener(new WindowAdapter() {
            @Override public void windowOpened(WindowEvent e) {
                if (firstField != null) firstField.requestFocusInWindow();
            }
        });

        dialog.pack();
        dialog.setLocationRelativeTo(owner);

        
        Timer fade = null;
        try {
            dialog.setOpacity(0f);
            float[] alpha = {0f};
            Timer t = new Timer(14, null);
            t.addActionListener(e -> {
                alpha[0] = Math.min(1f, alpha[0] + 0.16f);
                try { dialog.setOpacity(alpha[0]); } catch (RuntimeException ignored) { t.stop(); }
                if (alpha[0] >= 1f) t.stop();
            });
            t.start();
            fade = t;
        } catch (RuntimeException unsupported) {
            
        }
        final Timer fadeTimer = fade;
        dialog.addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent e) {
                if (fadeTimer != null) fadeTimer.stop();
            }
        });

        dialog.setVisible(true);
        return result[0];
    }
}