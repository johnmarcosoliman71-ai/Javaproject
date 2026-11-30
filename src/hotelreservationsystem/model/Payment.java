/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */



package hotelreservationsystem.model;

public class Payment {

    private String paymentId;
    private String reservationId;
    private String customerName;
    private String roomNumber;
    private double amountPaid;
    private String paymentMethod;
    private String paymentDate;

    public Payment(
            String paymentId,
            String reservationId,
            String customerName,
            String roomNumber,
            double amountPaid,
            String paymentMethod,
            String paymentDate) {

        this.paymentId = paymentId;
        this.reservationId = reservationId;
        this.customerName = customerName;
        this.roomNumber = roomNumber;
        this.amountPaid = amountPaid;
        this.paymentMethod = paymentMethod;
        this.paymentDate = paymentDate;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public String getReservationId() {
        return reservationId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public double getAmountPaid() {
        return amountPaid;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public String getPaymentDate() {
        return paymentDate;
    }
}
