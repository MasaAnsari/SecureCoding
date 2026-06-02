package finalcodes;
abstract class User {

    private String username;
    private String passwordHash;
    private String name;
    private String idNumber;
    private String contactNumber;

    private UserRole role;

    private boolean locked;
    private int loginAttempts;

    public User(String username, String passwordHash,
            String name, String idNumber,
            String contactNumber, UserRole role) {

        this.username = username;
        this.passwordHash = passwordHash;
        this.name = name;
        this.idNumber = idNumber;
        this.contactNumber = contactNumber;
        this.role = role;

        this.locked = false;
        this.loginAttempts = 0;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getName() {
        return name;
    }

    public String getIdNumber() {
        return idNumber;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public UserRole getRole() {
        return role;
    }

    public boolean isLocked() {
        return locked;
    }

    public int getLoginAttempts() {
        return loginAttempts;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public void setLocked(boolean locked) {
        this.locked = locked;
    }

    public void setLoginAttempts(int loginAttempts) {
        this.loginAttempts = loginAttempts;
    }

    public void incrementLoginAttempts() {
        loginAttempts++;
    }

    public void resetLoginAttempts() {
        loginAttempts = 0;
    }
}