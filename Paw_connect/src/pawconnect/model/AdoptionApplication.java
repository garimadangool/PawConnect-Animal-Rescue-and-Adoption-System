package pawconnect.model;

public class AdoptionApplication {
    private String id;
    private String animalId;
    private String userId;
    private String applicantName;
    private String applicantEmail;
    private String applicantPhone;
    private String address;
    private String livingEnvironment;
    private String experience;
    private String reason;
    private String submittedDate;
    private String status;
    private String adminNote;

    public AdoptionApplication(
            String id,
            String animalId,
            String userId,
            String applicantName,
            String applicantEmail,
            String applicantPhone,
            String address,
            String livingEnvironment,
            String experience,
            String reason,
            String submittedDate,
            String status,
            String adminNote) {
        this.id = id;
        this.animalId = animalId;
        this.userId = userId;
        this.applicantName = applicantName;
        this.applicantEmail = applicantEmail;
        this.applicantPhone = applicantPhone;
        this.address = address;
        this.livingEnvironment = livingEnvironment;
        this.experience = experience;
        this.reason = reason;
        this.submittedDate = submittedDate;
        this.status = status;
        this.adminNote = adminNote;
    }

    public String getId() {
        return id;
    }

    public String getAnimalId() {
        return animalId;
    }

    public String getUserId() {
        return userId;
    }

    public String getApplicantName() {
        return applicantName;
    }

    public String getApplicantEmail() {
        return applicantEmail;
    }

    public String getApplicantPhone() {
        return applicantPhone;
    }

    public String getAddress() {
        return address;
    }

    public String getLivingEnvironment() {
        return livingEnvironment;
    }

    public String getExperience() {
        return experience;
    }

    public String getReason() {
        return reason;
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

    public String getAdminNote() {
        return adminNote;
    }

    public void setAdminNote(String adminNote) {
        this.adminNote = adminNote;
    }
}
