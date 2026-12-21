package finalproject;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

// Builds the screen that confirms the selected service.
public final class QueueConfirmUI {

    private static final int FRAME_W = 1100;
    private static final int FRAME_H = 800;

    // Same brand green as QueueServiceSelectionUI, sampled from the photo's stripe.
    private static final Color BRAND_GREEN = new Color(102, 174, 131);
    private static final Color BRAND_GREEN_HOVER = new Color(80, 150, 108);

    private QueueConfirmUI() {
    }

    public static JPanel createPanel() {

        // The background photo already includes the ApotheCare logo, so no
        // header is added here (same reasoning as QueueServiceSelectionUI —
        // avoids showing the wordmark twice).
        BackgroundPanel panel = new BackgroundPanel();
        panel.setLayout(null);
        panel.setBounds(0, 0, FRAME_W, FRAME_H);

        // Glass card floating on the photo, same treatment as the service
        // selection cards, instead of a flat white box.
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
            // Create a ticket now so it's ready to show once they check out,
            // then take them to the shopping menu instead of the ticket
            // screen directly — KioskMenuUI's own Confirm button is what
            // moves them on to "QUEUE" once their order is finalized.
            String ticketNumber = QueueAlphaMain.backend.createNextTicketNumber();
            QueueAlphaMain.queueNumberLabel.setText(ticketNumber);
            QueueAlphaMain.cardLayout.show(QueueAlphaMain.cards, "MENU");
        });
        confirmCard.add(yesButton);

        JButton noButton = createServiceButton("NO", 170, 19);
        noButton.setBounds(300, 290, 170, 60);
        noButton.addActionListener(event -> {
            // Cancel confirmation and return to service selection.
            QueueAlphaMain.cardLayout.show(QueueAlphaMain.cards, "CHOOSE");
            QueueAlphaMain.backend.startChooseTimer();
        });
        confirmCard.add(noButton);

        panel.add(confirmCard);

        // Keep the confirmation text synchronized with the selected service.
        panel.addHierarchyListener(event ->
                selectedLabel.setText(QueueAlphaMain.backend.getSelectedService())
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

    // Paints the background photo scaled to fit the panel with nothing
    // cropped off. Identical to QueueServiceSelectionUI's version so both
    // screens load and scale the same photo the same way.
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

    // A rounded, semi-transparent dark panel that content sits on top of,
    // so text and buttons stay readable against any part of the photo.
    // Identical to QueueServiceSelectionUI's version for a consistent look.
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