package finalproject;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JButton;
import javax.swing.JPanel;

// Separate confirmation screen for NON-PRESCRIPTION.
//
// IMPORTANT:
// The complete non-prescription confirmation design is already contained
// in 3.png. Therefore, this class does NOT draw another icon, OTC label,
// or replacement panel over the image. It only places invisible clickable
// zones over the YES and NO buttons.
public final class QueueNonPrescriptionConfirmUI {

    private static final int FRAME_W = 1100;
    private static final int FRAME_H = 800;

    // These coordinates match the YES and NO buttons in 3.png.
    private static final int YES_X = 345;
    private static final int YES_Y = 556;
    private static final int YES_W = 194;
    private static final int YES_H = 68;

    private static final int NO_X = 563;
    private static final int NO_Y = 556;
    private static final int NO_W = 194;
    private static final int NO_H = 68;

    private QueueNonPrescriptionConfirmUI() {
    }

    public static JPanel createPanel() {

        // SOURCE 3: use the artwork exactly as provided.
        KioskImagePanel panel = new KioskImagePanel("/3.png");
        panel.setBounds(0, 0, FRAME_W, FRAME_H);
        panel.setLayout(null);

        // YES:
        // Non-prescription is confirmed, so continue to the kiosk menu.
        JButton yesButton = createInvisibleZone(YES_W, YES_H, 20);
        yesButton.setBounds(YES_X, YES_Y, YES_W, YES_H);

        yesButton.addActionListener(event -> {

            QueueAlphaMain.backend.stopChooseTimer();

            // Reserve the queue number before entering the kiosk menu.
            String ticketNumber =
                    QueueAlphaMain.backend.createNextTicketNumber();

            QueueAlphaMain.queueNumberLabel.setText(ticketNumber);

            // ONLY non-prescription continues to the shopping/kiosk menu.
            QueueAlphaMain.cardLayout.show(
                    QueueAlphaMain.cards,
                    "MENU"
            );
        });

        panel.add(yesButton);

        // NO:
        // Return to the service selection screen.
        JButton noButton = createInvisibleZone(NO_W, NO_H, 20);
        noButton.setBounds(NO_X, NO_Y, NO_W, NO_H);

        noButton.addActionListener(event -> {
            QueueAlphaMain.cardLayout.show(
                    QueueAlphaMain.cards,
                    "CHOOSE"
            );

            QueueAlphaMain.backend.startChooseTimer();
        });

        panel.add(noButton);

        return panel;
    }

    /**
     * Transparent clickable area placed over the artwork.
     * The actual YES/NO graphics come from 3.png.
     */
    private static JButton createInvisibleZone(
            int width,
            int height,
            int arc) {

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

                if (!hovering) {
                    return;
                }

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                // Very subtle hover feedback.
                g2.setColor(new Color(255, 255, 255, 45));

                g2.fillRoundRect(
                        0,
                        0,
                        getWidth(),
                        getHeight(),
                        arc,
                        arc
                );

                g2.dispose();
            }
        };

        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setOpaque(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }
}
