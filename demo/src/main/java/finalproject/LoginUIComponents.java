package finalproject;

import java.awt.*;

import javax.swing.JPanel;
import javax.swing.border.AbstractBorder;

public class LoginUIComponents {

    

    public static class RoundedPanel
            extends JPanel {

        private final Color color;
        private final int arc;

        public RoundedPanel(
                Color color,
                int arc
        ) {

            this.color = color;
            this.arc = arc;

            setOpaque(false);
        }

        @Override
        protected void paintComponent(
                Graphics g
        ) {

            Graphics2D g2 =
                    (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(color);

            g2.fillRoundRect(
                    0,
                    0,
                    getWidth(),
                    getHeight(),
                    arc,
                    arc
            );

            g2.dispose();

            super.paintComponent(g);
        }
    }


    public static class RoundedBorder
            extends AbstractBorder {

        private final Color color;
        private final int arc;

        public RoundedBorder(
                Color color,
                int arc
        ) {

            this.color = color;
            this.arc = arc;
        }

        @Override
        public Insets getBorderInsets(
                Component component
        ) {

            return new Insets(
                    1,
                    1,
                    1,
                    1
            );
        }

        @Override
        public void paintBorder(
                Component component,
                Graphics graphics,
                int x,
                int y,
                int width,
                int height
        ) {

            Graphics2D g2 =
                    (Graphics2D) graphics.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(color);

            g2.drawRoundRect(
                    x,
                    y,
                    width - 1,
                    height - 1,
                    arc,
                    arc
            );

            g2.dispose();
        }
    }

    private LoginUIComponents() {
    }
}