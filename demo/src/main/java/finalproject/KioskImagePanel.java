package finalproject;

import java.awt.*;

import javax.swing.*;

 



final class KioskImagePanel extends JPanel {

    private final Image image;

    KioskImagePanel(String resourceName) {
        setOpaque(true);
        setBackground(Color.WHITE);

        java.net.URL url = getClass().getResource(resourceName);
        if (url == null) {
            throw new IllegalStateException(
                    resourceName + " was not found in src/main/resources."
            );
        }

        image = new ImageIcon(url).getImage();
        setLayout(null);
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

        int drawW = (int) Math.round(imgW * scale);
        int drawH = (int) Math.round(imgH * scale);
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
