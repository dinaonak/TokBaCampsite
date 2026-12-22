package model;

import java.io.Serializable;

/**
 * Customer review entity linked to a reservation.
 */
public class Review implements Serializable {
    private static final long serialVersionUID = 1L;

    private int reviewID;
    private int starRating;
    private String description;
    private int reservationID;
    private String customerName;
    private String date;
    private boolean verified = true;
    private boolean hidden = false;

    public Review() {
    }

    public int getReviewID() {
        return reviewID;
    }

    public void setReviewID(int id) {
        this.reviewID = id;
    }

    /** JSP EL alias */
    public int getId() {
        return reviewID;
    }

    public int getStarRating() {
        return starRating;
    }

    public void setStarRating(int s) {
        this.starRating = s;
    }

    /** JSP EL alias */
    public int getRating() {
        return starRating;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    /** JSP EL alias */
    public String getComment() {
        return description;
    }

    public int getReservationID() {
        return reservationID;
    }

    public void setReservationID(int reservationID) {
        this.reservationID = reservationID;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public boolean isVerified() {
        return verified;
    }

    public void setVerified(boolean verified) {
        this.verified = verified;
    }

    public boolean isHidden() {
        return hidden;
    }

    public void setHidden(boolean hidden) {
        this.hidden = hidden;
    }
}
