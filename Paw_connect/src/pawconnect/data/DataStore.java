package pawconnect.data;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Stack;
import pawconnect.model.AdoptionApplication;
import pawconnect.model.Animal;
import pawconnect.model.LostFoundReport;
import pawconnect.model.RescueCase;
import pawconnect.model.User;

public class DataStore {
    public static final String[] SPECIES_OPTIONS = {"Dog", "Cat", "Rabbit", "Bird", "Other"};
    public static final String[] GENDER_OPTIONS = {"Male", "Female", "Unknown"};
    public static final String[] ANIMAL_STATUSES = {"Rescued", "Under Treatment", "Available", "Adopted"};
    public static final String[] LOST_FOUND_STATUSES = {"Submitted", "Under Review", "Resolved", "Closed"};
    public static final String[] RESCUE_STATUSES = {
        "Reported", "Under Review", "Rescue in Progress", "Rescued", "Closed"
    };
    public static final String[] RESPONDER_OPTIONS = {
        "Unassigned", "Officer M. Reed", "Dr. S. Khan", "Volunteer Team A", "Volunteer Team B"
    };

    private final ArrayList<Animal> animals = new ArrayList<Animal>();
    private final ArrayList<User> users = new ArrayList<User>();
    private final ArrayList<AdoptionApplication> applications = new ArrayList<AdoptionApplication>();
    private final ArrayList<LostFoundReport> lostFoundReports = new ArrayList<LostFoundReport>();
    private final ArrayList<RescueCase> rescueCases = new ArrayList<RescueCase>();
    private final ArrayList<String> activityLogs = new ArrayList<String>();
    private final ArrayList<String> notifications = new ArrayList<String>();

    private final Queue<Animal> recentlyAddedQueue = new LinkedList<Animal>();

    private final Stack<Animal> deletedAnimalsStack = new Stack<Animal>();

    public DataStore() {
        this(true);
    }

    public DataStore(boolean loadSamples) {
        if (loadSamples) {
            loadSampleData();
        }
    }

    public void clearAll() {
        animals.clear();
        users.clear();
        applications.clear();
        lostFoundReports.clear();
        rescueCases.clear();
        activityLogs.clear();
        notifications.clear();
        recentlyAddedQueue.clear();
        deletedAnimalsStack.clear();
    }

    public void resetToSampleData() {
        clearAll();
        loadSampleData();
    }

