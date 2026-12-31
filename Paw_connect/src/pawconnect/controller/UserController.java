package pawconnect.controller;

import java.util.ArrayList;
import java.util.regex.Pattern;
import pawconnect.data.Algorithms;
import pawconnect.data.DataStore;
import pawconnect.model.User;

public class UserController {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private final DataStore store;

    public UserController(DataStore store) {
        this.store = store;
    }

    public User login(String email, String password) {
        if (email == null || email.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Please enter both email address and password.");
        }
        String cleanEmail = email.trim().toLowerCase();
        for (int i = 0; i < store.getUsers().size(); i++) {
            User u = store.getUsers().get(i);
            if (u.getEmail().toLowerCase().equals(cleanEmail) && u.getPassword().equals(password)) {
                if (!u.isActive()) {
                    throw new IllegalArgumentException("This account is suspended. Contact the administrator.");
                }
                return u;
            }
        }
        throw new IllegalArgumentException("Invalid email or password.");
    }

    private void validateUserFields(String name, String email, String phone) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Full name cannot be empty.");
        }
        if (email == null || !EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new IllegalArgumentException("Please enter a valid email address (e.g., name@mail.com).");
        }
        String digits = (phone == null) ? "" : phone.replaceAll("\\D", "");
        if (phone == null || digits.length() < 7 || phone.matches(".*[A-Za-z]+.*")) {
            throw new IllegalArgumentException("Phone number must contain at least 7 digits and no letters.");
        }
    }

    public User register(String name, String email, String phone, String address, String password, String confirmPassword) {
        validateUserFields(name, email, phone);
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters long.");
        }
        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException("Passwords do not match.");
        }
        String cleanEmail = email.trim().toLowerCase();
        for (int i = 0; i < store.getUsers().size(); i++) {
            if (store.getUsers().get(i).getEmail().toLowerCase().equals(cleanEmail)) {
                throw new IllegalArgumentException("An account with that email already exists.");
            }
        }

        ArrayList<String> ids = new ArrayList<String>();
        for (int i = 0; i < store.getUsers().size(); i++) {
            ids.add(store.getUsers().get(i).getId());
        }
        String newId = store.generateNextId("USR", ids, 3);
        User newUser = new User(
                newId, name.trim(), email.trim(), password, phone.trim(),
                (address == null) ? "" : address.trim(), "USER", true, DataStore.todayDate());
        store.getUsers().add(newUser);
        store.addActivityLog(newUser.getName(), "Registered new user account " + newId);
        return newUser;
    }

    public void updateUser(User target, String name, String email, String phone, String address, String actor) {
        validateUserFields(name, email, phone);
        String cleanEmail = email.trim().toLowerCase();
        for (int i = 0; i < store.getUsers().size(); i++) {
            User other = store.getUsers().get(i);
            if (other != target && other.getEmail().toLowerCase().equals(cleanEmail)) {
                throw new IllegalArgumentException("Another account already uses that email address.");
            }
        }
        target.setName(name.trim());
        target.setEmail(email.trim());
        target.setPhone(phone.trim());
        target.setAddress((address == null) ? "" : address.trim());
        store.addActivityLog(actor, "Updated user profile " + target.getId() + " (" + target.getName() + ")");
    }

    public void toggleActive(User target, User admin) {
        if (admin == null || !"ADMIN".equalsIgnoreCase(admin.getRole())) {
            throw new IllegalArgumentException("Only administrators can suspend or activate accounts.");
        }
        if (target.getId().equals(admin.getId())) {
            throw new IllegalArgumentException("You cannot suspend the currently signed-in admin account.");
        }
        boolean next = !target.isActive();
        target.setActive(next);
        store.addActivityLog(admin.getName(),
                (next ? "Activated" : "Suspended") + " user account " + target.getId() + " (" + target.getName() + ")");
    }

    public ArrayList<User> searchUsers(String query) {
        return Algorithms.linearSearchUsers(store.getUsers(), query);
    }
}
