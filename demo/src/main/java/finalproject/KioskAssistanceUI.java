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

final class KioskAssistanceUI {

    private static final int ASSISTANCE_X = 245;
    private static final int ASSISTANCE_Y = 683;
    private static final int ASSISTANCE_W = 623;
    private static final int ASSISTANCE_H = 67;

    private KioskAssistanceUI() {
    }

    static JButton createButton() {
        JButton button = new JButton() {
            private boolean hovering;

            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent event) {
                        hovering = true;
                        repaint();
                    }

                    @Override
                    public void mouseExited(MouseEvent event) {
                        hovering = false;
                        repaint();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics graphics) {
                if (!hovering) {
                    return;
                }

                Graphics2D graphics2D = (Graphics2D) graphics.create();
                graphics2D.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );
                graphics2D.setColor(new Color(255, 255, 255, 45));
                graphics2D.fillRoundRect(
                        0, 0, getWidth(), getHeight(), 60, 60
                );
                graphics2D.dispose();
            }
        };

        button.setBounds(
                ASSISTANCE_X, ASSISTANCE_Y, ASSISTANCE_W, ASSISTANCE_H
        );
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setOpaque(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.getAccessibleContext().setAccessibleName("Ask for assistance");
        button.getAccessibleContext().setAccessibleDescription(
                "Request help from a staff member"
        );
        return button;
    }

    static void showAssistanceRequestedDialog(JPanel parent) {
        JOptionPane.showMessageDialog(
                parent,
                "A staff member has been notified.\n\nPlease wait for assistance.",
                "ASSISTANCE REQUESTED",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}