    private void loadSampleData() {
        Animal bramble = new Animal(
                "ANM-042", "Bramble", "Dog", "Labrador Mix", 2, "Male",
                "Calm, house-trained, and gentle with children. Fully vaccinated and microchipped.",
                "2026-12-01", "Available", "resources/images/bramble.jpg",
                "Vaccinated, microchipped, neutered. Passed full mobility and dental check.");
        bramble.addStatusHistory("2026-12-01 09:20 | Rescued — Brought in from Greenway Park patrol.");
        bramble.addStatusHistory("2026-12-02 14:10 | Under Treatment — Vaccination panel and microchipping.");
        bramble.addStatusHistory("2026-12-05 11:00 | Available — Cleared by Dr. Elena Vance for adoption.");

        Animal willow = new Animal(
                "ANM-041", "Willow", "Cat", "Domestic Shorthair", 3, "Female",
                "Affectionate indoor companion who enjoys quiet sunlit rooms. Spayed and vaccinated.",
                "2026-11-28", "Available", "resources/images/willow.jpg",
                "Spayed, FVRCP vaccinated, flea/worm treated. Calm indoor temperament.");
        willow.addStatusHistory("2026-11-28 16:40 | Rescued — Surrendered safely by local resident.");
        willow.addStatusHistory("2026-12-01 10:15 | Available — Completed intake quarantine and cleared.");

        Animal clover = new Animal(
                "ANM-040", "Clover", "Dog", "Beagle Mix", 1, "Female",
                "Gentle and curious young dog rescued from a rural shelter. Up to date on vaccines.",
                "2026-11-25", "Available", "resources/images/clover.jpg",
                "Booster vaccines current, parasite-free, thrives with gentle leash walks.");
        clover.addStatusHistory("2026-11-25 12:00 | Rescued — Transferred from rural welfare partner.");
        clover.addStatusHistory("2026-11-26 09:30 | Under Treatment — Routine puppy booster.");
        clover.addStatusHistory("2026-11-29 15:20 | Available — Ready for responsible adoption.");

        Animal jasper = new Animal(
                "ANM-039", "Jasper", "Cat", "Ragdoll Mix", 4, "Male",
                "Soft-natured fluffy cat recovering comfortably from a minor paw sprain at the clinic.",
                "2026-12-10", "Under Treatment", "resources/images/jasper.jpg",
                "Under vet supervision for mild front paw recovery. Follow-up scheduled.");
        jasper.addStatusHistory("2026-12-10 18:05 | Rescued — Found limping behind Cedar Avenue shops.");
        jasper.addStatusHistory("2026-12-11 08:45 | Under Treatment — Wrapped paw; rest and antibiotics.");

        Animal pippin = new Animal(
                "ANM-038", "Pippin", "Rabbit", "Lop Eared", 1, "Female",
                "Quiet lop-eared rabbit comfortable with gentle handling and fresh leafy greens.",
                "2026-11-16", "Available", "resources/images/pippin.jpg",
                "Dental check normal, healthy weight, litter-trained enclosure habits.");
        pippin.addStatusHistory("2026-11-16 11:30 | Rescued — Rehomed safely from overcrowded hutch.");
        pippin.addStatusHistory("2026-11-20 13:00 | Available — Cleared for indoor rabbit home.");

        Animal milo = new Animal(
                "ANM-037", "Milo", "Cat", "Ginger Shorthair", 2, "Male",
                "Friendly ginger tabby who loves sunny window perches. Successfully placed with an adopter.",
                "2026-10-18", "Adopted", "resources/images/milo.jpg",
                "Vaccinated, neutered, microchipped prior to adoption placement.");
        milo.addStatusHistory("2026-10-18 10:00 | Rescued — Rescued from construction yard.");
        milo.addStatusHistory("2026-10-24 14:00 | Available — Health check complete.");
        milo.addStatusHistory("2026-11-22 11:05 | Adopted — Adopted by Hannah Patel (APP-098).");

        animals.add(bramble);
        animals.add(willow);
        animals.add(clover);
        animals.add(jasper);
        animals.add(pippin);
        animals.add(milo);

        recentlyAddedQueue.offer(pippin);
        recentlyAddedQueue.offer(clover);
        recentlyAddedQueue.offer(willow);
        recentlyAddedQueue.offer(bramble);
        recentlyAddedQueue.offer(jasper);

        users.add(new User("USR-001", "Hannah Patel", "hannah.patel@mail.uk", "user123",
                "+44 7700 900124", "14 Maple Crescent, Cambridge", "USER", true, "2026-09-02"));
        users.add(new User("USR-002", "Liam Brooks", "liam.brooks@mail.uk", "user123",
                "+44 7700 900458", "29 River Lane, Oxford", "USER", true, "2026-10-11"));
        users.add(new User("ADM-001", "Dr. Elena Vance", "elena.vance@pawconnect.org", "admin123",
                "+44 20 7946 0321", "PawConnect Main Shelter, London", "ADMIN", true, "2026-01-15"));

        applications.add(new AdoptionApplication(
                "APP-105", "ANM-040", "USR-002", "Liam Brooks", "liam.brooks@mail.uk",
                "+44 7700 900458", "29 River Lane, Oxford",
                "Ground-floor apartment with nearby park access",
                "Previously raised a Cavalier Spaniel for 8 years",
                "Looking for a calm young companion for daily morning walks.",
                "2026-12-22", "Pending", ""));
        applications.add(new AdoptionApplication(
                "APP-104", "ANM-042", "USR-001", "Hannah Patel", "hannah.patel@mail.uk",
                "+44 7700 900124", "14 Maple Crescent, Cambridge",
                "Detached house with enclosed back garden",
                "Experienced dog and cat adopter",
                "Quiet family home with secure garden and plenty of time for training.",
                "2026-12-20", "Pending", ""));
        applications.add(new AdoptionApplication(
                "APP-098", "ANM-037", "USR-001", "Hannah Patel", "hannah.patel@mail.uk",
                "+44 7700 900124", "14 Maple Crescent, Cambridge",
                "Detached house with sunroom", "Raised two indoor cats previously",
                "Offering a peaceful indoor home for Milo.",
                "2026-11-19", "Approved", "Home environment verified. Collection completed."));
        applications.add(new AdoptionApplication(
                "APP-076", "ANM-041", "USR-001", "Hannah Patel", "hannah.patel@mail.uk",
                "+44 7700 900124", "14 Maple Crescent, Cambridge",
                "Previous flat during relocation", "Experienced pet owner",
                "Interested in adopting Willow before home move.",
                "2026-09-14", "Rejected", "Deferred until relocation completed; welcome to re-apply."));

        lostFoundReports.add(new LostFoundReport(
                "LFR-019", "USR-001", "Found", "Unknown", "Cat · Grey Tabby",
                "Friendly grey tabby wearing a faded blue collar found under porch steps.",
                "Elm Street, Cambridge", "2026-12-15", "+44 7700 900124",
                "resources/images/willow.jpg", "2026-12-15", "Under Review"));
        lostFoundReports.add(new LostFoundReport(
                "LFR-018", "USR-002", "Lost", "Barnaby", "Dog · Golden Cocker Spaniel",
                "Slipped lead during evening jog. Microchipped and responds to his name.",
                "Victoria Park East Gate", "2026-12-08", "+44 7700 900458",
                "", "2026-12-08", "Submitted"));

        rescueCases.add(new RescueCase(
                "RES-042", "USR-001", "Dog",
                "Injured stray dog limping gently near the south pond bench.",
                "Oakwood Park, South Entrance", "2026-12-23", "+44 7700 900124",
                "Officer M. Reed", "Rescue in Progress", "2026-12-24"));
        rescueCases.add(new RescueCase(
                "RES-041", "USR-002", "Cat",
                "Small shivering kitten sheltered inside box behind bakery alleyway.",
                "18 Station Road, Alleyway B", "2026-12-10", "+44 7700 900458",
                "Dr. S. Khan", "Rescued", "2026-12-11"));
        rescueCases.add(new RescueCase(
                "RES-040", "USR-001", "Rabbit",
                "Domestic rabbit spotted wandering along quiet cycle path.",
                "Mill Creek Path", "2026-11-16", "+44 7700 900124",
                "Volunteer Team A", "Closed", "2026-11-17"));

        activityLogs.add("2026-12-24 09:38 | Assigned RES-042 to Officer M. Reed (Dr. Elena Vance)");
        activityLogs.add("2026-12-10 18:10 | Registered animal ANM-039 (Jasper) — Under Treatment");
        activityLogs.add("2026-12-01 16:10 | Registered animal ANM-042 (Bramble)");
        activityLogs.add("2026-11-22 11:05 | Approved APP-098 (Milo -> Hannah Patel)");

        notifications.add("2026-12-24 09:40 | Rescue team dispatched for RES-042 (Officer M. Reed en route).");
        notifications.add("2026-12-20 14:15 | Application APP-104 for Bramble is pending shelter review.");
        notifications.add("2026-11-22 11:05 | Application APP-098 for Milo was approved.");
    }

