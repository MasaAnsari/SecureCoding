package finalcodes;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class ShipTrackEngine {
    private Map<String, User> users = new HashMap<>();
    private Map<String, Shipment> shipments = new HashMap<>();

    private static final String USERS_FILE = "users.txt";
    private static final String SHIPMENTS_FILE = "shipments.txt";
    private static final String LOG_FILE = "system_log.txt";

    private int minLength = 6;
    private int minUpper = 1;
    private int minLower = 1;
    private int minDigits = 1;
    private int minSpecial = 1;
    private int maxLoginAttempts = 3;

    private int customerCounter = 1000;
    private int dispatcherCounter = 1000;
    private int driverCounter = 1000;

    public ShipTrackEngine() {
        loadUsers();
        loadShipments();
        writeLog("System started");
    }

    public String generateCustomerId() {
        customerCounter++;
        return "CUST" + customerCounter;
    }

    public String generateDispatcherId() {
        dispatcherCounter++;
        return "DISP" + dispatcherCounter;
    }

    public String generateDriverId() {
        driverCounter++;
        return "DRIV" + driverCounter;
    }

    private void updateUserIdCounter(String idNumber) {
        try {
            if (idNumber.startsWith("CUST")) {
                int number = Integer.parseInt(idNumber.replace("CUST", ""));
                if (number > customerCounter) {
                    customerCounter = number;
                }
            } else if (idNumber.startsWith("DISP")) {
                int number = Integer.parseInt(idNumber.replace("DISP", ""));
                if (number > dispatcherCounter) {
                    dispatcherCounter = number;
                }
            } else if (idNumber.startsWith("DRIV")) {
                int number = Integer.parseInt(idNumber.replace("DRIV", ""));
                if (number > driverCounter) {
                    driverCounter = number;
                }
            }
        } catch (NumberFormatException e) {
            writeLog("Invalid saved user ID ignored: " + idNumber);
        }
    }

    public String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashedBytes = md.digest(password.getBytes("UTF-8"));

            StringBuilder result = new StringBuilder();

            for (byte b : hashedBytes) {
                result.append(String.format("%02x", b));
            }

            return result.toString();

        } catch (java.security.NoSuchAlgorithmException e) {
            writeLog("Hashing failed algorithm not available.");
            return "";
        } catch (java.io.UnsupportedEncodingException e) {
            writeLog("Hashing failed encoding not supported.");
            return "";
        }
    }

    public void writeLog(String action) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(LOG_FILE, true))) {
            writer.println(LocalDateTime.now() + " - " + action);
        } catch (IOException e) {
            System.out.println("Could not write to log file.");
        }
    }

    private String cleanText(String text) {
        if (text == null) {
            return "";
        }

        return text.replace("|", " ").trim();
    }

    private void saveUsers() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(USERS_FILE))) {
            for (User user : users.values()) {
                writer.println(
                        cleanText(user.getUsername()) + "|" +
                                cleanText(user.getPasswordHash()) + "|" +
                                cleanText(user.getName()) + "|" +
                                cleanText(user.getIdNumber()) + "|" +
                                cleanText(user.getContactNumber()) + "|" +
                                user.getRole() + "|" +
                                user.isLocked() + "|" +
                                user.getLoginAttempts());
            }
        } catch (IOException e) {
            System.out.println("Could not save users");
            writeLog("Failed to save users file");
        }
    }

    private void loadUsers() {
        File file = new File(USERS_FILE);

        if (!file.exists()) {
            users.put("admin", new Admin("admin", hashPassword("Admin@123")));
            saveUsers();
            return;
        }

        try (Scanner fileReader = new Scanner(file)) {
            while (fileReader.hasNextLine()) {
                String line = fileReader.nextLine();
                String[] data = line.split("\\|");

                if (data.length == 8) {
                    String username = data[0];
                    String passwordHash = data[1];
                    String name = data[2];
                    String idNumber = data[3];
                    String contact = data[4];
                    UserRole role = UserRole.valueOf(data[5]);
                    boolean locked = Boolean.parseBoolean(data[6]);
                    int attempts = Integer.parseInt(data[7]);

                    User user = null;

                    if (role == UserRole.ADMIN) {
                        user = new Admin(username, passwordHash);
                    } else if (role == UserRole.DISPATCHER) {
                        user = new Dispatcher(username, passwordHash, name, idNumber, contact);
                    } else if (role == UserRole.CUSTOMER) {
                        user = new Customer(username, passwordHash, name, idNumber, contact);
                    } else if (role == UserRole.DRIVER) {
                        user = new Driver(username, passwordHash, name, idNumber, contact);
                    }

                    if (user != null) {
                        user.setLocked(locked);
                        user.setLoginAttempts(attempts);
                        users.put(username, user);
                        updateUserIdCounter(idNumber);
                    }
                }
            }

            if (!users.containsKey("admin")) {
                users.put("admin", new Admin("admin", hashPassword("Admin@123")));
                saveUsers();
            }

        } catch (FileNotFoundException e) {
            System.out.println("Users file was not found. Default admin was created.");
            writeLog("Users file not found while loading users.");
            users.put("admin", new Admin("admin", hashPassword("Admin@123")));
            saveUsers();

        } catch (NumberFormatException e) {
            System.out.println("Users file contains an invalid login attempt number.");
            writeLog("Invalid login attempt number found in users file.");
            users.put("admin", new Admin("admin", hashPassword("Admin@123")));
            saveUsers();

        } catch (IllegalArgumentException e) {
            System.out.println("Users file contains an invalid role. Default admin was created.");
            writeLog("Invalid user role found in users file.");
            users.put("admin", new Admin("admin", hashPassword("Admin@123")));
            saveUsers();

        } catch (Exception e) {
            System.out.println("Could not load users file. Default admin was created.");
            writeLog("Unexpected error while loading users file.");
            users.put("admin", new Admin("admin", hashPassword("Admin@123")));
            saveUsers();
        }
    }

    private void saveShipments() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(SHIPMENTS_FILE))) {
            for (Shipment shipment : shipments.values()) {
                String driver = shipment.getAssignedDriverUsername();

                if (driver == null) {
                    driver = "null";
                }

                writer.println(
                        cleanText(shipment.getTrackingId()) + "|" +
                                cleanText(shipment.getDescription()) + "|" +
                                cleanText(shipment.getCustomerUsername()) + "|" +
                                cleanText(driver) + "|" +
                                shipment.getStatus());
            }
        } catch (IOException e) {
            System.out.println("Could not save shipments.");
            writeLog("Failed to save shipments file");
        }
    }

    private void loadShipments() {
        File file = new File(SHIPMENTS_FILE);

        if (!file.exists()) {
            return;
        }

        try (Scanner fileReader = new Scanner(file)) {
            while (fileReader.hasNextLine()) {
                String line = fileReader.nextLine();
                String[] data = line.split("\\|");

                if (data.length == 5) {
                    String trackingId = data[0];
                    String description = data[1];
                    String customerUsername = data[2];
                    String assignedDriver = data[3];

                    if ("null".equals(assignedDriver))  {
                        assignedDriver = null;
                    }

                    DeliveryStatus status = DeliveryStatus.valueOf(data[4]);

                    Shipment shipment = new Shipment(
                            trackingId,
                            description,
                            customerUsername,
                            assignedDriver,
                            status);

                    shipments.put(trackingId, shipment);
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Shipments file was not found.");
            writeLog("Shipments file not found while loading shipments.");

        } catch (NumberFormatException e) {
            System.out.println("Shipments file contains an invalid shipment ID format.");
            writeLog("Invalid shipment ID format found in shipments file.");

        } catch (IllegalArgumentException e) {
            System.out.println("Shipments file contains an invalid delivery status.");
            writeLog("Invalid delivery status found in shipments file.");

        } catch (Exception e) {
            System.out.println("Could not load shipments file.");
            writeLog("Unexpected error while loading shipments file.");
        }
    }

    public boolean validatePasswordStrength(String password) {
        if (password == null || password.length() < minLength) {
            return false;
        }

        int upper = 0;
        int lower = 0;
        int digits = 0;
        int special = 0;

        for (char ch : password.toCharArray()) {
            if (Character.isUpperCase(ch)) {
                upper++;
            } else if (Character.isLowerCase(ch)) {
                lower++;
            } else if (Character.isDigit(ch)) {
                digits++;
            } else {
                special++;
            }
        }

        return upper >= minUpper &&
                lower >= minLower &&
                digits >= minDigits &&
                special >= minSpecial;
    }

    public boolean isValidUsername(String username) {
        return username != null && username.matches("[A-Za-z0-9_]{3,20}");
    }

    public boolean isValidText(String text, int maxLength) {
        return text != null && !text.trim().isEmpty() && text.length() <= maxLength;
    }

    public User login(String username, String password) {
        User user = users.get(username);

        if (user == null) {
            System.out.println("User not found.");
            writeLog("Failed login attempt for unknown user: " + username);
            return null;
        }

        if (user.isLocked()) {
            System.out.println("Account is locked.");
            writeLog("Locked account login attempt: " + username);
            return null;
        }

        String enteredHash = hashPassword(password);

        if (user.getPasswordHash().equals(enteredHash)) {
            user.resetLoginAttempts();
            saveUsers();
            writeLog("Login successful for user: " + username);
            return user;
        }

        user.incrementLoginAttempts();

        System.out.println("Wrong password. Attempt " +
                user.getLoginAttempts() + "/" + maxLoginAttempts);

        writeLog("Failed login attempt for user: " + username);

        if (user.getLoginAttempts() >= maxLoginAttempts) {
            user.setLocked(true);
            System.out.println("Account locked.");
            writeLog("User account locked: " + username);
        }

        saveUsers();
        return null;
    }

    public boolean registerUser(User user, String plainPassword) {
        if (!isValidUsername(user.getUsername())) {
            System.out.println("Invalid username. Use 3-20 letters, numbers, or underscore only.");
            writeLog("Registration failed because username format was invalid");
            return false;
        }

        if (users.containsKey(user.getUsername())) {
            System.out.println("Username already exists.");
            writeLog("Registration failed because username already exists: " + user.getUsername());
            return false;
        }

        if (!validatePasswordStrength(plainPassword)) {
            System.out.println("Weak password.");
            writeLog("Registration failed because password was weak: " + user.getUsername());
            return false;
        }

        users.put(user.getUsername(), user);
        updateUserIdCounter(user.getIdNumber());
        saveUsers();

        writeLog("New user registered: " + user.getUsername() + ", Role: " + user.getRole());
        return true;
    }

    public boolean removeStaff(String username) {
        User user = users.get(username);

        if (user != null &&
                (user.getRole() == UserRole.DISPATCHER || user.getRole() == UserRole.DRIVER)) {

            users.remove(username);
            saveUsers();
            writeLog("Staff removed: " + username);
            return true;
        }

        writeLog("Failed staff removal attempt: " + username);
        return false;
    }

    public boolean setUserLockStatus(String username, boolean lock) {
        User user = users.get(username);

        if (user != null) {
            user.setLocked(lock);

            if (!lock) {
                user.resetLoginAttempts();
                writeLog("Account unlocked: " + username);
            } else {
                writeLog("Account locked by admin: " + username);
            }

            saveUsers();
            return true;
        }

        return false;
    }

    public void updateUserProfile(User user, String newName, String newContact) {
        if (isValidText(newName, 50)) {
            user.setName(cleanText(newName));
        }

        if (isValidText(newContact, 20)) {
            user.setContactNumber(cleanText(newContact));
        }

        saveUsers();
        writeLog("Profile updated for user: " + user.getUsername());
    }

    public void setPasswordPolicy(int len, int up, int low, int dig, int spec) {
        minLength = len;
        minUpper = up;
        minLower = low;
        minDigits = dig;
        minSpecial = spec;
        writeLog("Password policy updated");
    }

    public void setMaxLoginAttempts(int max) {
        if (max > 0 && max <= 10) {
            maxLoginAttempts = max;
            writeLog("Maximum login attempts updated to " + max);
        }
    }

    public String createShipmentRequest(String description, String customerUsername) {
        if (!isValidText(description, 100)) {
            System.out.println("Shipment description cannot be empty or more than 100 characters.");
            writeLog("Shipment creation failed because description was invalid");
            return null;
        }

        Shipment shipment = new Shipment(cleanText(description), customerUsername);
        shipments.put(shipment.getTrackingId(), shipment);

        saveShipments();

        writeLog("New shipment created: " + shipment.getTrackingId() +
                " by customer " + customerUsername);

        return shipment.getTrackingId();
    }

    public void saveShipmentChanges() {
        saveShipments();
    }

    public List<Shipment> getAllShipments() {
        return new ArrayList<>(shipments.values());
    }

    public Shipment getShipment(String trackingId) {
        return shipments.get(trackingId);
    }

    public Map<String, User> getUsers() {
        return users;
    }
}
