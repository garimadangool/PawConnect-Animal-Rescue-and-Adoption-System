package pawconnect.controller;

import java.util.ArrayList;
import pawconnect.data.Algorithms;
import pawconnect.data.DataStore;
import pawconnect.model.LostFoundReport;
import pawconnect.model.User;

public class LostFoundController {
    private final DataStore store;

    public LostFoundController(DataStore store) {
        this.store = store;
    }

    public LostFoundReport submitReport(
            User user, String type, String animalName, String typeBreed,
            String description, String location, String eventDate,
            String contactInfo, String imagePath) {
        if (typeBreed == null || typeBreed.trim().isEmpty()) {
            throw new IllegalArgumentException("Animal type or breed is required.");
        }
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Description cannot be empty.");
        }
        if (location == null || location.trim().isEmpty()) {
            throw new IllegalArgumentException("Location must be provided.");
        }
        if (!DataStore.isValidDate(eventDate)) {
            throw new IllegalArgumentException("Date must be valid in YYYY-MM-DD format.");
        }
        if (contactInfo == null || contactInfo.trim().isEmpty()) {
            throw new IllegalArgumentException("Contact information is required.");
        }

        ArrayList<String> ids = new ArrayList<String>();
        for (int i = 0; i < store.getLostFoundReports().size(); i++) {
            ids.add(store.getLostFoundReports().get(i).getId());
        }
        String id = store.generateNextId("LFR", ids, 20);
        String nameVal = ("Lost".equalsIgnoreCase(type) && animalName != null && !animalName.trim().isEmpty())
                ? animalName.trim() : "Unknown";

        LostFoundReport report = new LostFoundReport(
                id, user.getId(), type, nameVal, typeBreed.trim(),
                description.trim(), location.trim(), eventDate.trim(),
                contactInfo.trim(), (imagePath == null) ? "" : imagePath.trim(),
                DataStore.todayDate(), "Submitted");
        store.getLostFoundReports().add(0, report);
        store.addActivityLog(user.getName(), "Submitted " + type + " report " + id + " (" + location.trim() + ")");
        return report;
    }

    public void updateStatus(LostFoundReport report, String status, String actor, User admin) {
        if (admin == null || !"ADMIN".equalsIgnoreCase(admin.getRole())) {
            throw new IllegalArgumentException("Only administrators can update report statuses.");
        }
        boolean valid = false;
        for (int i = 0; i < DataStore.LOST_FOUND_STATUSES.length; i++) {
            if (DataStore.LOST_FOUND_STATUSES[i].equalsIgnoreCase(status)) {
                valid = true;
                break;
            }
        }
        if (!valid) {
            throw new IllegalArgumentException("Invalid Lost & Found status: " + status);
        }
        report.setStatus(status);
        store.addActivityLog(actor, "Updated " + report.getId() + " status to " + status);
    }

    public ArrayList<LostFoundReport> getByUser(String userId) {
        ArrayList<LostFoundReport> mine = new ArrayList<LostFoundReport>();
        ArrayList<LostFoundReport> all = store.getLostFoundReports();
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getUserId().equalsIgnoreCase(userId)) {
                mine.add(all.get(i));
            }
        }
        return mine;
    }

    public ArrayList<LostFoundReport> search(String query) {
        return Algorithms.linearSearchLostFound(store.getLostFoundReports(), query);
    }
}