    public ArrayList<Animal> getAnimals() { return animals; }
    public ArrayList<User> getUsers() { return users; }
    public ArrayList<AdoptionApplication> getApplications() { return applications; }
    public ArrayList<LostFoundReport> getLostFoundReports() { return lostFoundReports; }
    public ArrayList<RescueCase> getRescueCases() { return rescueCases; }
    public ArrayList<String> getActivityLogs() { return activityLogs; }
    public ArrayList<String> getNotifications() { return notifications; }
    public Queue<Animal> getRecentlyAddedQueue() { return recentlyAddedQueue; }
    public Stack<Animal> getDeletedAnimalsStack() { return deletedAnimalsStack; }

    public void addActivityLog(String actor, String message) {
        String entry = nowTimestamp() + " | " + message + " (" + actor + ")";
        activityLogs.add(0, entry);
    }

    public void addNotification(String message) {
        notifications.add(0, nowTimestamp() + " | " + message);
    }

    public static String todayDate() {
        return LocalDate.now().toString();
    }

    public static String nowTimestamp() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    public static boolean isValidDate(String dateStr) {
        if (dateStr == null || !dateStr.trim().matches("^\\d{4}-\\d{2}-\\d{2}$")) {
            return false;
        }
        try {
            LocalDate parsed = LocalDate.parse(dateStr.trim());
            int year = parsed.getYear();
            return year >= 2000 && year <= 2030;
        } catch (DateTimeParseException ex) {
            return false;
        }
    }

