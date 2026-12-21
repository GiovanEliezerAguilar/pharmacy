package finalproject;

import java.awt.*;
import java.awt.event.*;

import javax.swing.*;


public final class KioskConfirmUI {

    private static final int FRAME_W = 1100;
    private static final int FRAME_H = 800;

    
    private static final Color BRAND_GREEN = new Color(102, 174, 131);
    private static final Color BRAND_GREEN_HOVER = new Color(80, 150, 108);

    private KioskConfirmUI() {
    }

    public static JPanel createPanel() {

        
        
        
        BackgroundPanel panel = new BackgroundPanel();
        panel.setLayout(null);
        panel.setBounds(0, 0, FRAME_W, FRAME_H);

        
        
        GlassPanel confirmCard = new GlassPanel(30);
        confirmCard.setLayout(null);
        confirmCard.setBounds((FRAME_W - 560) / 2, 190, 560, 420);

        JLabel title = new JLabel("ARE YOU SURE?");
        title.setFont(new Font("Serif", Font.BOLD, 32));
        title.setForeground(Color.WHITE);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setBounds(30, 45, 500, 50);
        confirmCard.add(title);

        JLabel serviceText = new JLabel("You selected:");
        serviceText.setFont(new Font("Serif", Font.PLAIN, 20));
        serviceText.setForeground(new Color(230, 235, 232));
        serviceText.setHorizontalAlignment(SwingConstants.CENTER);
        serviceText.setBounds(30, 120, 500, 32);
        confirmCard.add(serviceText);

        JLabel selectedLabel = new JLabel("");
        selectedLabel.setFont(new Font("Serif", Font.BOLD, 25));
        selectedLabel.setForeground(Color.WHITE);
        selectedLabel.setHorizontalAlignment(SwingConstants.CENTER);
        selectedLabel.setBounds(30, 155, 500, 36);
        confirmCard.add(selectedLabel);

        JButton yesButton = createServiceButton("YES", 170, 19);
        yesButton.setBounds(90, 290, 170, 60);
        yesButton.addActionListener(event -> {
            
            
            
            
            String ticketNumber = KioskAlphaMain.backend.createNextTicketNumber();
            KioskAlphaMain.queueNumberLabel.setText(ticketNumber);
            KioskAlphaMain.cardLayout.show(KioskAlphaMain.cards, "MENU");
        });
        confirmCard.add(yesButton);

        JButton noButton = createServiceButton("NO", 170, 19);
        noButton.setBounds(300, 290, 170, 60);
        noButton.addActionListener(event -> {
            
            KioskAlphaMain.cardLayout.show(KioskAlphaMain.cards, "CHOOSE");
            KioskAlphaMain.backend.startChooseTimer();
        });
        confirmCard.add(noButton);

        panel.add(confirmCard);

        
        panel.addHierarchyListener(event ->
                selectedLabel.setText(KioskAlphaMain.backend.getSelectedService())
        );

        return panel;
    }

    private static JButton createServiceButton(String text, int width, int fontSize) {

        JButton button = new JButton(text);
        button.setFont(new Font("Serif", Font.BOLD, fontSize));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setBackground(BRAND_GREEN);
        button.setForeground(Color.WHITE);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(BRAND_GREEN_HOVER);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(BRAND_GREEN);
            }
        });

        return button;
    }

    
    
    
    private static class BackgroundPanel extends JPanel {

        private final Image image;

        BackgroundPanel() {
            setOpaque(true);
            setBackground(Color.WHITE);
            ImageIcon icon = new ImageIcon(getClass().getResource("/erm4.png"));
            image = icon.getImage();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            int panelW = getWidth();
            int panelH = getHeight();
            int imgW = image.getWidth(this);
            int imgH = image.getHeight(this);

            if (imgW <= 0 || imgH <= 0) {
                return;
            }

            double scale = Math.min(
                    (double) panelW / imgW,
                    (double) panelH / imgH
            );

            int drawW = (int) Math.ceil(imgW * scale);
            int drawH = (int) Math.ceil(imgH * scale);
            int drawX = (panelW - drawW) / 2;
            int drawY = (panelH - drawH) / 2;

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR
            );
            g2.drawImage(image, drawX, drawY, drawW, drawH, this);
            g2.dispose();
        }
    }

    
    
    
    private static class GlassPanel extends JPanel {

        private final int cornerRadius;

        GlassPanel(int cornerRadius) {
            this.cornerRadius = cornerRadius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(new Color(20, 40, 30, 150));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius);

            g2.setColor(new Color(255, 255, 255, 60));
            g2.drawRoundRect(
                    0, 0, getWidth() - 1, getHeight() - 1, cornerRadius, cornerRadius);

            g2.dispose();
        }
    }
}