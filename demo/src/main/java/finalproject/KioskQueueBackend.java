package finalproject;

import java.util.List;

import javax.swing.Timer;

// Manages kiosk ticket creation and inactivity timeouts for the queue flow.
public class KioskQueueBackend {

    
    private static final int TIMEOUT_MILLISECONDS = 10000;

    
    private final Runnable returnToStartScreen;
    private Timer chooseTimer;
    private Timer queueTimer;
    private String selectedService = "";

    public KioskQueueBackend(Runnable returnToStartScreen) {
        
        this.returnToStartScreen = returnToStartScreen;
    }

    
    public void setSelectedService(String selectedService) {
        this.selectedService = selectedService;
    }

    
    public String getSelectedService() {
        return selectedService;
    }

    
    public String createNextTicketNumber() {
        return KioskQueueDatabase.createNextTicket(selectedService).ticketNumber();
    }

    public String createNextTicketNumber(List<KioskQueueTicket.CartItem> cartItems) {
        return KioskQueueDatabase.createNextTicket(selectedService, cartItems).ticketNumber();
    }

    public String getNextTicketNumber() {
        return KioskQueueDatabase.getNextTicketNumber(selectedService);
    }

    
    public void startChooseTimer() {
        stopChooseTimer();
        chooseTimer = createReturnTimer();
        chooseTimer.start();
    }

    
    public void stopChooseTimer() {
        if (chooseTimer != null) {
            chooseTimer.stop();
        }
    }

    
    public void startQueueTimer() {
        stopQueueTimer();
        queueTimer = createReturnTimer();
        queueTimer.start();
    }

    
    public void stopQueueTimer() {
        if (queueTimer != null) {
            queueTimer.stop();
        }
    }

    private Timer createReturnTimer() {
        
        Timer timer = new Timer(TIMEOUT_MILLISECONDS, event -> returnToStartScreen.run());
        timer.setRepeats(false);
        return timer;
    }
}