    public static boolean isWithinLastDays(String dateStr, int days) {
        try {
            LocalDate date = LocalDate.parse(dateStr.trim());
            long diff = ChronoUnit.DAYS.between(date, LocalDate.now());
            return diff >= -7 && diff <= days;
        } catch (Exception ex) {
            return false;
        }
    }

    public String getAnimalNameById(String animalId) {
        Animal found = Algorithms.binarySearchAnimalById(animals, animalId);
        return (found != null) ? found.getName() : animalId;
    }

    public int countAnimalsByStatus(String status) {
        int count = 0;
        for (int i = 0; i < animals.size(); i++) {
            if (animals.get(i).getStatus().equalsIgnoreCase(status)) {
                count++;
            }
        }
        return count;
    }

    public int countPendingApplications() {
        int count = 0;
        for (int i = 0; i < applications.size(); i++) {
            if ("Pending".equalsIgnoreCase(applications.get(i).getStatus())) {
                count++;
            }
        }
        return count;
    }

    public int countOpenRescues() {
        int count = 0;
        for (int i = 0; i < rescueCases.size(); i++) {
            String s = rescueCases.get(i).getStatus();
            if (!"Closed".equalsIgnoreCase(s) && !"Rescued".equalsIgnoreCase(s)) {
                count++;
            }
        }
        return count;
    }

    public int countRescuesInDays(int days) {
        int count = 0;
        for (int i = 0; i < rescueCases.size(); i++) {
            if (isWithinLastDays(rescueCases.get(i).getReportedDate(), days)) {
                count++;
            }
        }
        return count;
    }

    public int countAdoptionsInDays(int days) {
        int count = 0;
        for (int i = 0; i < applications.size(); i++) {
            AdoptionApplication app = applications.get(i);
            if ("Approved".equalsIgnoreCase(app.getStatus())
                    && isWithinLastDays(app.getSubmittedDate(), days)) {
                count++;
            }
        }
        return count;
    }

    public String generateNextId(String prefix, ArrayList<String> existingIds, int startNum) {
        int max = startNum - 1;
        for (int i = 0; i < existingIds.size(); i++) {
            String id = existingIds.get(i);
            if (id.startsWith(prefix + "-")) {
                try {
                    int n = Integer.parseInt(id.substring(prefix.length() + 1));
                    if (n > max) {
                        max = n;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return String.format("%s-%03d", prefix, max + 1);
    }

    public File exportAnimalsToCsv(File destination) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(destination))) {
            writer.write("Animal ID,Name,Species,Breed,Age,Gender,Rescue Date,Status");
            writer.newLine();
            for (int i = 0; i < animals.size(); i++) {
                Animal a = animals.get(i);
                writer.write(escapeCsv(a.getId()) + ","
                        + escapeCsv(a.getName()) + ","
                        + escapeCsv(a.getSpecies()) + ","
                        + escapeCsv(a.getBreed()) + ","
                        + a.getAge() + ","
                        + escapeCsv(a.getGender()) + ","
                        + escapeCsv(a.getRescueDate()) + ","
                        + escapeCsv(a.getStatus()));
                writer.newLine();
            }
        }
        return destination;
    }

    private String escapeCsv(String value) {
        if (value == null) return "\"\"";
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
