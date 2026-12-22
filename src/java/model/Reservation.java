package model;

import java.io.Serializable;

/**
 * Reservation entity representing a campsite booking.
 */
public class Reservation implements Serializable {
    private static final long serialVersionUID = 1L;

    private int reservationID;
    private String reservationDate;
    private String checkInDate;
    private String checkOutDate;
    private int totalPax;
    private String siteNo;
    private String addOn;
    private int addOnQty;
    private String addOnStartDate;
    private String addOnEndDate;
    private double pricingTotal;
    private String reservationStatus = "Pending";
    private String paymentStatus = "Unpaid";
    private String fbAddress;
    private String carRegNo;

    // Extended display/session fields used by JSP boundaries
    private int customerID;
    private String customerName;
    private String email;
    private String phone;
    private String idNo;
    private int adults;
    private int kids;
    private long days;
    private String paymentTier = "full";
    private double amountDue;
    private double amountPaid;
    private String receiptFile;
    private String rejectReason;

    public Reservation() {
    }

    public int getReservationID() {
        return reservationID;
    }

    public void setReservationID(int id) {
        this.reservationID = id;
    }

    /** JSP EL alias */
    public int getBookingId() {
        return reservationID;
    }

    public void setBookingId(int id) {
        this.reservationID = id;
    }

    public String getReservationDate() {
        return reservationDate;
    }

    public void setReservationDate(String reservationDate) {
        this.reservationDate = reservationDate;
    }

    public String getCheckInDate() {
        return checkInDate;
    }

    public void setCheckInDate(String d) {
        this.checkInDate = d;
    }

    /** JSP EL alias */
    public String getCheckIn() {
        return checkInDate;
    }

    public String getCheckOutDate() {
        return checkOutDate;
    }

    public void setCheckOutDate(String d) {
        this.checkOutDate = d;
    }

    /** JSP EL alias */
    public String getCheckOut() {
        return checkOutDate;
    }

    public int getTotalPax() {
        return totalPax;
    }

    public void setTotalPax(int pax) {
        this.totalPax = pax;
    }

    public String getSiteNo() {
        return siteNo;
    }

    public void setSiteNo(String siteNo) {
        this.siteNo = siteNo;
    }

    /** JSP EL alias */
    public String getPlots() {
        return siteNo;
    }

    public String getAddOn() {
        return addOn;
    }

    public void setAddOn(String addOn) {
        this.addOn = addOn;
    }

    /** JSP EL alias */
    public String getAddons() {
        return addOn == null || addOn.isEmpty() ? "None" : addOn;
    }

    public int getAddOnQty() {
        return addOnQty;
    }

    public void setAddOnQty(int addOnQty) {
        this.addOnQty = addOnQty;
    }

    public String getAddOnStartDate() {
        return addOnStartDate;
    }

    public void setAddOnStartDate(String addOnStartDate) {
        this.addOnStartDate = addOnStartDate;
    }

    public String getAddOnEndDate() {
        return addOnEndDate;
    }

    public void setAddOnEndDate(String addOnEndDate) {
        this.addOnEndDate = addOnEndDate;
    }

    public double getPricingTotal() {
        return pricingTotal;
    }

    public void setPricingTotal(double t) {
        this.pricingTotal = t;
    }

    /** JSP EL alias */
    public String getTotalAmount() {
        return String.format("%.2f", pricingTotal);
    }

    public String getReservationStatus() {
        return reservationStatus;
    }

    public void setReservationStatus(String s) {
        this.reservationStatus = s;
    }

    /** JSP EL alias */
    public String getStatus() {
        return reservationStatus;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getFbAddress() {
        return fbAddress;
    }

    public void setFbAddress(String fbAddress) {
        this.fbAddress = fbAddress;
    }

    /** JSP EL alias */

    public String getCarRegNo() {
        return carRegNo;
    }

    public void setCarRegNo(String carRegNo) {
        this.carRegNo = carRegNo;
    }

    /** JSP EL alias */
    public String getCarReg() {
        return carRegNo;
    }

    public int getCustomerID() {
        return customerID;
    }

    public void setCustomerID(int customerID) {
        this.customerID = customerID;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getIdNo() {
        return idNo;
    }

    public void setIdNo(String idNo) {
        this.idNo = idNo;
    }

    public int getAdults() {
        return adults;
    }

    public void setAdults(int adults) {
        this.adults = adults;
    }

    public int getKids() {
        return kids;
    }

    public void setKids(int kids) {
        this.kids = kids;
    }

    public long getDays() {
        return days;
    }

    public void setDays(long days) {
        this.days = days;
    }

    public String getPaymentTier() {
        return paymentTier;
    }

    public void setPaymentTier(String paymentTier) {
        this.paymentTier = paymentTier;
    }

    public String getAmountDue() {
        return String.format("%.2f", amountDue);
    }

    public double getAmountDueNumeric() {
        return amountDue;
    }

    public void setAmountDue(double amountDue) {
        this.amountDue = amountDue;
    }

    public String getAmountPaid() {
        return String.format("%.2f", amountPaid);
    }

    public double getAmountPaidNumeric() {
        return amountPaid;
    }

    public void setAmountPaid(double amountPaid) {
        this.amountPaid = amountPaid;
    }

    public String getReceiptFile() {
        return receiptFile;
    }

    public void setReceiptFile(String receiptFile) {
        this.receiptFile = receiptFile;
    }

    public String getRejectReason() {
        return rejectReason;
    }

    public void setRejectReason(String rejectReason) {
        this.rejectReason = rejectReason;
    }
}