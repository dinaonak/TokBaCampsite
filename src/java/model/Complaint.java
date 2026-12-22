package model;

import java.io.Serializable;

/**
 * Complaint / issue report entity.
 */
public class Complaint implements Serializable {
    private static final long serialVersionUID = 1L;

    private int complaintID;
    private int reservationID;
    private String campsiteLocation;
    private String incidentDate;
    private String categoryClassification;
    private String evidencePhoto;
    private String description;
    private String urgencyLevel;
    private String adminResponse;
    private String status = "Pending";
    private int customerID;
    private String customerName;

    public Complaint() {
    }

    public int getComplaintID() {
        return complaintID;
    }

    public void setComplaintID(int id) {
        this.complaintID = id;
    }

    /** JSP EL alias */
    public int getId() {
        return complaintID;
    }

    public int getReservationID() {
        return reservationID;
    }

    public void setReservationID(int reservationID) {
        this.reservationID = reservationID;
    }

    /** JSP EL alias */
    public int getBookingId() {
        return reservationID;
    }

    public String getCampsiteLocation() {
        return campsiteLocation;
    }

    public void setCampsiteLocation(String campsiteLocation) {
        this.campsiteLocation = campsiteLocation;
    }

    /** JSP EL alias */
    public String getZone() {
        return campsiteLocation;
    }

    public String getIncidentDate() {
        return incidentDate;
    }

    public void setIncidentDate(String incidentDate) {
        this.incidentDate = incidentDate;
    }

    /** JSP EL alias */
    public String getDate() {
        return incidentDate;
    }

    public String getCategoryClassification() {
        return categoryClassification;
    }

    public void setCategoryClassification(String categoryClassification) {
        this.categoryClassification = categoryClassification;
    }

    /** JSP EL alias */
    public String getCategory() {
        return categoryClassification;
    }

    public String getEvidencePhoto() {
        return evidencePhoto;
    }

    public void setEvidencePhoto(String evidencePhoto) {
        this.evidencePhoto = evidencePhoto;
    }

    /** JSP EL alias */
    public String getPhoto() {
        return evidencePhoto;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getUrgencyLevel() {
        return urgencyLevel;
    }

    public void setUrgencyLevel(String u) {
        this.urgencyLevel = u;
    }

    /** JSP EL alias */
    public String getUrgency() {
        return urgencyLevel;
    }

    public String getAdminResponse() {
        return adminResponse;
    }

    public void setAdminResponse(String adminResponse) {
        this.adminResponse = adminResponse;
    }

    /** JSP EL alias */
    public String getResponse() {
        return adminResponse;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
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
}
