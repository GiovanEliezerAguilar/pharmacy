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

// Revamped start screen based directly on 6.png.
public final class StartScreenUI {

    private static final int FRAME_W = 1100;
    private static final int FRAME_H = 800;

    // Exact START button region in the 1100x800 revamp artwork.
    private static final int START_X = 312;
    private static final int START_Y = 362;
    private static final int START_W = 476;
    private static final int START_H = 76;

    private StartScreenUI() {
    }

    public static JPanel createPanel() {

        KioskImagePanel panel = new KioskImagePanel("/6.png");
        panel.setBounds(0, 0, FRAME_W, FRAME_H);

        JButton startButton = createInvisibleZone(START_W, START_H, 35);
        startButton.setBounds(START_X, START_Y, START_W, START_H);

        startButton.addActionListener(event -> {
            QueueAlphaMain.cardLayout.show(QueueAlphaMain.cards, "CHOOSE");
            QueueAlphaMain.backend.startChooseTimer();
        });

        panel.add(startButton);
        return panel;
    }

    private static JButton createInvisibleZone(int width, int height, int arc) {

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
                g2.setColor(new Color(255, 255, 255, 35));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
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
