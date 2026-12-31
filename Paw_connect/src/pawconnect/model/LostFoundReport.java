package pawconnect.model;

public class LostFoundReport {
    private String id;
    private String userId;
    private String type;
    private String animalName;
    private String animalTypeBreed;
    private String description;
    private String location;
    private String eventDate;
    private String contactInfo;
    private String imagePath;
    private String submittedDate;
    private String status;

    public LostFoundReport(
            String id,
            String userId,
            String type,
            String animalName,
            String animalTypeBreed,
            String description,
            String location,
            String eventDate,
            String contactInfo,
            String imagePath,
            String submittedDate,
            String status) {
        this.id = id;
        this.userId = userId;
        this.type = type;
        this.animalName = animalName;
        this.animalTypeBreed = animalTypeBreed;
        this.description = description;
        this.location = location;
        this.eventDate = eventDate;
        this.contactInfo = contactInfo;
        this.imagePath = imagePath;
        this.submittedDate = submittedDate;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public String getUserId() {
        return userId;
    }

    public String getType() {
        return type;
    }

    public String getAnimalName() {
        return animalName;
    }

    public String getAnimalTypeBreed() {
        return animalTypeBreed;
    }

    public String getDescription() {
        return description;
    }

    public String getLocation() {
        return location;
    }

    public String getEventDate() {
        return eventDate;
    }

    public String getContactInfo() {
        return contactInfo;
    }

    public String getImagePath() {
        return imagePath;
    }

    public String getSubmittedDate() {
        return submittedDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
