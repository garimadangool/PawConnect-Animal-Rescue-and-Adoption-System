package pawconnect.model;

import java.util.LinkedList;

public class Animal {
    private String id;
    private String name;
    private String species;
    private String breed;
    private int age;
    private String gender;
    private String description;
    private String rescueDate;
    private String status;
    private String imagePath;
    private String healthSummary;

    private LinkedList<String> statusHistory;

    public Animal(
            String id,
            String name,
            String species,
            String breed,
            int age,
            String gender,
            String description,
            String rescueDate,
            String status,
            String imagePath,
            String healthSummary) {
        if (age < 0) {
            throw new IllegalArgumentException("Animal age cannot be negative.");
        }
        this.id = id;
        this.name = name;
        this.species = species;
        this.breed = breed;
        this.age = age;
        this.gender = gender;
        this.description = description;
        this.rescueDate = rescueDate;
        this.status = status;
        this.imagePath = imagePath;
        this.healthSummary = healthSummary;
        this.statusHistory = new LinkedList<String>();
    }

    public void addStatusHistory(String entry) {
        statusHistory.addLast(entry);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSpecies() {
        return species;
    }

    public void setSpecies(String species) {
        this.species = species;
    }

    public String getBreed() {
        return breed;
    }

    public void setBreed(String breed) {
        this.breed = breed;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        if (age < 0) {
            throw new IllegalArgumentException("Animal age cannot be negative.");
        }
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getRescueDate() {
        return rescueDate;
    }

    public void setRescueDate(String rescueDate) {
        this.rescueDate = rescueDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public String getHealthSummary() {
        return healthSummary;
    }

    public void setHealthSummary(String healthSummary) {
        this.healthSummary = healthSummary;
    }

    public LinkedList<String> getStatusHistory() {
        return statusHistory;
    }

    @Override
    public String toString() {
        return id + " - " + name + " (" + species + ", " + status + ")";
    }
}
