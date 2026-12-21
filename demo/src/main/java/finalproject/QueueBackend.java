package finalproject;

import javax.swing.Timer;

// Stores queue data and controls the inactivity timers for the ticket flow.
public class QueueBackend {

    // All inactivity timers use the same ten-second limit.
    private static final int TIMEOUT_MILLISECONDS = 10000;

    // The frontend supplies the action to run when a timer expires.
    private final Runnable returnToStartScreen;
    private Timer chooseTimer;
    private Timer queueTimer;
    private int nextQueueNumber = 1;
    private String selectedService = "";

    public QueueBackend(Runnable returnToStartScreen) {
        // Keep backend navigation independent from Swing screen construction.
        this.returnToStartScreen = returnToStartScreen;
    }

    // Stores the service selected by the customer.
    public void setSelectedService(String selectedService) {
        this.selectedService = selectedService;
    }

    // Returns the service currently selected by the customer.
    public String getSelectedService() {
        return selectedService;
    }

    // Creates the next formatted ticket number.
    public String createNextTicketNumber() {
        String ticketNumber = String.format("A-%03d", nextQueueNumber);
        nextQueueNumber++;
        QueueDatabase.save(new QueueTicket(ticketNumber, selectedService));
        return ticketNumber;
    }

    // Starts the timer used while the customer chooses a service.
    public void startChooseTimer() {
        stopChooseTimer();
        chooseTimer = createReturnTimer();
        chooseTimer.start();
    }

    // Stops the service-selection timer.
    public void stopChooseTimer() {
        if (chooseTimer != null) {
            chooseTimer.stop();
        }
    }

    // Starts the timer used while the customer views a ticket.
    public void startQueueTimer() {
        stopQueueTimer();
        queueTimer = createReturnTimer();
        queueTimer.start();
    }

    // Stops the queue-ticket timer.
    public void stopQueueTimer() {
        if (queueTimer != null) {
            queueTimer.stop();
        }
    }

    private Timer createReturnTimer() {
        // Timers run once and return the user to the start screen.
        Timer timer = new Timer(TIMEOUT_MILLISECONDS, event -> returnToStartScreen.run());
        timer.setRepeats(false);
        return timer;
    }
}
