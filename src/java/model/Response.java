package model;

import java.io.Serializable;

/**
 * Response message entity within an Inquiry conversation.
 */
public class Response implements Serializable {
    private static final long serialVersionUID = 1L;

    private int responseID;
    private String responseMessage;
    private String responseDate;
    private int inquiryID;
    private String sender = "Customer";

    public Response() {
    }

    public Response(int responseID, int inquiryID, String sender, String responseMessage, String responseDate) {
        this.responseID = responseID;
        this.inquiryID = inquiryID;
        this.sender = sender;
        this.responseMessage = responseMessage;
        this.responseDate = responseDate;
    }

    public int getResponseID() {
        return responseID;
    }

    public void setResponseID(int id) {
        this.responseID = id;
    }

    public String getResponseMessage() {
        return responseMessage;
    }

    public void setResponseMessage(String m) {
        this.responseMessage = m;
    }

    /** JSP EL alias */
    public String getText() {
        return responseMessage;
    }

    public String getResponseDate() {
        return responseDate;
    }

    public void setResponseDate(String responseDate) {
        this.responseDate = responseDate;
    }

    public int getInquiryID() {
        return inquiryID;
    }

    public void setInquiryID(int inquiryID) {
        this.inquiryID = inquiryID;
    }

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }
}
