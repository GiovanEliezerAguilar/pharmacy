package finalproject;

import java.awt.*;
import java.awt.event.*;

import javax.swing.*;







public final class KioskServiceSelectionUI {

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

    private KioskServiceSelectionUI() {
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
            KioskAlphaMain.backend.stopChooseTimer();
            KioskAlphaMain.backend.setSelectedService("PRESCRIPTION");

            KioskAlphaMain.cardLayout.show(
                    KioskAlphaMain.cards,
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
            KioskAlphaMain.backend.stopChooseTimer();
            KioskAlphaMain.backend.setSelectedService("NON-PRESCRIPTION");

            KioskAlphaMain.cardLayout.show(
                    KioskAlphaMain.cards,
                    "NONPRESCRIPTION_CONFIRM"
            );
        });

        panel.add(nonPrescriptionButton);

        JButton assistanceButton = KioskAssistanceUI.createButton();

        assistanceButton.addActionListener(event -> {
            KioskAlphaMain.backend.stopChooseTimer();
            try {
                KioskAssistanceUI.showAssistanceRequestedDialog(panel);
            } finally {
                KioskAlphaMain.backend.startChooseTimer();
            }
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
