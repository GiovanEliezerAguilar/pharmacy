package finalproject;

import java.awt.*;

import javax.swing.*;

public class LoginUIStyle {

        

    public static class COLORS {

        public static final Color BLUE =
                new Color(
                        20,
                        123,
                        225
                );

        public static final Color DARK_TEXT =
                new Color(
                        55,
                        55,
                        55
                );

        public static final Color PLACEHOLDER =
                new Color(
                        175,
                        175,
                        175
                );

        public static final Color BORDER =
                new Color(
                        210,
                        210,
                        210
                );

        public static final Color ICON =
                new Color(
                        175,
                        175,
                        175
                );

        public static final Color EXIT_TEXT =
                new Color(
                        90,
                        90,
                        90
                );

        public static final Color WHITE =
                Color.WHITE;

        private COLORS() {
        }
    }


    public static class BackgroundPanel
            extends JPanel {

        private final Image backgroundImage;

        public BackgroundPanel(
                String imagePath
        ) {

            ImageIcon icon =
                    new ImageIcon(
                            LoginUIStyle.class.getResource(
                                    imagePath
                            )
                    );

            backgroundImage =
                    icon.getImage();

            setOpaque(false);
        }

        @Override
        protected void paintComponent(
                Graphics g
        ) {

            super.paintComponent(g);

            Graphics2D g2 =
                    (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR
            );

            int panelWidth =
                    getWidth();

            int panelHeight =
                    getHeight();

            int imageWidth =
                    backgroundImage.getWidth(this);

            int imageHeight =
                    backgroundImage.getHeight(this);

            double scale =
                    Math.max(
                            (double) panelWidth
                                    / imageWidth,

                            (double) panelHeight
                                    / imageHeight
                    );

            int width =
                    (int) (
                            imageWidth * scale
                    );

            int height =
                    (int) (
                            imageHeight * scale
                    );

            int x =
                    (panelWidth - width) / 2;

            int y =
                    (panelHeight - height) / 2;

            g2.drawImage(
                    backgroundImage,
                    x,
                    y,
                    width,
                    height,
                    this
            );

            g2.dispose();
        }
    }

    private LoginUIStyle() {
    }
}