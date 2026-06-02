import java.util.Scanner;
// import static org.junit.Assert.*;
// import org.junit.Test;

public class ShipTrack {
    private static ShipTrackEngine system = new ShipTrackEngine();
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("=================================");
        System.out.println(" Welcome to ShipTrack System ");
        System.out.println("=================================");
        // System.out.println("Default admin:");
        // System.out.println("Username: admin");
        // System.out.println("Password: Admin@123");

        while (true) {
            System.out.println("\n1. Login");
            System.out.println("2. Register Customer");
            System.out.println("3. Exit");

            String choice = readText("Choose option: ");

            switch (choice) {
                case "1":
                    loginMenu();
                    break;

                case "2":
                    registerCustomerMenu();
                    break;

                case "3":
                    system.writeLog("System closed");
                    System.out.println("Goodbye!");
                    scanner.close();
                    System.exit(0);
                    break;

                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private static String readText(String message) {
        System.out.print(message);
        return scanner.nextLine().trim();
    }

    private static int readNumber(String message) {
        while (true) {
            try {
                System.out.print(message);
                return Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
                system.writeLog("Invalid number input handled safely");
            }
        }
    }

    private static void loginMenu() {
        String username = readText("Username: ");
        String password = readText("Password: ");

        User user = system.login(username, password);

        if (user != null) {
            System.out.println("\nWelcome " + user.getName());
            System.out.println("Your ID: " + user.getIdNumber());

            if (user.getRole() == UserRole.ADMIN) {
                adminPortal((Admin) user);
            } else if (user.getRole() == UserRole.DISPATCHER) {
                dispatcherPortal((Dispatcher) user);
            } else if (user.getRole() == UserRole.CUSTOMER) {
                customerPortal((Customer) user);
            } else if (user.getRole() == UserRole.DRIVER) {
                driverPortal((Driver) user);
            }
        }
    }

    private static void registerCustomerMenu() {
        String username = readText("Username: ");
        String password = readText("Password: ");
        String name = readText("Full Name: ");
        String contact = readText("Contact Number: ");

        if (!system.isValidText(name, 50) ||
                !system.isValidText(contact, 20)) {

            System.out.println("Invalid input. Fields cannot be empty.");
            return;
        }

        String generatedId = system.generateCustomerId();
        String hashedPassword = system.hashPassword(password);

        Customer customer = new Customer(username, hashedPassword, name, generatedId, contact);

        if (system.registerUser(customer, password)) {
            System.out.println("Customer account created.");
            System.out.println("Generated Customer ID: " + customer.getIdNumber());
        }
    }

    private static void adminPortal(Admin admin) {
        while (true) {
            System.out.println("\n--- Admin Menu ---");
            System.out.println("1. Add Dispatcher");
            System.out.println("2. Add Driver");
            System.out.println("3. Remove Staff");
            System.out.println("4. Change Password Policy");
            System.out.println("5. Change Max Login Attempts");
            System.out.println("6. Lock/Unlock User");
            System.out.println("7. Logout");

            String option = readText("Option: ");

            if (option.equals("7")) {
                system.writeLog("Admin logged out");
                break;
            }

            switch (option) {
                case "1":
                case "2":
                    addStaff(option);
                    break;

                case "3":
                    String removeUser = readText("Username to remove: ");

                    if (system.removeStaff(removeUser)) {
                        System.out.println("Staff removed.");
                    } else {
                        System.out.println("Could not remove staff.");
                    }
                    break;

                case "4":
                    int len = readNumber("Minimum length: ");
                    int up = readNumber("Uppercase letters: ");
                    int low = readNumber("Lowercase letters: ");
                    int dig = readNumber("Digits: ");
                    int spec = readNumber("Special characters: ");

                    if (len > 0 && up >= 0 && low >= 0 && dig >= 0 && spec >= 0) {
                        system.setPasswordPolicy(len, up, low, dig, spec);
                        System.out.println("Policy updated.");
                    } else {
                        System.out.println("Invalid policy values.");
                    }
                    break;

                case "5":
                    int max = readNumber("New limit: ");
                    system.setMaxLoginAttempts(max);
                    System.out.println("Limit updated.");
                    break;

                case "6":
                    String target = readText("Username: ");
                    String lock = readText("1 = Lock, 2 = Unlock: ");

                    if (lock.equals("1") || lock.equals("2")) {
                        if (system.setUserLockStatus(target, lock.equals("1"))) {
                            System.out.println("User updated.");
                        } else {
                            System.out.println("User not found.");
                        }
                    } else {
                        System.out.println("Invalid lock option.");
                    }
                    break;

                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private static void addStaff(String option) {
        String username = readText("Username: ");
        String password = readText("Password: ");
        String name = readText("Name: ");
        String contact = readText("Contact: ");

        if (!system.isValidText(name, 50) ||
                !system.isValidText(contact, 20)) {

            System.out.println("Invalid input. Fields cannot be empty.");
            return;
        }

        String hashedPassword = system.hashPassword(password);
        User staff;

        if (option.equals("1")) {
            String generatedId = system.generateDispatcherId();
            staff = new Dispatcher(username, hashedPassword, name, generatedId, contact);
        } else {
            String generatedId = system.generateDriverId();
            staff = new Driver(username, hashedPassword, name, generatedId, contact);
        }

        if (system.registerUser(staff, password)) {
            System.out.println("Staff added.");
            System.out.println("Generated ID: " + staff.getIdNumber());
        }
    }

    private static void dispatcherPortal(Dispatcher dispatcher) {
        while (true) {
            System.out.println("\n--- Dispatcher Menu ---");
            System.out.println("1. Assign Shipment");
            System.out.println("2. View/Update My Profile");
            System.out.println("3. Update Shipment Status");
            System.out.println("4. Logout");

            String option = readText("Option: ");

            if (option.equals("4")) {
                system.writeLog("Dispatcher logged out");
                break;
            }

            switch (option) {
                case "1":
                    String tracking = readText("Tracking ID: ");
                    String driverUser = readText("Driver Username: ");

                    Shipment shipment = system.getShipment(tracking);
                    User driver = system.getUsers().get(driverUser);

                    if (shipment != null &&
                            driver != null &&
                            driver.getRole() == UserRole.DRIVER) {

                        shipment.setAssignedDriverUsername(driverUser);
                        system.saveShipmentChanges();

                        system.writeLog("Shipment assigned: " +
                                tracking + " to driver " + driverUser);

                        System.out.println("Shipment assigned.");
                    } else {
                        System.out.println("Invalid shipment or driver.");
                    }
                    break;

                case "2":
                    updateProfile(dispatcher);
                    break;

                case "3":
                    updateShipmentByDispatcher();
                    break;

                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private static void updateShipmentByDispatcher() {
        String id = readText("Tracking ID: ");
        Shipment shipment = system.getShipment(id);

        if (shipment == null) {
            System.out.println("Shipment not found.");
            return;
        }

        System.out.println("1. Pending");
        System.out.println("2. In Transit");
        System.out.println("3. Delivered");

        int status = readNumber("Choose status: ");

        if (status == 1) {
            shipment.setStatus(DeliveryStatus.PENDING);
        } else if (status == 2) {
            shipment.setStatus(DeliveryStatus.IN_TRANSIT);
        } else if (status == 3) {
            shipment.setStatus(DeliveryStatus.DELIVERED);
        } else {
            System.out.println("Invalid status.");
            return;
        }

        system.saveShipmentChanges();
        system.writeLog("Dispatcher changed shipment status: " +
                shipment.getTrackingId() + " to " + shipment.getStatus());

        System.out.println("Status updated.");
    }

    private static void customerPortal(Customer customer) {
        while (true) {
            System.out.println("\n--- Customer Menu ---");
            System.out.println("1. Create Shipment");
            System.out.println("2. Track Shipment");
            System.out.println("3. View/Update Personal Information");
            System.out.println("4. Logout");

            String option = readText("Option: ");

            if (option.equals("4")) {
                system.writeLog("Customer logged out");
                break;
            }

            switch (option) {
                case "1":
                    String description = readText("Shipment description: ");
                    String id = system.createShipmentRequest(description, customer.getUsername());

                    if (id != null) {
                        System.out.println("Tracking ID: " + id);
                    }
                    break;

                case "2":
                    trackShipment(customer);
                    break;

                case "3":
                    updateProfile(customer);
                    break;

                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private static void trackShipment(Customer customer) {
        String tracking = readText("Tracking ID: ");
        Shipment shipment = system.getShipment(tracking);

        if (shipment != null && shipment.getCustomerUsername().equals(customer.getUsername())) {
            System.out.println("Description: " + shipment.getDescription());
            System.out.println("Status: " + shipment.getStatus());
            System.out.println("Driver: " +
                    (shipment.getAssignedDriverUsername() == null
                            ? "Not assigned yet"
                            : shipment.getAssignedDriverUsername()));

            system.writeLog("Shipment tracked: " + tracking);
        } else {
            System.out.println("Shipment not found or access denied.");
            system.writeLog("Unauthorized or failed shipment tracking attempt");
        }
    }

    private static void driverPortal(Driver driver) {
        while (true) {
            System.out.println("\n--- Driver Menu ---");
            System.out.println("1. View Assigned Shipments");
            System.out.println("2. Update Shipment Status");
            System.out.println("3. Logout");

            String option = readText("Option: ");

            if (option.equals("3")) {
                system.writeLog("Driver logged out");
                break;
            }

            switch (option) {
                case "1":
                    viewAssignedShipments(driver);
                    break;

                case "2":
                    updateShipmentByDriver(driver);
                    break;

                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private static void viewAssignedShipments(Driver driver) {
        boolean found = false;

        for (Shipment shipment : system.getAllShipments()) {
            if (driver.getUsername().equals(shipment.getAssignedDriverUsername())) {
                System.out.println(
                        shipment.getTrackingId() + " - " +
                                shipment.getDescription() + " - " +
                                shipment.getStatus());
                found = true;
            }
        }

        if (!found) {
            System.out.println("No shipments assigned.");
        }
    }

    private static void updateShipmentByDriver(Driver driver) {
        String id = readText("Tracking ID: ");
        Shipment shipment = system.getShipment(id);

        if (shipment == null ||
                !driver.getUsername().equals(shipment.getAssignedDriverUsername())) {

            System.out.println("Shipment not assigned to you.");
            system.writeLog("Driver tried to update unassigned shipment");
            return;
        }

        System.out.println("1. Picked Up");
        System.out.println("2. In Transit");
        System.out.println("3. Delivered");

        int status = readNumber("Choose status: ");

        if (status == 1) {
            shipment.setStatus(DeliveryStatus.PICKED_UP);
        } else if (status == 2) {
            shipment.setStatus(DeliveryStatus.IN_TRANSIT);
        } else if (status == 3) {
            shipment.setStatus(DeliveryStatus.DELIVERED);
        } else {
            System.out.println("Invalid status.");
            return;
        }

        system.saveShipmentChanges();

        system.writeLog("Driver updated shipment: " +
                shipment.getTrackingId() + " to " + shipment.getStatus());

        System.out.println("Shipment updated.");
    }

    private static void updateProfile(User user) {
        System.out.println("Name: " + user.getName());
        System.out.println("ID: " + user.getIdNumber());
        System.out.println("Contact: " + user.getContactNumber());

        String newName = readText("New Name (leave empty to keep): ");
        String newContact = readText("New Contact (leave empty to keep): ");

        system.updateUserProfile(user, newName, newContact);

        System.out.println("Profile updated.");
    }
}
