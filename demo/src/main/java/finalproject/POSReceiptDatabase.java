package finalproject;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.*;
import java.util.function.BiFunction;

// Stores completed sales receipts for receipt history and reporting.
public final class POSReceiptDatabase {

    private static final List<Receipt> RECEIPTS = new ArrayList<>();
    private static int nextReceiptNumber;

    private POSReceiptDatabase() {
    }

    public static synchronized Receipt save(String staff, String paymentMethod, double total, String receiptText) {
        return save(staff, paymentMethod, total, (receiptNumber, createdAt) -> receiptText);
    }

    public static synchronized Receipt save(String staff, String paymentMethod, double total,
            BiFunction<String, LocalDateTime, String> receiptTextFactory) {
        String receiptNumber = String.format("R-%06d", ++nextReceiptNumber);
        LocalDateTime createdAt = LocalDateTime.now();
        Receipt receipt = new Receipt(
                receiptNumber,
                createdAt,
                staff,
                paymentMethod,
                total,
                receiptTextFactory.apply(receiptNumber, createdAt));
        RECEIPTS.add(receipt);
        return receipt;
    }

    public static synchronized List<Receipt> findAll() {
        return new ArrayList<>(RECEIPTS);
    }

    public static synchronized boolean setReceiptDate(String receiptNumber, LocalDate date) {
        if (receiptNumber == null || date == null) {
            return false;
        }
        for (int index = 0; index < RECEIPTS.size(); index++) {
            Receipt receipt = RECEIPTS.get(index);
            if (receipt.receiptNumber().equals(receiptNumber)) {
                RECEIPTS.set(index, new Receipt(receipt.receiptNumber(),
                        LocalDateTime.of(date, receipt.createdAt().toLocalTime()),
                        receipt.staff(), receipt.paymentMethod(), receipt.total(), receipt.receiptText()));
                return true;
            }
        }
        return false;
    }

    public record Receipt(
            String receiptNumber,
            LocalDateTime createdAt,
            String staff,
            String paymentMethod,
            double total,
            String receiptText) {
    }
}
