package pawconnect.controller;

import java.util.ArrayList;
import java.util.regex.Pattern;
import pawconnect.data.Algorithms;
import pawconnect.data.DataStore;
import pawconnect.model.AdoptionApplication;
import pawconnect.model.Animal;
import pawconnect.model.User;

public class AdoptionController {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private final DataStore store;

    public AdoptionController(DataStore store) {
        this.store = store;
    }

    public AdoptionApplication submitApplication(
            Animal animal, User user, String fullName, String email, String phone,
            String address, String environment, String experience, String reason) {
        if (animal == null || !"Available".equalsIgnoreCase(animal.getStatus())) {
            throw new IllegalArgumentException("Only animals with status 'Available' can receive adoption applications.");
        }
        if (user == null || !"USER".equalsIgnoreCase(user.getRole())) {
            throw new IllegalArgumentException("Only registered adopter accounts can submit adoption applications.");
        }
        for (int i = 0; i < store.getApplications().size(); i++) {
            AdoptionApplication existing = store.getApplications().get(i);
            if (existing.getAnimalId().equalsIgnoreCase(animal.getId())
                    && existing.getUserId().equalsIgnoreCase(user.getId())
                    && ("Pending".equalsIgnoreCase(existing.getStatus())
                        || "Approved".equalsIgnoreCase(existing.getStatus()))) {
                throw new IllegalArgumentException(
                        "You already have an active application (" + existing.getId() + ") for " + animal.getName() + ".");
            }
        }
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Applicant full name is required.");
        }
        if (email == null || !EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new IllegalArgumentException("A valid email address is required.");
        }
        if (phone == null || phone.replaceAll("\\D", "").length() < 7) {
            throw new IllegalArgumentException("Valid contact phone number is required.");
        }
        if (address == null || address.trim().isEmpty()) {
            throw new IllegalArgumentException("Address is required.");
        }
        if (environment == null || environment.trim().isEmpty()) {
            throw new IllegalArgumentException("Living environment is required.");
        }
        if (reason == null || reason.trim().length() < 10) {
            throw new IllegalArgumentException("Please explain why you want to adopt this animal.");
        }

        ArrayList<String> ids = new ArrayList<String>();
        for (int i = 0; i < store.getApplications().size(); i++) {
            ids.add(store.getApplications().get(i).getId());
        }
        String appId = store.generateNextId("APP", ids, 106);

        AdoptionApplication app = new AdoptionApplication(
                appId, animal.getId(), user.getId(), fullName.trim(), email.trim(),
                phone.trim(), address.trim(), environment.trim(),
                (experience == null) ? "" : experience.trim(),
                reason.trim(), DataStore.todayDate(), "Pending", "");
        store.getApplications().add(0, app);
        store.addNotification("Application " + appId + " submitted for " + animal.getName() + " (Pending).");
        store.addActivityLog(user.getName(), "Submitted adoption application " + appId + " for " + animal.getName());
        return app;
    }

    public boolean hasApprovedForAnimal(String animalId, String excludeAppId) {
        for (int i = 0; i < store.getApplications().size(); i++) {
            AdoptionApplication a = store.getApplications().get(i);
            if (a.getAnimalId().equalsIgnoreCase(animalId)
                    && "Approved".equalsIgnoreCase(a.getStatus())
                    && !a.getId().equalsIgnoreCase(excludeAppId)) {
                return true;
            }
        }
        return false;
    }

    public void approveApplication(AdoptionApplication app, String adminNote, User admin) {
        if (admin == null || !"ADMIN".equalsIgnoreCase(admin.getRole())) {
            throw new IllegalArgumentException("Only administrators can approve adoption applications.");
        }
        if (app.getUserId().equalsIgnoreCase(admin.getId())) {
            throw new IllegalArgumentException("Administrators cannot approve their own adoption applications.");
        }
        if (!"Pending".equalsIgnoreCase(app.getStatus())) {
            throw new IllegalArgumentException("Only pending applications can be approved (current: " + app.getStatus() + ").");
        }
        if (hasApprovedForAnimal(app.getAnimalId(), app.getId())) {
            throw new IllegalArgumentException("Another application is already approved for " + app.getAnimalId() + ".");
        }
        Animal animal = Algorithms.binarySearchAnimalById(store.getAnimals(), app.getAnimalId());
        if (animal == null) {
            throw new IllegalArgumentException("Selected animal record no longer exists.");
        }
        if ("Adopted".equalsIgnoreCase(animal.getStatus())) {
            throw new IllegalArgumentException(
                    animal.getName() + " (" + animal.getId() + ") has already been adopted.");
        }

        app.setStatus("Approved");
        app.setAdminNote((adminNote == null || adminNote.trim().isEmpty())
                ? "Approved by shelter administrator."
                : adminNote.trim());

        animal.setStatus("Adopted");
        animal.addStatusHistory(DataStore.nowTimestamp() + " | Adopted — Approved "
                + app.getId() + " for " + app.getApplicantName() + ".");

        store.addNotification("Application " + app.getId() + " for " + animal.getName() + " approved!");
        store.addActivityLog(admin.getName(), "Approved " + app.getId() + " (" + animal.getName() + " -> " + app.getApplicantName() + ")");
    }

    public void rejectApplication(AdoptionApplication app, String adminNote, User admin) {
        if (admin == null || !"ADMIN".equalsIgnoreCase(admin.getRole())) {
            throw new IllegalArgumentException("Only administrators can reject adoption applications.");
        }
        if (app.getUserId().equalsIgnoreCase(admin.getId())) {
            throw new IllegalArgumentException("Administrators cannot reject their own adoption applications.");
        }
        if (!"Pending".equalsIgnoreCase(app.getStatus())) {
            throw new IllegalArgumentException("Only pending applications can be rejected (current: " + app.getStatus() + ").");
        }
        app.setStatus("Rejected");
        app.setAdminNote((adminNote == null || adminNote.trim().isEmpty())
                ? "Application declined after review."
                : adminNote.trim());
        store.addNotification("Application " + app.getId() + " status updated to Rejected.");
        store.addActivityLog(admin.getName(), "Rejected application " + app.getId() + " (" + app.getApplicantName() + ")");
    }

    public ArrayList<AdoptionApplication> getByUser(String userId) {
        ArrayList<AdoptionApplication> mine = new ArrayList<AdoptionApplication>();
        for (int i = 0; i < store.getApplications().size(); i++) {
            AdoptionApplication a = store.getApplications().get(i);
            if (a.getUserId().equals(userId)) {
                mine.add(a);
            }
        }
        return mine;
    }

    public ArrayList<AdoptionApplication> search(String query) {
        return Algorithms.linearSearchApplications(store.getApplications(), query);
    }
}
