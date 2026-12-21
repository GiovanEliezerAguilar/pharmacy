package finalproject;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

public class QueueDisplay extends JFrame {

    private JLabel clockLabel;
    private JLabel currentQueueLabel;
    private JLabel statusLabel;

    public QueueDisplay() {
        initializeUI();
        startClock();
    }

    private void initializeUI() {

        setTitle("Queue Display");
        setSize(1300, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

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

        statusLabel = new JLabel("Preparing Medicine");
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
        JPanel waitingPanel = createCard(new Color(50, 120, 255));

        JLabel waitingTitle = new JLabel("WAITING QUEUE");
        waitingTitle.setForeground(Color.BLACK);
        waitingTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        waitingTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel queueList = new JPanel(new GridLayout(4, 2, 15, 15));
        queueList.setOpaque(false);

        String[] queues = {
                "A-022", "A-023",
                "A-024", "A-025",
                "A-026", "A-027",
                "A-028", "A-029"
        };

        for (String q : queues) {
            queueList.add(createQueueCard(q));
        }

        waitingPanel.add(waitingTitle);
        waitingPanel.add(Box.createRigidArea(new Dimension(0, 25)));
        waitingPanel.add(queueList);

        centerPanel.add(currentServingPanel);
        centerPanel.add(waitingPanel);

        // Bottom Footer
        JPanel footer = new JPanel();
        footer.setBackground(Color.WHITE);

        JLabel footerText = new JLabel(
                "Please wait until your queue number is called."
        );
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
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accentColor, 3),
                new EmptyBorder(25, 25, 25, 25)
        ));

        return panel;
    }

    private JPanel createQueueCard(String queueNumber) {

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(new Color(240, 240, 240));
        card.setBorder(BorderFactory.createLineBorder(
                new Color(70, 70, 90), 2));

        JLabel label = new JLabel(queueNumber);
        label.setForeground(Color.BLACK);
        label.setFont(new Font("Segoe UI", Font.BOLD, 28));

        card.add(label);
        return card;
    }

    private void startClock() {

        Timer timer = new Timer(1000, e -> {

            LocalDateTime now = LocalDateTime.now();

            DateTimeFormatter formatter =
                    DateTimeFormatter.ofPattern(
                            "MMMM dd, yyyy  |  hh:mm:ss a");

            clockLabel.setText(now.format(formatter));
        });

        timer.start();
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new QueueDisplay().setVisible(true);
        });
    }
}