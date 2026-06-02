package finalcodes;
class Dispatcher extends User {

    public Dispatcher(String username,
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
                UserRole.DISPATCHER);
    }
}