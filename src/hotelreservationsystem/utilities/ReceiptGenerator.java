/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package hotelreservationsystem.utilities;

import hotelreservationsystem.model.Reservation;
import hotelreservationsystem.model.Payment;

import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class ReceiptGenerator {

    private static final String HOTEL_NAME = "GRANDSTAY HOTEL";

    public static String generateReceipt(
            Reservation reservation,
            Payment payment,
            double totalPaid,
            double remainingBalance) {

        NumberFormat currency =
                NumberFormat.getCurrencyInstance(
                        Locale.forLanguageTag("en-PH")
                );

        DateTimeFormatter dateFormatter =
                DateTimeFormatter.ofPattern("MMMM dd, yyyy");

        DateTimeFormatter timeFormatter =
                DateTimeFormatter.ofPattern("hh:mm a");

        LocalDateTime now = LocalDateTime.now();

        String receiptNumber = "RCPT-" + payment.getPaymentId();

        String paymentStatus;

        if (remainingBalance <= 0.009) {
            paymentStatus = "PAID";
        } else {
            paymentStatus = "PARTIALLY PAID";
        }

        StringBuilder receipt = new StringBuilder();

        receipt.append("================================================\n");
        receipt.append("                 GRANDSTAY HOTEL\n");
        receipt.append("             HOTEL ROOM RESERVATION\n");
        receipt.append("================================================\n\n");

        receipt.append("                  OFFICIAL RECEIPT\n");
        receipt.append("------------------------------------------------\n");

        receipt.append(String.format(
                "%-23s %s%n",
                "Receipt Number:",
                receiptNumber
        ));

        receipt.append(String.format(
                "%-23s %s%n",
                "Date Issued:",
                now.format(dateFormatter)
        ));

        receipt.append(String.format(
                "%-23s %s%n",
                "Time Issued:",
                now.format(timeFormatter)
        ));

        receipt.append("\nCUSTOMER INFORMATION\n");
        receipt.append("------------------------------------------------\n");

        receipt.append(String.format(
                "%-23s %s%n",
                "Customer Name:",
                reservation.getCustomerName()
        ));

        receipt.append("\nRESERVATION INFORMATION\n");
        receipt.append("------------------------------------------------\n");

        receipt.append(String.format(
                "%-23s %s%n",
                "Reservation ID:",
                reservation.getReservationId()
        ));

        receipt.append(String.format(
                "%-23s %s%n",
                "Room:",
                reservation.getRoomNumber()
        ));

        receipt.append(String.format(
                "%-23s %s%n",
                "Check-in:",
                reservation.getCheckIn()
        ));

        receipt.append(String.format(
                "%-23s %s%n",
                "Check-out:",
                reservation.getCheckOut()
        ));

        receipt.append(String.format(
                "%-23s %d%n",
                "Number of Nights:",
                reservation.getNights()
        ));

        receipt.append("\nPAYMENT INFORMATION\n");
        receipt.append("------------------------------------------------\n");

        receipt.append(String.format(
                "%-23s %s%n",
                "Payment ID:",
                payment.getPaymentId()
        ));

        receipt.append(String.format(
                "%-23s %s%n",
                "Payment Method:",
                payment.getPaymentMethod()
        ));

        receipt.append(String.format(
                "%-23s %s%n",
                "Payment Date:",
                payment.getPaymentDate()
        ));

        receipt.append("\nPAYMENT SUMMARY\n");
        receipt.append("------------------------------------------------\n");

        receipt.append(String.format(
                "%-23s %s%n",
                "Reservation Total:",
                currency.format(reservation.getTotalAmount())
        ));

        receipt.append(String.format(
                "%-23s %s%n",
                "Previous + Current Paid:",
                currency.format(totalPaid)
        ));

        receipt.append(String.format(
                "%-23s %s%n",
                "This Payment:",
                currency.format(payment.getAmountPaid())
        ));

        receipt.append(String.format(
                "%-23s %s%n",
                "Remaining Balance:",
                currency.format(remainingBalance)
        ));

        receipt.append("------------------------------------------------\n");

        receipt.append(String.format(
                "%-23s %s%n",
                "PAYMENT STATUS:",
                paymentStatus
        ));

        receipt.append("================================================\n\n");

        receipt.append("             THANK YOU FOR BOOKING!\n");
        receipt.append("          WE HOPE TO SEE YOU AGAIN.\n\n");

        receipt.append("================================================\n");
        receipt.append("                 GRANDSTAY HOTEL\n");
        receipt.append("================================================\n");

        return receipt.toString();
    }

    public static String saveReceipt(
            String receiptNumber,
            String receiptContent) throws Exception {

        Path folder = Path.of(
                "data",
                "receipts"
        );

        Files.createDirectories(folder);

        String fileName = receiptNumber + ".txt";

        Path file = folder.resolve(fileName);

        Files.writeString(
                file,
                receiptContent,
                StandardCharsets.UTF_8
        );

        return file.toAbsolutePath().toString();
    }
}
