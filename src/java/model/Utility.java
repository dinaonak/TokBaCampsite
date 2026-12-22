package model;

import java.io.Serializable;

/**
 * Add-on utility entity (e.g., extra car, BBQ pit, extension cable).
 */
public class Utility implements Serializable {
    private static final long serialVersionUID = 1L;

    private int utilityID;
    private String name;
    private double fee;
    private String notes;
    private String status = "Active";
    private int maxQuantity = 2;

    public Utility() {
    }

    public Utility(int utilityID, String name, double fee, String notes, String status) {
        this.utilityID = utilityID;
        this.name = name;
        this.fee = fee;
        this.notes = notes;
        this.status = status;
    }

    public int getUtilityID() {
        return utilityID;
    }

    public void setUtilityID(int id) {
        this.utilityID = id;
    }

    /** JSP EL alias */
    public int getId() {
        return utilityID;
    }

    public void setId(int id) {
        this.utilityID = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String n) {
        this.name = n;
    }

    public double getFee() {
        return fee;
    }

    public void setFee(double f) {
        this.fee = f;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    /** JSP EL alias */
    public boolean isActive() {
        return "Active".equalsIgnoreCase(status);
    }

    public int getMaxQuantity() {
        return maxQuantity;
    }

    public void setMaxQuantity(int maxQuantity) {
        this.maxQuantity = maxQuantity;
    }

    public void setActive(boolean active) {
        this.status = active ? "Active" : "Inactive";
    }
}
