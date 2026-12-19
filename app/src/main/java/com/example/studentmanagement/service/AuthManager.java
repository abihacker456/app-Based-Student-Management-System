package com.example.studentmanagement.service;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.studentmanagement.data.SmsRepository;
import com.example.studentmanagement.exception.DuplicateRecordException;
import com.example.studentmanagement.exception.RecordNotFoundException;
import com.example.studentmanagement.model.Role;
import com.example.studentmanagement.model.User;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Handles local sign-in, the current session and role permissions.
 *
 * <p>Accounts live in SharedPreferences. Passwords are stored as salted
 * SHA-256 hashes, never as plain text. This is a class project, so it is
 * deliberately simple compared with a production auth system.
 */
public final class AuthManager {
    private static final String KEY_USERS = "users";
    private static final String KEY_SESSION = "session_user";
    private static final String SALT = "sms-group2-local";

    private static AuthManager instance;

    private final SharedPreferences preferences;
    private final Map<String, User> users = new LinkedHashMap<>();
    private User currentUser;

    public static synchronized AuthManager getInstance(Context context) {
        if (instance == null) {
            instance = new AuthManager(context.getApplicationContext());
        }
        return instance;
    }

    private AuthManager(Context context) {
        preferences = context.getSharedPreferences(SmsRepository.PREFS_NAME, Context.MODE_PRIVATE);
        loadUsers();
        String session = preferences.getString(KEY_SESSION, null);
        if (session != null) {
            currentUser = users.get(session);
        }
    }

    /** Signs in and remembers the session. Throws with a friendly message on failure. */
    public User login(String username, String password) {
        String key = normalizeUsername(username);
        User user = users.get(key);
        String hash = hash(key, password == null ? "" : password);
        if (user == null || !user.getPasswordHash().equals(hash)) {
            throw new IllegalArgumentException("Invalid username or password.");
        }
        currentUser = user;
        preferences.edit().putString(KEY_SESSION, user.getUsername()).apply();
        return user;
    }

    public void logout() {
        currentUser = null;
        preferences.edit().remove(KEY_SESSION).apply();
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public boolean isStudent() {
        return currentUser != null && currentUser.getRole().isStudent();
    }

    public String getLinkedStudentId() {
        return currentUser == null ? null : currentUser.getLinkedStudentId();
    }

    public boolean canManageStudents() {
        return currentUser != null && currentUser.getRole().canManageStudents();
    }

    public boolean canManageCourses() {
        return currentUser != null && currentUser.getRole().canManageCourses();
    }

    public boolean canRecordGrades() {
        return currentUser != null && currentUser.getRole().canRecordGrades();
    }

    public boolean canResetData() {
        return currentUser != null && currentUser.getRole().canResetData();
    }

    public boolean canManageUsers() {
        return currentUser != null && currentUser.getRole().canManageUsers();
    }

    // ------------------------------------------------------------------
    // User administration
    // ------------------------------------------------------------------

    public List<User> getUsers() {
        return new ArrayList<>(users.values());
    }

    public User findUser(String username) {
        return users.get(normalizeUsername(username));
    }

    /** Creates an account. Only reachable from the admin-only user screen. */
    public User addUser(String username, String displayName, Role role,
                        String linkedStudentId, String password) {
        requireCanManageUsers();
        String key = normalizeUsername(username);
        if (key.isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }
        if (key.contains(" ")) {
            throw new IllegalArgumentException("Username cannot contain spaces.");
        }
        if (users.containsKey(key)) {
            throw new DuplicateRecordException(
                    "A user with username " + key + " already exists.");
        }
        if (role == null) {
            throw new IllegalArgumentException("Choose a role.");
        }
        requirePassword(password);
        User user = new User(key, displayName, role, linkedStudentId, hash(key, password));
        users.put(key, user);
        saveUsers();
        return user;
    }

    /** Changes display name, role or student link. Username and password stay unchanged. */
    public User updateUser(String username, String displayName, Role role,
                           String linkedStudentId) {
        requireCanManageUsers();
        String key = normalizeUsername(username);
        User existing = users.get(key);
        if (existing == null) {
            throw new RecordNotFoundException("No user found with username " + username + ".");
        }
        if (role == null) {
            throw new IllegalArgumentException("Choose a role.");
        }
        if (currentUser != null && currentUser.getUsername().equals(key)
                && existing.getRole() != role) {
            throw new IllegalStateException("You cannot change your own role.");
        }
        if (existing.getRole() == Role.ADMIN && role != Role.ADMIN && countAdmins() <= 1) {
            throw new IllegalStateException("The system needs at least one administrator.");
        }

        User updated = new User(key, displayName, role, linkedStudentId,
                existing.getPasswordHash());
        users.put(key, updated);
        if (currentUser != null && currentUser.getUsername().equals(key)) {
            currentUser = updated;
        }
        saveUsers();
        return updated;
    }

    public void changePassword(String username, String newPassword) {
        requireCanManageUsers();
        String key = normalizeUsername(username);
        User existing = users.get(key);
        if (existing == null) {
            throw new RecordNotFoundException("No user found with username " + username + ".");
        }
        requirePassword(newPassword);
        User updated = new User(key, existing.getDisplayName(), existing.getRole(),
                existing.getLinkedStudentId(), hash(key, newPassword));
        users.put(key, updated);
        if (currentUser != null && currentUser.getUsername().equals(key)) {
            currentUser = updated;
        }
        saveUsers();
    }

    public void deleteUser(String username) {
        requireCanManageUsers();
        String key = normalizeUsername(username);
        User existing = users.get(key);
        if (existing == null) {
            throw new RecordNotFoundException("No user found with username " + username + ".");
        }
        if (currentUser != null && currentUser.getUsername().equals(key)) {
            throw new IllegalStateException(
                    "You cannot delete the account you are signed in with.");
        }
        if (existing.getRole() == Role.ADMIN && countAdmins() <= 1) {
            throw new IllegalStateException("The system needs at least one administrator.");
        }
        users.remove(key);
        saveUsers();
    }

    private int countAdmins() {
        int count = 0;
        for (User user : users.values()) {
            if (user.getRole() == Role.ADMIN) {
                count++;
            }
        }
        return count;
    }

    /** Defense in depth: the UI hides these actions, the service also rejects them. */
    private void requireCanManageUsers() {
        if (!canManageUsers()) {
            throw new SecurityException("Only administrators can manage user accounts.");
        }
    }

    private static String normalizeUsername(String username) {
        return username == null ? "" : username.trim().toLowerCase(Locale.ROOT);
    }

    private static void requirePassword(String password) {
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters.");
        }
    }

