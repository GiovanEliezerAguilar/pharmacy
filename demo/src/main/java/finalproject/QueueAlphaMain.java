package finalproject;

import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;

// Main window and navigation controller for the ApoTheCare kiosk.
public class QueueAlphaMain {

    private static final int FRAME_W = 1100;
    private static final int FRAME_H = 800;
    private static final int CORNER_RADIUS = 30;

    // ApoTheCare colors used by the non-image screens/components.
    static final Color BACKGROUND = new Color(239, 249, 246);
    static final Color DARK_BLUE = new Color(0, 153, 215);
    static final Color TEXT_BLUE = new Color(55, 77, 115);
    static final Color GREEN = new Color(120, 190, 50);
    static final Color GOLD = new Color(120, 190, 50);

    static CardLayout cardLayout;
    static JPanel cards;
    static QueueBackend backend;
    static JLabel queueNumberLabel;

    public static void main(String[] args) {
        ApplicationLauncher.launchAll();
    }

    public static void createAndShowGui() {

        JFrame mainWindow = new JFrame("ApoTheCare Queue Kiosk");
        mainWindow.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainWindow.setUndecorated(true);
        mainWindow.setResizable(false);

        cardLayout = new CardLayout();
        cards = new JPanel(cardLayout);

        backend = new QueueBackend(
                () -> cardLayout.show(cards, "START")
        );

        // FLOW:
        // START -> CHOOSE
        // PRESCRIPTION -> PRESCRIPTION_CONFIRM -> QUEUE
        // NON-PRESCRIPTION -> NONPRESCRIPTION_CONFIRM -> MENU -> QUEUE
        cards.add(StartScreenUI.createPanel(), "START");
        cards.add(QueueServiceSelectionUI.createPanel(), "CHOOSE");
        cards.add(QueuePrescriptionConfirmUI.createPanel(), "PRESCRIPTION_CONFIRM");
        cards.add(QueueNonPrescriptionConfirmUI.createPanel(), "NONPRESCRIPTION_CONFIRM");
        cards.add(KioskMenuUI.createPanel(), "MENU");
        cards.add(QueueTicketUI.createPanel(), "QUEUE");

        JLayeredPane root = buildRootLayeredPane(mainWindow);
        root.setPreferredSize(new Dimension(FRAME_W, FRAME_H));

        mainWindow.setContentPane(root);
        mainWindow.pack();
        mainWindow.setLocationRelativeTo(null);

        mainWindow.setShape(new RoundRectangle2D.Double(
                -2, -2,
                2 + mainWindow.getWidth(),
                2 + mainWindow.getHeight(),
                CORNER_RADIUS,
                CORNER_RADIUS
        ));

        cardLayout.show(cards, "START");
        mainWindow.setVisible(true);
    }

    private static JLayeredPane buildRootLayeredPane(JFrame frame) {

        JLayeredPane root = new JLayeredPane();
        root.setLayout(null);

        cards.setBounds(0, 0, FRAME_W, FRAME_H);
        root.add(cards, Integer.valueOf(0));

        // Keep the window draggable without covering the clickable
        // Need Help / menu controls on the right.
        JPanel dragStrip = new JPanel();
        dragStrip.setOpaque(false);
        dragStrip.setBounds(0, 0, 720, 65);
        enableWindowDrag(frame, dragStrip);
        root.add(dragStrip, Integer.valueOf(1));

        return root;
    }

    private static void enableWindowDrag(JFrame frame, JPanel dragSurface) {

        final Point[] dragOffset = { null };

        dragSurface.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                dragOffset[0] = e.getPoint();
            }
        });

        dragSurface.addMouseMotionListener(new MouseMotionAdapter() {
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

    // Kept for compatibility with any older screen that still calls it.
    static void addHeader(JPanel panel) {
        JPanel header = new JPanel(null);
        header.setBackground(DARK_BLUE);
        header.setBounds(0, 0, FRAME_W, 65);

        JLabel logo = new JLabel("ApoTheCare");
        logo.setFont(new Font("SansSerif", Font.BOLD, 25));
        logo.setForeground(Color.WHITE);
        logo.setBounds(40, 15, 220, 35);

        header.add(logo);
        panel.add(header);
    }
}
