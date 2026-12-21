package finalproject;

import java.util.*;

// Stores kiosk queue tickets and tracks which ticket is currently being served.
public final class KioskQueueDatabase {

    private static final List<KioskQueueTicket> TICKETS = new ArrayList<>();
    private static int nextPrescriptionTicketIndex;
    private static int nextNonPrescriptionTicketIndex;
    private static KioskQueueTicket currentlyServing;

    private KioskQueueDatabase() {
    }

    public static synchronized void save(KioskQueueTicket ticket) {
        TICKETS.add(ticket);
    }

    public static synchronized KioskQueueTicket createNextTicket(String service) {
        return createNextTicket(service, List.of());
    }

    public static synchronized KioskQueueTicket createNextTicket(
            String service, List<KioskQueueTicket.CartItem> cartItems) {
        boolean nonPrescription = "NON-PRESCRIPTION".equalsIgnoreCase(service);
        String ticketNumber = nonPrescription
            ? String.format("B-%03d", ++nextNonPrescriptionTicketIndex)
            : String.format("A-%03d", ++nextPrescriptionTicketIndex);
        KioskQueueTicket ticket = new KioskQueueTicket(ticketNumber, service, cartItems);
        TICKETS.add(ticket);
        return ticket;
    }

    public static synchronized String getNextTicketNumber(String service) {
        boolean nonPrescription = "NON-PRESCRIPTION".equalsIgnoreCase(service);
        int nextIndex = nonPrescription
            ? nextNonPrescriptionTicketIndex + 1
            : nextPrescriptionTicketIndex + 1;
        return String.format(nonPrescription ? "B-%03d" : "A-%03d", nextIndex);
    }

    public static synchronized List<KioskQueueTicket> findAll() {
        return new ArrayList<>(TICKETS);
    }

    public static synchronized KioskQueueTicket findWaitingTicket(String ticketNumber) {
        if (ticketNumber == null || ticketNumber.isBlank()) {
            return null;
        }
        return TICKETS.stream()
                .filter(ticket -> ticket.ticketNumber().equalsIgnoreCase(ticketNumber.trim()))
                .findFirst()
                .orElse(null);
    }

    public static synchronized boolean completeTicket(String ticketNumber) {
        return TICKETS.removeIf(ticket -> ticket.ticketNumber().equalsIgnoreCase(ticketNumber));
    }

    public static synchronized boolean cancelUnpaidTicket(String ticketNumber) {
        if (ticketNumber == null || ticketNumber.isBlank()) {
            return false;
        }
        return TICKETS.removeIf(ticket -> ticket.ticketNumber().equalsIgnoreCase(ticketNumber.trim())
                && !ticket.paid());
    }

    public static synchronized boolean markPaid(String ticketNumber) {
        for (int index = 0; index < TICKETS.size(); index++) {
            KioskQueueTicket ticket = TICKETS.get(index);
            if (ticket.ticketNumber().equalsIgnoreCase(ticketNumber)) {
                if (!ticket.paid()) {
                    TICKETS.set(index, new KioskQueueTicket(
                            ticket.ticketNumber(), ticket.service(), ticket.cartItems(), true));
                }
                return true;
            }
        }
        return false;
    }

    public static synchronized KioskQueueTicket callNext() {
        if (TICKETS.isEmpty()) {
            return null;
        }
        currentlyServing = TICKETS.remove(0);
        return currentlyServing;
    }

    public static synchronized KioskQueueTicket callTicket(String ticketNumber) {
        for (int index = 0; index < TICKETS.size(); index++) {
            if (TICKETS.get(index).ticketNumber().equals(ticketNumber)
                    && TICKETS.get(index).paid()) {
                currentlyServing = TICKETS.remove(index);
                return currentlyServing;
            }
        }
        return null;
    }

    public static synchronized KioskQueueTicket getCurrentlyServing() {
        return currentlyServing;
    }
}
