package finalcodes;

class Admin extends User {

    public Admin(String username, String passwordHash) {

        super(
                username,
                passwordHash,
                "System Admin",
                "ADM1000",
                "0000000000",
                UserRole.ADMIN);
    }
}