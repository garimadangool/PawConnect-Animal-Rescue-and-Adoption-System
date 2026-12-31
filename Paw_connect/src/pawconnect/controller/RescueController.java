package pawconnect.controller;

import java.util.ArrayList;
import pawconnect.data.Algorithms;
import pawconnect.data.DataStore;
import pawconnect.model.RescueCase;
import pawconnect.model.User;

public class RescueController {
    private final DataStore store;

    public RescueController(DataStore store) {
        this.store = store;
    }

    public RescueCase submitRescue(
            User user, String animalType, String description,
            String location, String reportedDate, String contactInfo) {
        if (animalType == null || animalType.trim().isEmpty()) {
            throw new IllegalArgumentException("Animal type is required.");
        }
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Situation description cannot be empty.");
        }
        if (location == null || location.trim().isEmpty()) {
            throw new IllegalArgumentException("Location must be provided.");
        }
        if (!DataStore.isValidDate(reportedDate)) {
            throw new IllegalArgumentException("Date must be valid in YYYY-MM-DD format.");
        }
        if (contactInfo == null || contactInfo.trim().isEmpty()) {
            throw new IllegalArgumentException("Contact information is required.");
        }

        ArrayList<String> ids = new ArrayList<String>();
        for (int i = 0; i < store.getRescueCases().size(); i++) {
            ids.add(store.getRescueCases().get(i).getId());
        }
        String id = store.generateNextId("RES", ids, 43);

        RescueCase rc = new RescueCase(
                id, user.getId(), animalType.trim(), description.trim(),
                location.trim(), reportedDate.trim(), contactInfo.trim(),
                "Unassigned", "Reported", DataStore.todayDate());
        store.getRescueCases().add(0, rc);
        store.addNotification("New rescue case " + id + " reported at " + location.trim() + ".");
        store.addActivityLog(user.getName(), "Submitted rescue case " + id + " (" + location.trim() + ")");
        return rc;
    }

    public void updateCase(RescueCase rc, String status, String assignedTo, String actor, User admin) {
        if (admin == null || !"ADMIN".equalsIgnoreCase(admin.getRole())) {
            throw new IllegalArgumentException("Only administrators can update rescue cases.");
        }
        boolean valid = false;
        for (int i = 0; i < DataStore.RESCUE_STATUSES.length; i++) {
            if (DataStore.RESCUE_STATUSES[i].equalsIgnoreCase(status)) {
                valid = true;
                break;
            }
        }
        if (!valid) {
            throw new IllegalArgumentException("Invalid rescue case status: " + status);
        }
        rc.setStatus(status);
        rc.setAssignedTo(assignedTo);
        rc.setUpdatedDate(DataStore.todayDate());
        store.addNotification("Rescue case " + rc.getId() + " updated to " + status + " (" + assignedTo + ").");
        store.addActivityLog(actor, "Updated " + rc.getId() + " -> " + status + " (" + assignedTo + ")");
    }

    public ArrayList<RescueCase> getByUser(String userId) {
        ArrayList<RescueCase> mine = new ArrayList<RescueCase>();
        ArrayList<RescueCase> all = store.getRescueCases();
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getUserId().equalsIgnoreCase(userId)) {
                mine.add(all.get(i));
            }
        }
        return mine;
    }

    public ArrayList<RescueCase> search(String query) {
        return Algorithms.linearSearchRescues(store.getRescueCases(), query);
    }
}
