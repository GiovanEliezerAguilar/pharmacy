package finalproject;

import java.util.ArrayList;
import java.util.List;

public final class QueueDatabase {

    private static final List<QueueTicket> TICKETS = new ArrayList<>();
    private static int nextTicketIndex;
    private static QueueTicket currentlyServing;

    private QueueDatabase() {
    }

    public static synchronized void save(QueueTicket ticket) {
        TICKETS.add(ticket);
    }

    public static synchronized List<QueueTicket> findAll() {
        return new ArrayList<>(TICKETS);
    }

    public static synchronized QueueTicket callNext() {
        if (nextTicketIndex >= TICKETS.size()) {
            return null;
        }
        currentlyServing = TICKETS.get(nextTicketIndex);
        nextTicketIndex++;
        return currentlyServing;
    }

    public static synchronized QueueTicket getCurrentlyServing() {
        return currentlyServing;
    }
}
