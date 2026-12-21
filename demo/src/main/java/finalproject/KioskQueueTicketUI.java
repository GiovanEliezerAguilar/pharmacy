package finalproject;

import java.awt.*;
import java.awt.event.*;

import javax.swing.*;


public final class KioskQueueTicketUI {

    private static final int FRAME_W = 1100;
    private static final int FRAME_H = 800;

    
    private static final int QUEUE_X = 298;
    private static final int QUEUE_Y = 368;
    private static final int QUEUE_W = 500;
    private static final int QUEUE_H = 108;

    
    private static final int NEW_X = 316;
    private static final int NEW_Y = 547;
    private static final int NEW_W = 477;
    private static final int NEW_H = 76;

    private KioskQueueTicketUI() {
    }

    public static JPanel createPanel() {

        KioskImagePanel panel = new KioskImagePanel("/4.png");
        panel.setBounds(0, 0, FRAME_W, FRAME_H);

        KioskAlphaMain.queueNumberLabel = new JLabel(
            "---",
                SwingConstants.CENTER
        );
        KioskAlphaMain.queueNumberLabel.setFont(
                new Font("SansSerif", Font.BOLD, 54)
        );
        KioskAlphaMain.queueNumberLabel.setForeground(
                new Color(20, 125, 220)
        );
        KioskAlphaMain.queueNumberLabel.setBounds(
                QUEUE_X, QUEUE_Y, QUEUE_W, QUEUE_H
        );
        panel.add(KioskAlphaMain.queueNumberLabel);

        JButton newTransactionButton = createInvisibleZone(
                NEW_W, NEW_H, 45
        );
        newTransactionButton.setBounds(
                NEW_X, NEW_Y, NEW_W, NEW_H
        );

        newTransactionButton.addActionListener(event -> {
            KioskAlphaMain.backend.stopQueueTimer();

            KioskAlphaMain.cardLayout.show(
                    KioskAlphaMain.cards, "CHOOSE"
            );

            KioskAlphaMain.backend.startChooseTimer();
        });

        panel.add(newTransactionButton);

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
