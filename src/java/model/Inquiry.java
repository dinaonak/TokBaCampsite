package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Customer inquiry / support ticket entity.
 */
public class Inquiry implements Serializable {
    private static final long serialVersionUID = 1L;

    private int inquiryID;
    private String inquiryDate;
    private String inquiryType;
    private String inquiryMessage;
    private String priorityCategory;
    private String inquiryStatus = "Open";
    private int customerID;
    private String customerName;
    private final List<Response> messages = new ArrayList<Response>();

    public Inquiry() {
    }

    public int getInquiryID() {
        return inquiryID;
    }

    public void setInquiryID(int id) {
        this.inquiryID = id;
    }

    /** JSP EL alias */
    public int getTicketId() {
        return inquiryID;
    }

    public String getInquiryDate() {
        return inquiryDate;
    }

    public void setInquiryDate(String inquiryDate) {
        this.inquiryDate = inquiryDate;
    }

    public String getInquiryType() {
        return inquiryType;
    }

    public void setInquiryType(String inquiryType) {
        this.inquiryType = inquiryType;
    }

    public String getInquiryMessage() {
        return inquiryMessage;
    }

    public void setInquiryMessage(String m) {
        this.inquiryMessage = m;
    }

    /** JSP EL alias */
    public String getPreview() {
        if (inquiryMessage == null) return "";
        return inquiryMessage.length() > 45 ? inquiryMessage.substring(0, 45) + "..." : inquiryMessage;
    }

    public String getPriorityCategory() {
        return priorityCategory;
    }

    public void setPriorityCategory(String priorityCategory) {
        this.priorityCategory = priorityCategory;
    }

    public String getInquiryStatus() {
        return inquiryStatus;
    }

    public void setInquiryStatus(String s) {
        this.inquiryStatus = s;
    }

    /** JSP EL alias */
    public String getStatus() {
        return inquiryStatus;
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

    public List<Response> getMessages() {
        return messages;
    }
}