    // ------------------------------------------------------------------
    // Accounts
    // ------------------------------------------------------------------

    private void loadUsers() {
        String json = preferences.getString(KEY_USERS, null);
        if (json == null) {
            seedDefaultUsers();
            saveUsers();
            return;
        }
        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                JSONObject o = array.getJSONObject(i);
                User user = new User(
                        o.getString("username"),
                        o.optString("displayName", o.getString("username")),
                        Role.valueOf(o.getString("role")),
                        o.optString("linkedStudentId", null),
                        o.getString("passwordHash"));
                users.put(user.getUsername(), user);
            }
        } catch (JSONException | RuntimeException e) {
            users.clear();
            seedDefaultUsers();
            saveUsers();
        }
    }

    private void saveUsers() {
        JSONArray array = new JSONArray();
        for (User user : users.values()) {
            JSONObject o = new JSONObject();
            try {
                o.put("username", user.getUsername());
                o.put("displayName", user.getDisplayName());
                o.put("role", user.getRole().name());
                if (user.getLinkedStudentId() != null) {
                    o.put("linkedStudentId", user.getLinkedStudentId());
                }
                o.put("passwordHash", user.getPasswordHash());
            } catch (JSONException e) {
                throw new IllegalStateException("Could not save user " + user.getUsername(), e);
            }
            array.put(o);
        }
        preferences.edit().putString(KEY_USERS, array.toString()).apply();
    }

    /** Demo accounts, one per stakeholder role. */
    private void seedDefaultUsers() {
        addDefaultUser("admin", "System Administrator", Role.ADMIN, null, "admin123");
        addDefaultUser("registrar", "Registrar Office", Role.REGISTRAR, null, "registrar123");
        addDefaultUser("instructor", "Dr. Tadesse", Role.INSTRUCTOR, null, "instructor123");
        addDefaultUser("student", "Abebe Kebede", Role.STUDENT, "S001", "student123");
    }

    private void addDefaultUser(String username, String displayName, Role role,
                                String linkedStudentId, String password) {
        users.put(username, new User(username, displayName, role, linkedStudentId,
                hash(username, password)));
    }

    private static String hash(String username, String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest((username + ":" + password + ":" + SALT)
                    .getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(bytes.length * 2);
            for (byte b : bytes) {
                hex.append(Character.forDigit((b >> 4) & 0xF, 16));
                hex.append(Character.forDigit(b & 0xF, 16));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }
}
