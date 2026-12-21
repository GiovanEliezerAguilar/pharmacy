package finalproject;

import java.awt.*;

import javax.swing.*;

public class LoginICONandFIELDS {


    public static class IconTextField
            extends JPanel {

        public IconTextField(
                JTextField field,
                Icon icon
        ) {

            setLayout(
                    new BorderLayout()
            );

            setBackground(
                    LoginUIStyle.COLORS.WHITE
            );

            Dimension size =
                    new Dimension(
                            290,
                            48
                    );

            setPreferredSize(size);
            setMinimumSize(size);
            setMaximumSize(size);

            setBorder(
                    new LoginUIComponents.RoundedBorder(
                            LoginUIStyle.COLORS.BORDER,
                            25
                    )
            );

            JLabel iconLabel =
                    new JLabel(icon);

            iconLabel.setPreferredSize(
                    new Dimension(
                            38,
                            48
                    )
            );

            iconLabel.setHorizontalAlignment(
                    SwingConstants.CENTER
            );

            add(
                    iconLabel,
                    BorderLayout.WEST
            );

            add(
                    field,
                    BorderLayout.CENTER
            );
        }
    }


    public static class Icons {

        public static Icon mail() {
            return new MailIcon();
        }

        public static Icon lock() {
            return new LockIcon();
        }

                public static Icon user() {
                        return new UserIcon();
                }

                public static Icon badge() {
                        return new BadgeIcon();
                }


        private static class MailIcon
                implements Icon {

            @Override
            public int getIconWidth() {
                return 20;
            }

            @Override
            public int getIconHeight() {
                return 20;
            }

            @Override
            public void paintIcon(
                    Component component,
                    Graphics g,
                    int x,
                    int y
            ) {

                Graphics2D g2 =
                        (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(
                        LoginUIStyle.COLORS.ICON
                );

                g2.setStroke(
                        new BasicStroke(1.5f)
                );

                g2.drawRoundRect(
                        x + 1,
                        y + 4,
                        18,
                        13,
                        2,
                        2
                );

                g2.drawLine(
                        x + 2,
                        y + 5,
                        x + 10,
                        y + 11
                );

                g2.drawLine(
                        x + 10,
                        y + 11,
                        x + 18,
                        y + 5
                );

                g2.dispose();
            }
        }


        private static class LockIcon
                implements Icon {

            @Override
            public int getIconWidth() {
                return 20;
            }

            @Override
            public int getIconHeight() {
                return 20;
            }

            @Override
            public void paintIcon(
                    Component component,
                    Graphics g,
                    int x,
                    int y
            ) {

                Graphics2D g2 =
                        (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(
                        LoginUIStyle.COLORS.ICON
                );

                g2.fillRoundRect(
                        x + 3,
                        y + 9,
                        14,
                        10,
                        2,
                        2
                );

                g2.setStroke(
                        new BasicStroke(2)
                );

                g2.drawArc(
                        x + 6,
                        y + 3,
                        8,
                        11,
                        0,
                        180
                );

                g2.setColor(
                        Color.WHITE
                );

                g2.fillOval(
                        x + 9,
                        y + 12,
                        3,
                        3
                );

                g2.dispose();
            }
        }

                private static class UserIcon implements Icon {
                        @Override
                        public int getIconWidth() {
                                return 20;
                        }

                        @Override
                        public int getIconHeight() {
                                return 20;
                        }

                        @Override
                        public void paintIcon(Component component, Graphics g, int x, int y) {
                                Graphics2D g2 = (Graphics2D) g.create();
                                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                                RenderingHints.VALUE_ANTIALIAS_ON);
                                g2.setColor(LoginUIStyle.COLORS.ICON);
                                g2.setStroke(new BasicStroke(1.5f));
                                g2.drawOval(x + 7, y + 2, 7, 7);
                                g2.drawArc(x + 3, y + 10, 15, 10, 0, 180);
                                g2.dispose();
                        }
                }

                private static class BadgeIcon implements Icon {
                        @Override
                        public int getIconWidth() {
                                return 20;
                        }

                        @Override
                        public int getIconHeight() {
                                return 20;
                        }

                        @Override
                        public void paintIcon(Component component, Graphics g, int x, int y) {
                                Graphics2D g2 = (Graphics2D) g.create();
                                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                                RenderingHints.VALUE_ANTIALIAS_ON);
                                g2.setColor(LoginUIStyle.COLORS.ICON);
                                g2.setStroke(new BasicStroke(1.5f));
                                g2.drawRoundRect(x + 2, y + 4, 16, 12, 3, 3);
                                g2.drawOval(x + 4, y + 7, 4, 4);
                                g2.drawLine(x + 11, y + 8, x + 16, y + 8);
                                g2.drawLine(x + 11, y + 12, x + 16, y + 12);
                                g2.dispose();
                        }
                }
    }

    private LoginICONandFIELDS() {
    }
}
