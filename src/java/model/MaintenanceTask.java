package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Maintenance task entity for campsite upkeep and staff reminders.
 */
public class MaintenanceTask implements Serializable {
    private static final long serialVersionUID = 1L;

    public static class StatusLog implements Serializable {
        private static final long serialVersionUID = 1L;
        private String date;
        private String status;
        private String staffName;
        private String remarks;

        public StatusLog(String date, String status, String staffName, String remarks) {
            this.date = date;
            this.status = status;
            this.staffName = staffName;
            this.remarks = remarks;
        }

        public String getDate() { return date; }
        public String getStatus() { return status; }
        public String getStaffName() { return staffName; }
        public String getRemarks() { return remarks; }
    }

    private int maintenanceID;
    private int complaintID;
    private String targetType;
    private String category;
    private String priorityLevel;
    private String targetScheduledDate;
    private String taskDescription;
    private String executionStatus = "Pending";
    private final List<StatusLog> history = new ArrayList<StatusLog>();

    public MaintenanceTask() {
    }

    public int getMaintenanceID() {
        return maintenanceID;
    }

    public void setMaintenanceID(int id) {
        this.maintenanceID = id;
    }

    /** JSP EL alias */
    public int getId() {
        return maintenanceID;
    }

    public int getComplaintID() {
        return complaintID;
    }

    public void setComplaintID(int complaintID) {
        this.complaintID = complaintID;
    }

    public String getTargetType() {
        return targetType;
    }

    public void setTargetType(String targetType) {
        this.targetType = targetType;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getPriorityLevel() {
        return priorityLevel;
    }

    public void setPriorityLevel(String priorityLevel) {
        this.priorityLevel = priorityLevel;
    }

    /** JSP EL alias */
    public String getPriority() {
        return priorityLevel;
    }

    public String getTargetScheduledDate() {
        return targetScheduledDate;
    }

    public void setTargetScheduledDate(String targetScheduledDate) {
        this.targetScheduledDate = targetScheduledDate;
    }

    /** JSP EL alias */
    public String getTargetDate() {
        return targetScheduledDate;
    }

    public String getTaskDescription() {
        return taskDescription;
    }

    public void setTaskDescription(String taskDescription) {
        this.taskDescription = taskDescription;
    }

    /** JSP EL alias */
    public String getDescription() {
        return taskDescription;
    }

    public String getExecutionStatus() {
        return executionStatus;
    }

    public void setExecutionStatus(String s) {
        this.executionStatus = s;
    }

    /** JSP EL alias */
    public String getStatus() {
        return executionStatus;
    }

    public List<StatusLog> getHistory() {
        return history;
    }

    public void addHistory(String date, String status, String staffName, String remarks) {
        history.add(new StatusLog(date, status, staffName, remarks));
    }
}
