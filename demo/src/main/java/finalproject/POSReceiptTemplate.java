package finalproject;

import java.awt.Color;
import java.awt.Font;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import javax.swing.JEditorPane;
import javax.swing.text.html.HTMLEditorKit;

// Builds the formatted HTML content used for printed and saved sales receipts.
final class POSReceiptTemplate {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("MMM dd, yyyy  hh:mm a", Locale.ENGLISH);

    private POSReceiptTemplate() {
    }

    static String createHtml(String receiptNumber, LocalDateTime createdAt, String staff,
            String queueTicket, List<Item> items, int itemCount, double subtotal,
            double discount, double total, String paymentMethod, double amountPaid, double change) {
        StringBuilder html = new StringBuilder("""
                <!DOCTYPE html>
                <html>
                <head>
                <style>
                  body { font-family: Arial, sans-serif; color: #202a35; margin: 0; padding: 22px; }
                  .receipt { width: 100%; }
                  .brand { text-align: center; font-size: 23px; font-weight: bold; letter-spacing: 2px; }
                  .subtitle { text-align: center; color: #667085; font-size: 10px; letter-spacing: 1px; padding-top: 3px; }
                  .details { font-size: 11px; color: #344054; padding-top: 21px; padding-bottom: 12px; }
                  .details td { padding: 2px 0; }
                  .rule { border-top: 1px dashed #657080; height: 1px; }
                  table.items { width: 100%; border-collapse: collapse; font-size: 11px; padding-top: 8px; }
                  .items th { color: #667085; font-size: 9px; text-align: left; padding: 7px 2px; border-bottom: 1px solid #d8dee7; }
                  .items td { padding: 7px 2px; vertical-align: top; border-bottom: 1px solid #edf0f4; }
                  .qty { text-align: center; width: 34px; }
                  .amount { text-align: right; white-space: nowrap; width: 72px; }
                  .totals { width: 100%; font-size: 11px; border-collapse: collapse; margin-top: 12px; }
                  .totals td { padding: 4px 1px; }
                  .totals .amount { text-align: right; }
                  .grand td { font-weight: bold; font-size: 16px; padding-top: 9px; }
                  .payment { color: #475467; font-size: 10px; padding-top: 12px; }
                  .thanks { text-align: center; font-weight: bold; font-size: 13px; padding-top: 21px; }
                  .footer { text-align: center; color: #667085; font-size: 9px; padding-top: 6px; }
                </style>
                </head>
                <body><div class="receipt">
                <div class="brand">APOTHECARE</div>
                <div class="subtitle">PHARMACY &nbsp; | &nbsp; SALES RECEIPT</div>
                <table class="details">
                """);
        addDetail(html, "RECEIPT", receiptNumber);
        addDetail(html, "DATE", createdAt.format(DATE_FORMAT));
        addDetail(html, "CASHIER", staff);
        if (queueTicket != null && !queueTicket.isBlank()) {
            addDetail(html, "QUEUE TICKET", queueTicket);
        }
        html.append("""
                </table>
                <div class="rule"></div>
                <table class="items">
                <tr><th>ITEM</th><th class="qty">QTY</th><th class="amount">AMOUNT</th></tr>
                """);
        for (Item item : items) {
            html.append("<tr><td>").append(escape(item.name())).append("</td><td class=\"qty\">")
                    .append(item.quantity()).append("</td><td class=\"amount\">")
                    .append(money(item.total())).append("</td></tr>");
        }
        html.append("<tr><td colspan=\"2\"><b>Items</b></td><td class=\"amount\"><b>")
                .append(itemCount)
                .append("</b></td></tr></table><div class=\"rule\"></div>")
                .append("<table class=\"totals\">");
        addTotal(html, "Subtotal", subtotal);
        if (discount > 0) {
            addTotal(html, "Discount", -discount);
        }
        html.append("<tr class=\"grand\"><td>TOTAL</td><td class=\"amount\">")
                .append(money(total)).append("</td></tr></table>")
                .append("<div class=\"payment\">")
                .append("PAYMENT &nbsp; ").append(escape(paymentMethod))
                .append("<br>AMOUNT PAID &nbsp; ").append(money(amountPaid));
        if (change > 0) {
            html.append("<br>CHANGE &nbsp; ").append(money(change));
        }
        html.append("</div><div class=\"rule\" style=\"margin-top:18px\"></div>")
                .append("<div class=\"thanks\">THANK YOU FOR CHOOSING APOTHECARE</div>")
                .append("<div class=\"footer\">Please keep this receipt for your records.</div>")
                .append("</div></body></html>");
        return html.toString();
    }

    static JEditorPane createPane(String html) {
        JEditorPane pane = new JEditorPane();
        pane.setEditorKit(new HTMLEditorKit());
        pane.setContentType("text/html");
        pane.setText(html);
        pane.setEditable(false);
        pane.setBackground(Color.WHITE);
        pane.setForeground(new Color(32, 42, 53));
        pane.setFont(new Font("Arial", Font.PLAIN, 11));
        pane.setCaretPosition(0);
        return pane;
    }

    static boolean isHtml(String text) {
        return text != null && text.stripLeading().toLowerCase(Locale.ROOT).startsWith("<!doctype html");
    }

    private static void addDetail(StringBuilder html, String label, String value) {
        html.append("<tr><td><b>").append(label).append("</b></td><td>&nbsp; ")
                .append(escape(value)).append("</td></tr>");
    }

    private static void addTotal(StringBuilder html, String label, double value) {
        html.append("<tr><td>").append(label).append("</td><td class=\"amount\">")
                .append(money(value)).append("</td></tr>");
    }

    private static String money(double value) {
        return String.format(Locale.US, "₱%,.2f", value);
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;");
    }

    record Item(String name, long quantity, double total) {
    }
}
