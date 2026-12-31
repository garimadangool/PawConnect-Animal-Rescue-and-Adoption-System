package pawconnect.model;

public class RescueCase {
    private String id;
    private String userId;
    private String animalType;
    private String description;
    private String location;
    private String reportedDate;
    private String contactInfo;
    private String assignedTo;
    private String status;
    private String updatedDate;

    public RescueCase(
            String id,
            String userId,
            String animalType,
            String description,
            String location,
            String reportedDate,
            String contactInfo,
            String assignedTo,
            String status,
            String updatedDate) {
        this.id = id;
        this.userId = userId;
        this.animalType = animalType;
        this.description = description;
        this.location = location;
        this.reportedDate = reportedDate;
        this.contactInfo = contactInfo;
        this.assignedTo = assignedTo;
        this.status = status;
        this.updatedDate = updatedDate;
    }

    public String getId() {
        return id;
    }

    public String getUserId() {
        return userId;
    }

    public String getAnimalType() {
        return animalType;
    }

    public String getDescription() {
        return description;
    }

    public String getLocation() {
        return location;
    }

    public String getReportedDate() {
        return reportedDate;
    }

    public String getContactInfo() {
        return contactInfo;
    }

    public String getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(String assignedTo) {
        this.assignedTo = assignedTo;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getUpdatedDate() {
        return updatedDate;
    }

    public void setUpdatedDate(String updatedDate) {
        this.updatedDate = updatedDate;
    }
}
