package model;

import java.io.Serializable;

/**
 * Announcement entity for campsite updates and alerts.
 */
public class Announcement implements Serializable {
    private static final long serialVersionUID = 1L;

    private int announcementID;
    private String titleHeader;
    private String content;
    private String announcementType;
    private String publicationDate;
    private String imageAttachment;
    private String status = "Active";

    public Announcement() {
    }

    public Announcement(int announcementID, String titleHeader, String content, String announcementType, String publicationDate, String imageAttachment, String status) {
        this.announcementID = announcementID;
        this.titleHeader = titleHeader;
        this.content = content;
        this.announcementType = announcementType;
        this.publicationDate = publicationDate;
        this.imageAttachment = imageAttachment;
        this.status = status;
    }

    public int getAnnouncementID() {
        return announcementID;
    }

    public void setAnnouncementID(int id) {
        this.announcementID = id;
    }

    /** JSP EL alias */
    public int getId() {
        return announcementID;
    }

    public String getTitleHeader() {
        return titleHeader;
    }

    public void setTitleHeader(String t) {
        this.titleHeader = t;
    }

    /** JSP EL alias */
    public String getTitle() {
        return titleHeader;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    /** JSP EL alias */
    public String getSummary() {
        if (content == null) return "";
        return content.length() > 120 ? content.substring(0, 120) + "..." : content;
    }

    public String getAnnouncementType() {
        return announcementType;
    }

    public void setAnnouncementType(String announcementType) {
        this.announcementType = announcementType;
    }

    /** JSP EL alias */
    public String getType() {
        return announcementType;
    }

    public String getPublicationDate() {
        return publicationDate;
    }

    public void setPublicationDate(String publicationDate) {
        this.publicationDate = publicationDate;
    }

    /** JSP EL alias */
    public String getDate() {
        return publicationDate;
    }

    public String getImageAttachment() {
        return imageAttachment;
    }

    public void setImageAttachment(String imageAttachment) {
        this.imageAttachment = imageAttachment;
    }

    /** JSP EL alias */
    public String getAttachment() {
        return imageAttachment;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
