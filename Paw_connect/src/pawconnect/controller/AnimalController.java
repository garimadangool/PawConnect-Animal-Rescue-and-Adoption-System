package pawconnect.controller;

import java.util.ArrayList;
import pawconnect.data.Algorithms;
import pawconnect.data.DataStore;
import pawconnect.model.Animal;

public class AnimalController {
    private final DataStore store;

    public AnimalController(DataStore store) {
        this.store = store;
    }

    public String nextAnimalId() {
        ArrayList<String> ids = new ArrayList<String>();
        for (int i = 0; i < store.getAnimals().size(); i++) {
            ids.add(store.getAnimals().get(i).getId());
        }
        return store.generateNextId("ANM", ids, 43);
    }

    public ArrayList<Animal> getAllAnimals() {
        return store.getAnimals();
    }

    public ArrayList<Animal> searchSmart(String query) {
        return Algorithms.smartSearchAnimals(store.getAnimals(), query);
    }

    public ArrayList<Animal> sortAnimals(
            ArrayList<Animal> list, String field, String algorithm, boolean ascending) {
        if ("selection".equalsIgnoreCase(algorithm)) {
            return Algorithms.selectionSortAnimals(list, field, ascending);
        }
        return Algorithms.bubbleSortAnimals(list, field, ascending);
    }

    private int parseAndValidateAge(String ageText) {
        if (ageText == null || ageText.trim().isEmpty()) {
            throw new IllegalArgumentException("Animal age cannot be empty.");
        }
        int age;
        try {
            age = Integer.parseInt(ageText.trim());
        } catch (NumberFormatException ex) {
            throw new NumberFormatException("Animal age must be a whole number (digits only).");
        }
        if (age < 0 || age > 40) {
            throw new IllegalArgumentException("Animal age must be between 0 and 40 years.");
        }
        return age;
    }

    private void validateCommonFields(String id, String name, String species, String breed,
            String gender, String date, String desc) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Animal ID cannot be empty (example: ANM-043).");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Animal name cannot be empty.");
        }
        if (species == null || species.trim().isEmpty()) {
            throw new IllegalArgumentException("Species must be selected.");
        }
        if (breed == null || breed.trim().isEmpty()) {
            throw new IllegalArgumentException("Breed cannot be empty.");
        }
        if (gender == null || gender.trim().isEmpty()) {
            throw new IllegalArgumentException("Gender must be selected.");
        }
        if (!DataStore.isValidDate(date)) {
            throw new IllegalArgumentException("Rescue date must be valid in YYYY-MM-DD format (e.g., 2026-12-01).");
        }
        if (desc == null || desc.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter a short description of the animal.");
        }
    }

    public Animal addAnimal(
            String id, String name, String species, String breed, String ageText,
            String gender, String rescueDate, String status, String imagePath,
            String healthSummary, String description, String actor) {
        validateCommonFields(id, name, species, breed, gender, rescueDate, description);
        int age = parseAndValidateAge(ageText);

        String cleanId = id.trim().toUpperCase();
        if (Algorithms.binarySearchAnimalById(store.getAnimals(), cleanId) != null) {
            throw new IllegalArgumentException("Duplicate Animal ID \"" + cleanId + "\". Each animal ID must be unique.");
        }

        Animal animal = new Animal(
                cleanId, name.trim(), species, breed.trim(), age, gender,
                description.trim(), rescueDate.trim(), status, imagePath,
                (healthSummary == null || healthSummary.trim().isEmpty()) ? "Intake health check recorded." : healthSummary.trim());
        animal.addStatusHistory(DataStore.nowTimestamp() + " | " + status + " — Registered by " + actor + ".");

        store.getAnimals().add(0, animal);
        store.getRecentlyAddedQueue().offer(animal);
        store.addActivityLog(actor, "Registered animal " + cleanId + " (" + animal.getName() + ")");
        return animal;
    }

    public void updateAnimal(
            Animal existing, String name, String species, String breed, String ageText,
            String gender, String rescueDate, String newStatus, String imagePath,
            String healthSummary, String description, String statusNote, String actor) {
        validateCommonFields(existing.getId(), name, species, breed, gender, rescueDate, description);
        int age = parseAndValidateAge(ageText);

        String oldStatus = existing.getStatus();
        existing.setName(name.trim());
        existing.setSpecies(species);
        existing.setBreed(breed.trim());
        existing.setAge(age);
        existing.setGender(gender);
        existing.setRescueDate(rescueDate.trim());
        existing.setImagePath(imagePath);
        existing.setHealthSummary((healthSummary == null) ? "" : healthSummary.trim());
        existing.setDescription(description.trim());

        if (!oldStatus.equals(newStatus)) {
            existing.setStatus(newStatus);
            String note = (statusNote == null || statusNote.trim().isEmpty())
                    ? "Changed from " + oldStatus + " to " + newStatus
                    : statusNote.trim();
            existing.addStatusHistory(DataStore.nowTimestamp() + " | " + newStatus + " — " + note);
        }
        store.addActivityLog(actor, "Updated animal " + existing.getId() + " (" + existing.getName() + ")");
    }

    public Animal deleteAnimal(String animalId, String actor) {
        Animal target = Algorithms.binarySearchAnimalById(store.getAnimals(), animalId);
        if (target == null) {
            throw new IllegalArgumentException("Animal record not found: " + animalId);
        }
        store.getAnimals().remove(target);
        store.getRecentlyAddedQueue().remove(target);
        store.getDeletedAnimalsStack().push(target);
        store.addActivityLog(actor, "Deleted " + target.getId() + " (" + target.getName() + ") — pushed to Undo Stack");
        return target;
    }

    public Animal restoreLastDeleted(String actor) {
        if (store.getDeletedAnimalsStack().isEmpty()) {
            throw new IllegalArgumentException("No deleted animals available to restore (Stack is empty).");
        }
        Animal restored = store.getDeletedAnimalsStack().pop();
        store.getAnimals().add(0, restored);
        store.getRecentlyAddedQueue().offer(restored);
        store.addActivityLog(actor, "Restored " + restored.getId() + " (" + restored.getName() + ") from Undo Stack");
        return restored;
    }
}
