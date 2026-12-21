package finalproject;

import java.awt.*;

import javax.swing.JPanel;

public class RoundedPanel extends JPanel {

    private final int radius;

    public RoundedPanel(int radius) {
        this.radius = radius;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D graphics2D = (Graphics2D) graphics.create();
        graphics2D.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        graphics2D.setColor(new Color(0, 0, 0, 45));
        graphics2D.fillRoundRect(
                8,
                8,
                getWidth() - 8,
                getHeight() - 8,
                radius,
                radius
        );

        graphics2D.setColor(getBackground());
        graphics2D.fillRoundRect(
                0,
                0,
                getWidth() - 12,
                getHeight() - 12,
                radius,
                radius
        );

        graphics2D.dispose();
        super.paintComponent(graphics);
    }
}
