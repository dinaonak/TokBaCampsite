package model;

import java.io.Serializable;

/**
 * Payment entity representing a bank transfer receipt submission.
 */
public class Payment implements Serializable {
    private static final long serialVersionUID = 1L;

    private int paymentID;
    private String paymentDate;
    private String paymentTier;
    private String receiptFile;
    private int reservationID;
    private double amount;
    private String status = "Pending";

    public Payment() {
    }

    public Payment(int paymentID, int reservationID, String paymentDate, String paymentTier, double amount, String receiptFile) {
        this.paymentID = paymentID;
        this.reservationID = reservationID;
        this.paymentDate = paymentDate;
        this.paymentTier = paymentTier;
        this.amount = amount;
        this.receiptFile = receiptFile;
    }

    public int getPaymentID() {
        return paymentID;
    }

    public void setPaymentID(int id) {
        this.paymentID = id;
    }

    public String getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(String d) {
        this.paymentDate = d;
    }

    public String getPaymentTier() {
        return paymentTier;
    }

    public void setPaymentTier(String paymentTier) {
        this.paymentTier = paymentTier;
    }

    public String getReceiptFile() {
        return receiptFile;
    }

    public void setReceiptFile(String f) {
        this.receiptFile = f;
    }

    public int getReservationID() {
        return reservationID;
    }

    public void setReservationID(int reservationID) {
        this.reservationID = reservationID;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
