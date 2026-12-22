package model;

import java.io.Serializable;

/**
 * Photo evidence entity attached to a Complaint.
 */
public class PhotoEvidence implements Serializable {
    private static final long serialVersionUID = 1L;

    private int photoID;
    private byte[] fileData;
    private String fileFormat;
    private long fileSize;
    private int complaintID;
    private String fileName;

    public PhotoEvidence() {
    }

    public int getPhotoID() {
        return photoID;
    }

    public void setPhotoID(int id) {
        this.photoID = id;
    }

    public byte[] getFileData() {
        return fileData;
    }

    public void setFileData(byte[] fileData) {
        this.fileData = fileData;
    }

    public String getFileFormat() {
        return fileFormat;
    }

    public void setFileFormat(String f) {
        this.fileFormat = f;
    }

    public long getFileSize() {
        return fileSize;
    }

    public void setFileSize(long fileSize) {
        this.fileSize = fileSize;
    }

    public int getComplaintID() {
        return complaintID;
    }

    public void setComplaintID(int complaintID) {
        this.complaintID = complaintID;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }
}
