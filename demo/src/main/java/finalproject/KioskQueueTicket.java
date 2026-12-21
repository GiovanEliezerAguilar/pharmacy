package finalproject;

import java.util.List;

public record KioskQueueTicket(
		String ticketNumber, String service, List<CartItem> cartItems, boolean paid) {

	public KioskQueueTicket {
		cartItems = List.copyOf(cartItems);
	}

	public KioskQueueTicket(String ticketNumber, String service, List<CartItem> cartItems) {
		this(ticketNumber, service, cartItems, false);
	}

	public KioskQueueTicket(String ticketNumber, String service) {
		this(ticketNumber, service, List.of(), false);
	}

	public record CartItem(String barcode, int quantity) {
	}
}
