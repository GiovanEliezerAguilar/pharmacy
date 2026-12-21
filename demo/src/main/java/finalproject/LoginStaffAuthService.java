package finalproject;

import java.time.LocalDate;
import java.util.*;

public final class LoginStaffAuthService {

    private static final String MANAGER_ID = "E001";
    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final long LOCKOUT_MILLIS = 60_000L;
    private static final Map<String, StaffAccount> USERS = new LinkedHashMap<>();
    private static final Map<String, AttemptState> LOGIN_ATTEMPTS = new HashMap<>();
    private static final AttemptState REGISTRATION_ATTEMPTS = new AttemptState();

    
    static {
        USERS.put("Manager", new StaffAccount("Manager", "Manager", "password123",
            "Staff Leader", "Full Time", "example@gmail.com", "09278887131", "Mall Of Asia, Coral Street, Philippines", LocalDate.of(2023, 1, 1)));
        USERS.put("Staff", new StaffAccount("Staff", "Staff", "password123",
            "Not provided", "Not provided", "Not provided", "Not specified", "Not provided", LocalDate.of(2023, 1, 1)));
    }

    private LoginStaffAuthService() {
    }

    public static boolean login(String username, String password) {
        if (username == null || password == null) {
            return false;
        }

        String normalizedUsername = normalize(username);
        AttemptState attempts = LOGIN_ATTEMPTS.computeIfAbsent(
                normalizedUsername, key -> new AttemptState());
        if (isLocked(attempts)) {
            return false;
        }

        StaffAccount account = USERS.get(normalizedUsername);
        if (account != null && account.password.equals(password)) {
            attempts.reset();
            return true;
        }

        recordFailure(attempts);
        return false;
    }

        public static boolean registerStaff(String managerId, String fullName,
            String username, String password) {
        return registerStaffWithResult(managerId, fullName, username, password)
            == RegistrationResult.SUCCESS;
        }

        public static RegistrationResult registerStaffWithResult(String managerId, String fullName,
            String username, String password) {
        if (getRegistrationLockoutSeconds() > 0) {
            return RegistrationResult.LOCKED;
        }

        if (!isManagerIdValid(managerId)) {
            recordFailure(REGISTRATION_ATTEMPTS);
            return getRegistrationLockoutSeconds() > 0
                    ? RegistrationResult.LOCKED
                    : RegistrationResult.INVALID_MANAGER_ID;
        }

        REGISTRATION_ATTEMPTS.reset();
        if (fullName == null || !fullName.trim().matches("[\\p{L}][\\p{L}\\p{M} .'-]{1,59}")) {
            return RegistrationResult.INVALID_FULL_NAME;
        }

        String normalizedUsername = normalize(username);
        if (username == null || !normalizedUsername.matches("[A-Za-z0-9._-]{3,30}")) {
            return RegistrationResult.INVALID_USERNAME;
        }
        if (password == null || password.isBlank() || password.length() > 128) {
            return RegistrationResult.INVALID_PASSWORD;
        }

        if (USERS.containsKey(normalizedUsername)) {
            return RegistrationResult.USERNAME_TAKEN;
        }

        USERS.put(normalizedUsername,
                new StaffAccount(normalize(fullName), "Staff", password));
        return RegistrationResult.SUCCESS;
    }

    public static long getLoginLockoutSeconds(String username) {
        AttemptState attempts = LOGIN_ATTEMPTS.get(normalize(username));
        return attempts == null ? 0 : remainingLockoutSeconds(attempts);
    }

    public static long getRegistrationLockoutSeconds() {
        return remainingLockoutSeconds(REGISTRATION_ATTEMPTS);
    }

    private static boolean isLocked(AttemptState attempts) {
        return remainingLockoutSeconds(attempts) > 0;
    }

    private static long remainingLockoutSeconds(AttemptState attempts) {
        long remaining = attempts.lockedUntil - System.currentTimeMillis();
        return remaining <= 0 ? 0 : (remaining + 999) / 1000;
    }

    private static void recordFailure(AttemptState attempts) {
        attempts.failedAttempts++;
        if (attempts.failedAttempts >= MAX_FAILED_ATTEMPTS) {
            attempts.lockedUntil = System.currentTimeMillis() + LOCKOUT_MILLIS;
            attempts.failedAttempts = 0;
        }
    }

    private static final class AttemptState {
        private int failedAttempts;
        private long lockedUntil;

        private void reset() {
            failedAttempts = 0;
            lockedUntil = 0;
        }
    }

    public enum RegistrationResult {
        SUCCESS,
        LOCKED,
        INVALID_MANAGER_ID,
        INVALID_FULL_NAME,
        INVALID_USERNAME,
        INVALID_PASSWORD,
        USERNAME_TAKEN
    }

    public static boolean isManagerIdValid(String managerId) {
        return MANAGER_ID.equals(normalize(managerId));
    }

    public static boolean usernameExists(String username) {
        return username != null && USERS.containsKey(normalize(username));
    }

    public static String getRole(String username) {
        if (username == null) {
            return "Staff";
        }

        StaffAccount account = USERS.get(normalize(username));
        return account == null ? "Staff" : account.role;
    }

    public static String getFullName(String username) {
        if (username == null) {
            return "";
        }

        StaffAccount account = USERS.get(normalize(username));
        return account == null ? "" : account.fullName;
    }

    public static StaffAccount getAccount(String username) {
        return username == null ? null : USERS.get(normalize(username));
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim();
    }

    public static final class StaffAccount {
        private final String fullName;
        private final String role;
        private final String password;
        private final String department;
        private final String employmentType;
        private final String email;
        private final String phoneNumber;
        private final String address;
        private final LocalDate joinedDate;

        public StaffAccount(String fullName, String role, String password) {
            this(fullName, role, password, "Not specified", "Not specified",
                    "Not provided", "Not provided", "Not provided", null);
        }

        public StaffAccount(String fullName, String role, String password,
                String department, String employmentType, String email,
                String phoneNumber, String address, LocalDate joinedDate) {
            this.fullName = fullName;
            this.role = role;
            this.password = password;
            this.department = department;
            this.employmentType = employmentType;
            this.email = email;
            this.phoneNumber = phoneNumber;
            this.address = address;
            this.joinedDate = joinedDate;
        }

        public String getFullName() {
            return fullName;
        }

        public String getRole() {
            return role;
        }

        public String getPassword() {
            return password;
        }

        public String getDepartment() {
            return department;
        }

        public String getEmploymentType() {
            return employmentType;
        }

        public String getEmail() {
            return email;
        }

        public String getPhoneNumber() {
            return phoneNumber;
        }

        public String getAddress() {
            return address;
        }

        public LocalDate getJoinedDate() {
            return joinedDate;
        }
    }
}