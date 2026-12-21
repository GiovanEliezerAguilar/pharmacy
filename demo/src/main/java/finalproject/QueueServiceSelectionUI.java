package finalproject;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

// Revamped service-selection screen based directly on 1.png.
//
// Important flow change:
// - Prescription -> its own confirmation screen.
// - Non-prescription -> its own confirmation screen.
// - The shopping kiosk menu is NEVER opened for prescription.
public final class QueueServiceSelectionUI {

    private static final int FRAME_W = 1100;
    private static final int FRAME_H = 800;

    private static final int PRESCRIPTION_X = 80;
    private static final int PRESCRIPTION_Y = 269;
    private static final int PRESCRIPTION_W = 450;
    private static final int PRESCRIPTION_H = 371;

    private static final int NON_PRESCRIPTION_X = 570;
    private static final int NON_PRESCRIPTION_Y = 269;
    private static final int NON_PRESCRIPTION_W = 450;
    private static final int NON_PRESCRIPTION_H = 371;

    private static final int ASSISTANCE_X = 245;
    private static final int ASSISTANCE_Y = 683;
    private static final int ASSISTANCE_W = 623;
    private static final int ASSISTANCE_H = 67;

    private QueueServiceSelectionUI() {
    }

    public static JPanel createPanel() {

        KioskImagePanel panel = new KioskImagePanel("/1.png");
        panel.setBounds(0, 0, FRAME_W, FRAME_H);

        JButton prescriptionButton = createInvisibleZone(
                PRESCRIPTION_W, PRESCRIPTION_H, 25
        );
        prescriptionButton.setBounds(
                PRESCRIPTION_X, PRESCRIPTION_Y,
                PRESCRIPTION_W, PRESCRIPTION_H
        );

        prescriptionButton.addActionListener(event -> {
            QueueAlphaMain.backend.stopChooseTimer();
            QueueAlphaMain.backend.setSelectedService("PRESCRIPTION");

            QueueAlphaMain.cardLayout.show(
                    QueueAlphaMain.cards,
                    "PRESCRIPTION_CONFIRM"
            );
        });

        panel.add(prescriptionButton);

        JButton nonPrescriptionButton = createInvisibleZone(
                NON_PRESCRIPTION_W, NON_PRESCRIPTION_H, 25
        );
        nonPrescriptionButton.setBounds(
                NON_PRESCRIPTION_X, NON_PRESCRIPTION_Y,
                NON_PRESCRIPTION_W, NON_PRESCRIPTION_H
        );

        nonPrescriptionButton.addActionListener(event -> {
            QueueAlphaMain.backend.stopChooseTimer();
            QueueAlphaMain.backend.setSelectedService("NON-PRESCRIPTION");

            QueueAlphaMain.cardLayout.show(
                    QueueAlphaMain.cards,
                    "NONPRESCRIPTION_CONFIRM"
            );
        });

        panel.add(nonPrescriptionButton);

        JButton assistanceButton = createInvisibleZone(
                ASSISTANCE_W, ASSISTANCE_H, 60
        );
        assistanceButton.setBounds(
                ASSISTANCE_X, ASSISTANCE_Y,
                ASSISTANCE_W, ASSISTANCE_H
        );

        assistanceButton.addActionListener(event -> {
            QueueAlphaMain.backend.stopChooseTimer();

            JOptionPane.showMessageDialog(
                    panel,
                    "A staff member has been notified.\n\nPlease wait for assistance.",
                    "ASSISTANCE REQUESTED",
                    JOptionPane.INFORMATION_MESSAGE
            );

            QueueAlphaMain.backend.startChooseTimer();
        });

        panel.add(assistanceButton);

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
                g2.setColor(new Color(255, 255, 255, 45));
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
