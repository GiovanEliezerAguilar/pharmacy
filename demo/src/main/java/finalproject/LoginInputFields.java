package finalproject;

import java.awt.*;
import java.awt.event.*;

import javax.swing.*;
import javax.swing.text.*;

public class LoginInputFields {

        
        private static final int MAX_INPUT_LENGTH = 30;

        private static void limitInputLength(JTextField field) {
                ((AbstractDocument) field.getDocument()).setDocumentFilter(new DocumentFilter() {
                        @Override
                        public void insertString(FilterBypass filterBypass, int offset,
                                        String text, AttributeSet attributes) throws BadLocationException {
                                if (text == null) {
                                        return;
                                }
                                int currentLength = filterBypass.getDocument().getLength();
                                int remaining = MAX_INPUT_LENGTH - currentLength;
                                
                                if (remaining <= 0) {
                                        Toolkit.getDefaultToolkit().beep();
                                        showLimitWarning(field);
                                        return;
                                }
                                
                                if (text.length() > remaining) {
                                        Toolkit.getDefaultToolkit().beep();
                                        showLimitWarning(field);
                                        super.insertString(filterBypass, offset, text.substring(0, remaining), attributes);
                                } else {
                                        super.insertString(filterBypass, offset, text, attributes);
                                }
                        }

                        @Override
                        public void replace(FilterBypass filterBypass, int offset, int length,
                                        String text, AttributeSet attributes) throws BadLocationException {
                                if (text == null) {
                                        text = "";
                                }
                                int currentLength = filterBypass.getDocument().getLength();
                                int remaining = MAX_INPUT_LENGTH - (currentLength - length);
                                
                                if (remaining <= 0 && text.length() > 0) {
                                        Toolkit.getDefaultToolkit().beep();
                                        showLimitWarning(field);
                                        return;
                                }
                                
                                if (text.length() > remaining) {
                                        Toolkit.getDefaultToolkit().beep();
                                        showLimitWarning(field);
                                        super.replace(filterBypass, offset, length, text.substring(0, Math.max(remaining, 0)), attributes);
                                } else {
                                        super.replace(filterBypass, offset, length, text, attributes);
                                }
                        }
                });
        }

        private static void showLimitWarning(JTextField field) {
                Window window = SwingUtilities.getWindowAncestor(field);
                if (window instanceof JFrame) {
                        
                        field.setToolTipText("Maximum limit of " + MAX_INPUT_LENGTH + " characters reached.");
                }
        }



    public static class PlaceholderTextField
            extends JTextField {

        private final String placeholder;
        private boolean showingPlaceholder = true;

        public PlaceholderTextField(
                String placeholder
        ) {

            this.placeholder = placeholder;
                        limitInputLength(this);

            setFont(
                    new Font(
                            "Arial",
                            Font.PLAIN,
                            14
                    )
            );

            setForeground(
                    LoginUIStyle.COLORS.DARK_TEXT
            );

            setBackground(
                    LoginUIStyle.COLORS.WHITE
            );

            setBorder(
                    BorderFactory.createEmptyBorder(
                            5,
                            2,
                            5,
                            10
                    )
            );

            setHorizontalAlignment(
                    JTextField.LEFT
            );

            setText("");

            addFocusListener(
                    new FocusAdapter() {

                        @Override
                        public void focusGained(
                                FocusEvent e
                        ) {

                            if (showingPlaceholder) {

                                showingPlaceholder = false;

                                setForeground(
                                        LoginUIStyle.COLORS.DARK_TEXT
                                );

                                repaint();
                            }
                        }

                        @Override
                        public void focusLost(
                                FocusEvent e
                        ) {

                            if (getText().isEmpty()) {

                                showingPlaceholder = true;

                                repaint();
                            }
                        }
                    }
            );
        }

        @Override
        protected void paintComponent(
                Graphics g
        ) {

            super.paintComponent(g);

            if (showingPlaceholder
                    && getText().isEmpty()) {

                Graphics2D g2 =
                        (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setFont(
                        new Font(
                                "Arial",
                                Font.PLAIN,
                                14
                        )
                );

                g2.setColor(
                        LoginUIStyle.COLORS.PLACEHOLDER
                );

                FontMetrics fm =
                        g2.getFontMetrics();

                int x = 2;

                int y =
                        (getHeight()
                                - fm.getHeight()) / 2
                                + fm.getAscent();

                g2.drawString(
                        placeholder,
                        x,
                        y
                );

                g2.dispose();
            }
        }

        public boolean isEmpty() {

            return getText().isEmpty();
        }
    }




public static class PlaceholderPasswordField
        extends JPasswordField {

    private final String placeholder;

    private boolean showingPlaceholder = true;

    private boolean passwordVisible = false;


    public PlaceholderPasswordField(
            String placeholder
    ) {

        this.placeholder = placeholder;
                limitInputLength(this);


        setFont(
                new Font(
                        "Arial",
                        Font.PLAIN,
                        14
                )
        );


        setBackground(
                LoginUIStyle.COLORS.WHITE
        );


        setForeground(
                LoginUIStyle.COLORS.DARK_TEXT
        );


        setHorizontalAlignment(
                JTextField.LEFT
        );


        setBorder(
                BorderFactory.createEmptyBorder(
                        5,
                        2,
                        5,
                        10
                )
        );


        setText("");


        setEchoChar((char) 0);



        addFocusListener(
                new FocusAdapter() {

                    @Override
                    public void focusGained(
                            FocusEvent e
                    ) {

                        if (showingPlaceholder) {

                            showingPlaceholder = false;

                            setForeground(
                                    LoginUIStyle.COLORS.DARK_TEXT
                            );

                            if (!passwordVisible) {

                                setEchoChar('\u2022');

                            } else {

                                setEchoChar((char) 0);
                            }

                            repaint();
                        }
                    }


                    @Override
                    public void focusLost(
                            FocusEvent e
                    ) {

                        if (getPassword().length == 0) {

                            showingPlaceholder = true;

                            setEchoChar((char) 0);

                            repaint();
                        }
                    }
                }
        );
    }




    public void setPasswordVisible(
            boolean visible
    ) {

        passwordVisible = visible;


        if (getPassword().length == 0) {

            setEchoChar((char) 0);

            return;
        }


        if (passwordVisible) {

            setEchoChar((char) 0);

        } else {

            setEchoChar('\u2022');
        }
    }




    public boolean isPasswordVisible() {

        return passwordVisible;
    }




    @Override
    protected void paintComponent(
            Graphics g
    ) {

        super.paintComponent(g);



        if (showingPlaceholder
                && getPassword().length == 0) {

            Graphics2D g2 =
                    (Graphics2D) g.create();


            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );


            g2.setFont(
                    new Font(
                            "Arial",
                            Font.PLAIN,
                            14
                    )
            );


            g2.setColor(
                    LoginUIStyle.COLORS.PLACEHOLDER
            );


            FontMetrics fm =
                    g2.getFontMetrics();


            int x = 2;


            int y =
                    (getHeight()
                            - fm.getHeight()) / 2
                            + fm.getAscent();


            g2.drawString(
                    placeholder,
                    x,
                    y
            );


            g2.dispose();
        }
    }




    public boolean isEmpty() {

        return getPassword().length == 0;
    }



    public String getPasswordText() {

        return new String(
                getPassword()
        );
    }
}




    private LoginInputFields() {
    }
}