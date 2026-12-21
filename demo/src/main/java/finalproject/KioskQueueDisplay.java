package finalproject;

import java.awt.*;
import java.awt.event.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;

public class KioskQueueDisplay extends JFrame {

    private JLabel clockLabel;
    private JLabel currentQueueLabel;
    private JLabel statusLabel;
    private JPanel queueList;
    private Timer clockTimer;
    private Timer queueTimer;

    public KioskQueueDisplay() {
            initializeUI();
            startClock();
            refreshQueueState();
            queueTimer = new Timer(500, e -> refreshQueueState());
            queueTimer.start();
            addWindowListener(new WindowAdapter() {
                    @Override
                    public void windowClosed(WindowEvent event) {
                            clockTimer.stop();
                            queueTimer.stop();
                    }
            });
    }

    public static void createAndShowGui() {
            SwingUtilities.invokeLater(() -> new KioskQueueDisplay().setVisible(true));
    }

        private void initializeUI() {

                setTitle("Queue Display");
                setSize(1300, 750);
                setLocationRelativeTo(null);
                setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

                JPanel mainPanel = new JPanel(new BorderLayout());
                mainPanel.setBackground(new Color(245, 245, 245));
                add(mainPanel);

                // Top Header
                JPanel header = new JPanel(new BorderLayout());
                header.setBackground(Color.WHITE);
                header.setBorder(new EmptyBorder(15, 25, 15, 25));

                JLabel title = new JLabel("QUEUE DISPLAY");
                title.setForeground(new Color(30, 30, 30));
                title.setFont(new Font("Segoe UI", Font.BOLD, 30));

                clockLabel = new JLabel();
                clockLabel.setForeground(Color.BLACK);
                clockLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));

                header.add(title, BorderLayout.WEST);
                header.add(clockLabel, BorderLayout.EAST);

                // Center Panel
                JPanel centerPanel = new JPanel(new GridLayout(1, 2, 20, 20));
                centerPanel.setOpaque(false);
                centerPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

                // Current Serving
                JPanel currentServingPanel = createCard(new Color(0, 220, 120));

                JLabel servingTitle = new JLabel("NOW SERVING");
                servingTitle.setForeground(Color.BLACK);
                servingTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
                servingTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

                currentQueueLabel = new JLabel("A-021");
                currentQueueLabel.setForeground(new Color(0, 255, 170));
                currentQueueLabel.setFont(new Font("Segoe UI", Font.BOLD, 95));
                currentQueueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
                currentQueueLabel.setText("---");

                statusLabel = new JLabel("Waiting for next ticket");
                statusLabel.setForeground(new Color(50, 50, 50));
                statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 22));
                statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

                currentServingPanel.add(Box.createVerticalGlue());
                currentServingPanel.add(servingTitle);
                currentServingPanel.add(Box.createRigidArea(new Dimension(0, 20)));
                currentServingPanel.add(currentQueueLabel);
                currentServingPanel.add(Box.createRigidArea(new Dimension(0, 10)));
                currentServingPanel.add(statusLabel);
                currentServingPanel.add(Box.createVerticalGlue());

                // Waiting Queue
                JPanel waitingPanel = new JPanel(new BorderLayout());
                waitingPanel.setBackground(Color.WHITE);
                waitingPanel.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(50, 120, 255), 3),
                        new EmptyBorder(25, 25, 25, 25)
                ));

                JLabel waitingTitle = new JLabel("WAITING QUEUE");
                waitingTitle.setForeground(Color.BLACK);
                waitingTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
                waitingTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

                queueList = new JPanel(new GridBagLayout());
                queueList.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
                queueList.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
                queueList.setOpaque(false);

                JScrollPane scrollPane = new JScrollPane(queueList);
                scrollPane.getVerticalScrollBar().setUI(new ModernScrollBarUI());
                scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
                scrollPane.getVerticalScrollBar().setOpaque(false);
                scrollPane.setBorder(null);
                scrollPane.setOpaque(false);
                scrollPane.getViewport().setOpaque(false);
                scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(6, 0));
                scrollPane.getVerticalScrollBar().setUnitIncrement(20);
                scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
                scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
                scrollPane.setPreferredSize(new Dimension(500, 450));
                scrollPane.setAlignmentX(Component.CENTER_ALIGNMENT);

                startAutoScroll(scrollPane);
                
                waitingPanel.add(waitingTitle, BorderLayout.NORTH);
                waitingPanel.add(scrollPane, BorderLayout.CENTER);

                centerPanel.add(currentServingPanel);
                centerPanel.add(waitingPanel);

                // Bottom Footer
                JPanel footer = new JPanel();
                footer.setBackground(Color.WHITE);

                JLabel footerText = new JLabel("Please wait until your queue number is called.");
                footerText.setForeground(Color.DARK_GRAY);
                footerText.setFont(new Font("Segoe UI", Font.PLAIN, 16));
                footer.add(footerText);

                mainPanel.add(header, BorderLayout.NORTH);
                mainPanel.add(centerPanel, BorderLayout.CENTER);
                mainPanel.add(footer, BorderLayout.SOUTH);
        }

        private JPanel createCard(Color accentColor) {

                JPanel panel = new JPanel();

                panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
                panel.setBackground(Color.WHITE);
                panel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(accentColor, 3),
                new EmptyBorder(25, 25, 25, 25)
                ));

                return panel;
        }

        private JPanel createQueueCard(String queueNumber) {
                JPanel wrapper = new JPanel(new FlowLayout(
                        FlowLayout.CENTER, 0, 0));
                wrapper.setOpaque(false);

                JPanel card = new JPanel(new GridBagLayout());
                card.setPreferredSize(new Dimension(180, 70));
                card.setMinimumSize(new Dimension(180, 70));
                card.setMaximumSize(new Dimension(180, 70));
                card.setBackground(new Color(240, 240, 240));
                card.setBorder(BorderFactory.createLineBorder(
                        new Color(70, 70, 90), 2));

                JLabel label = new JLabel(queueNumber);
                label.setFont(new Font("Segoe UI", Font.BOLD, 28));

                card.add(label);
                wrapper.add(card);

                return wrapper;
        }

        private void startClock() {

                clockTimer = new Timer(1000, e -> {

                        LocalDateTime now = LocalDateTime.now();

                        DateTimeFormatter formatter =
                        DateTimeFormatter.ofPattern("MMMM dd, yyyy  |  hh:mm:ss a");

                        clockLabel.setText(now.format(formatter));
                });

                clockTimer.start();
        }

        private void refreshQueueState() {
                KioskQueueTicket currentTicket = KioskQueueDatabase.getCurrentlyServing();
                if (currentTicket == null) {
                        currentQueueLabel.setText("---");
                        statusLabel.setText("Waiting for next ticket");
                } else {
                        currentQueueLabel.setText(currentTicket.ticketNumber());
                        statusLabel.setText(currentTicket.service());
                }

                queueList.removeAll();

                GridBagConstraints gbc = new GridBagConstraints();
                gbc.insets = new Insets(8, 8, 8, 8);
                gbc.anchor = GridBagConstraints.PAGE_START;

                int col = 0;
                int row = 0;

                for (KioskQueueTicket ticket : KioskQueueDatabase.findAll()) {

                gbc.gridx = col;
                gbc.gridy = row;
                gbc.weightx = 1.0;
                gbc.weighty = 0;
                gbc.fill = GridBagConstraints.HORIZONTAL;

                if (col == 0) {
                        gbc.anchor = GridBagConstraints.LINE_END;
                } else {
                        gbc.anchor = GridBagConstraints.LINE_START;
                }

                queueList.add(createQueueCard(ticket.ticketNumber()), gbc);

                col++;

                if (col == 2) {
                        col = 0;
                        row++;
                }
                }


                gbc.gridx = 0;
                gbc.gridy = row + 1;
                gbc.gridwidth = 2;
                gbc.weightx = 1;
                gbc.weighty = 1;
                gbc.fill = GridBagConstraints.BOTH;

                queueList.add(Box.createGlue(), gbc);

                queueList.revalidate();
                queueList.repaint();
        }

        private static class ModernScrollBarUI extends BasicScrollBarUI {

                @Override
                protected void configureScrollBarColors() {
                        thumbColor = new Color(0, 220, 120);
                }

                @Override
                protected JButton createDecreaseButton(int orientation) {
                        return createZeroButton();
                }

                @Override
                protected JButton createIncreaseButton(int orientation) {
                        return createZeroButton();
                }

                private JButton createZeroButton() {
                        JButton button = new JButton();
                        button.setPreferredSize(new Dimension(0, 0));
                        return button;
                }

                @Override
                protected void paintTrack(
                Graphics g,
                JComponent c,
                Rectangle trackBounds) {

                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(
                                RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON
                        );

                        g2.setColor(new Color(0, 0, 0, 0));
                        g2.fillRoundRect(
                                trackBounds.x + 2,
                                trackBounds.y,
                                4,
                                trackBounds.height,
                                10,
                                10
                        );

                        g2.dispose();
                }

                @Override
                protected void paintThumb(
                Graphics g,
                JComponent c,
                Rectangle thumbBounds) {
                        if (thumbBounds.isEmpty()) {
                                return;
                        }

                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(
                                RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON
                        );
                        g2.setColor(new Color(0, 220, 120));
                        g2.fillRoundRect(
                                thumbBounds.x,
                                thumbBounds.y,
                                thumbBounds.width,
                                thumbBounds.height,
                                20,
                                20
                        );

                        g2.dispose();
                }
        }

        private void startAutoScroll(JScrollPane scrollPane) {

                JScrollBar scrollBar = scrollPane.getVerticalScrollBar();

                Timer scrollTimer = new Timer(30, null);

                scrollTimer.addActionListener(e -> {

                        int max = scrollBar.getMaximum() - scrollBar.getVisibleAmount();
                        int current = scrollBar.getValue();

                        // Reached bottom
                        if (current >= max) {

                                scrollTimer.stop();

                                Timer bottomPause = new Timer(1500, event -> {

                                        scrollBar.setValue(0);

                                        // Pause again at the top
                                        Timer topPause = new Timer(1500, ev -> {
                                                scrollTimer.start();
                                        });

                                        topPause.setRepeats(false);
                                        topPause.start();

                                });

                                bottomPause.setRepeats(false);
                        bottomPause.start();

                        } else {

                                scrollBar.setValue(current + 1);

                        }

                });

                // Initial pause at top when app starts
                Timer initialPause = new Timer(2000, e -> {
                        scrollTimer.start();
                });

                initialPause.setRepeats(false);
                initialPause.start();
        }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new KioskQueueDisplay().setVisible(true);
        });
    }
}