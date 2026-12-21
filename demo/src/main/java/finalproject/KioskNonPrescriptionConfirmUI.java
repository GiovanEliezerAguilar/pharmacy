package finalproject;

import java.awt.*;
import java.awt.event.*;

import javax.swing.*;








public final class KioskNonPrescriptionConfirmUI {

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

    private KioskNonPrescriptionConfirmUI() {
    }

    public static JPanel createPanel() {

        
        KioskImagePanel panel = new KioskImagePanel("/3.png");
        panel.setBounds(0, 0, FRAME_W, FRAME_H);
        panel.setLayout(null);

        
        
        JButton yesButton = createInvisibleZone(YES_W, YES_H, 20);
        yesButton.setBounds(YES_X, YES_Y, YES_W, YES_H);

        yesButton.addActionListener(event -> {

            KioskAlphaMain.backend.stopChooseTimer();
            KioskAlphaMain.queueNumberLabel.setText("");
            KioskMenuUI.showNextQueueNumber();

            
            KioskAlphaMain.cardLayout.show(
                    KioskAlphaMain.cards,
                    "MENU"
            );
        });

        panel.add(yesButton);

        
        
        JButton noButton = createInvisibleZone(NO_W, NO_H, 20);
        noButton.setBounds(NO_X, NO_Y, NO_W, NO_H);

        noButton.addActionListener(event -> {
            KioskAlphaMain.cardLayout.show(
                    KioskAlphaMain.cards,
                    "CHOOSE"
            );

            KioskAlphaMain.backend.startChooseTimer();
        });

        panel.add(noButton);

        JButton assistanceButton = KioskAssistanceUI.createButton();
        assistanceButton.addActionListener(event ->
                KioskAssistanceUI.showAssistanceRequestedDialog(panel)
        );
        panel.add(assistanceButton);

        return panel;
    }

     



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
