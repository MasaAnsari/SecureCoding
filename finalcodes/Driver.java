package finalcodes;
class Driver extends User {

    public Driver(String username,
            String passwordHash,
            String name,
            String idNumber,
            String contactNumber) {

        super(
                username,
                passwordHash,
                name,
                idNumber,
                contactNumber,
                UserRole.DRIVER);
    }
}