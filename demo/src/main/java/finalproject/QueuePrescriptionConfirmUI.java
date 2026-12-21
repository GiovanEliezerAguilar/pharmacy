package finalproject;

import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JButton;
import javax.swing.JPanel;

// Separate confirmation screen for PRESCRIPTION.
// Uses the prescription confirmation artwork supplied in 2.png.
public final class QueuePrescriptionConfirmUI {

    private static final int FRAME_W = 1100;
    private static final int FRAME_H = 800;

    private static final int YES_X = 345;
    private static final int YES_Y = 556;
    private static final int YES_W = 194;
    private static final int YES_H = 68;

    private static final int NO_X = 563;
    private static final int NO_Y = 556;
    private static final int NO_W = 194;
    private static final int NO_H = 68;

    private QueuePrescriptionConfirmUI() {
    }

    public static JPanel createPanel() {

        KioskImagePanel panel = new KioskImagePanel("/2.png");
        panel.setBounds(0, 0, FRAME_W, FRAME_H);

        JButton yesButton = createInvisibleZone(YES_W, YES_H, 20);
        yesButton.setBounds(YES_X, YES_Y, YES_W, YES_H);

        yesButton.addActionListener(event -> {
            String ticketNumber =
                    QueueAlphaMain.backend.createNextTicketNumber();

            QueueAlphaMain.queueNumberLabel.setText(ticketNumber);

            // PRESCRIPTION DOES NOT GO TO THE SHOPPING MENU.
            QueueAlphaMain.cardLayout.show(
                    QueueAlphaMain.cards, "QUEUE"
            );

            QueueAlphaMain.backend.startQueueTimer();
        });

        panel.add(yesButton);

        JButton noButton = createInvisibleZone(NO_W, NO_H, 20);
        noButton.setBounds(NO_X, NO_Y, NO_W, NO_H);

        noButton.addActionListener(event -> {
            QueueAlphaMain.cardLayout.show(
                    QueueAlphaMain.cards, "CHOOSE"
            );
            QueueAlphaMain.backend.startChooseTimer();
        });

        panel.add(noButton);

        return panel;
    }

    private static JButton createInvisibleZone(
            int width, int height, int arc) {

        JButton button = new JButton() {
            private boolean hovering;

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
                g2.setColor(new java.awt.Color(255, 255, 255, 45));
                g2.fillRoundRect(
                        0, 0, getWidth(), getHeight(), arc, arc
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
