package finalcodes;
class Customer extends User {

    public Customer(String username,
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
                UserRole.CUSTOMER);
    }
}