package finalcodes;
import static org.junit.Assert.*;
import org.junit.Test;

public class ShipTrackEngineTest {

    @Test
    public void testLoginWithCorrectCredentials() {
        ShipTrackEngine engine = new ShipTrackEngine();

        String password = "Masa@123";
        Customer customer = new Customer(
                "testcustomer1",
                engine.hashPassword(password),
                "Masa",
                "CUST2001",
                "0790000000"
        );

        engine.registerUser(customer, password);

        User result = engine.login("testcustomer1", password);

        assertNotNull(result);
        assertEquals("testcustomer1", result.getUsername());
    }

    @Test
    public void testLoginWithWrongPassword() {
        ShipTrackEngine engine = new ShipTrackEngine();

        String password = "Masa@123";
        Customer customer = new Customer(
                "testcustomer2",
                engine.hashPassword(password),
                "Masa",
                "CUST2002",
                "0790000000"
        );

        engine.registerUser(customer, password);

        User result = engine.login("testcustomer2", "Wrong@123");

        assertNull(result);
    }

    @Test
    public void testLoginWithUnknownUsername() {
        ShipTrackEngine engine = new ShipTrackEngine();

        User result = engine.login("unknownuser", "Masa@123");

        assertNull(result);
    }

    @Test
    public void testLoginWithLockedAccount() {
        ShipTrackEngine engine = new ShipTrackEngine();

        String password = "Masa@123";
        Customer customer = new Customer(
                "testcustomer3",
                engine.hashPassword(password),
                "Masa",
                "CUST2003",
                "0790000000"
        );

        engine.registerUser(customer, password);
        engine.setUserLockStatus("testcustomer3", true);

        User result = engine.login("testcustomer3", password);

        assertNull(result);
    }

    @Test
    public void testLoginLocksAccountAfterMaxAttempts() {
        ShipTrackEngine engine = new ShipTrackEngine();

        String password = "Masa@123";
        Customer customer = new Customer(
                "testcustomer4",
                engine.hashPassword(password),
                "Masa",
                "CUST2004",
                "0790000000"
        );

        engine.registerUser(customer, password);

        engine.login("testcustomer4", "Wrong@123");
        engine.login("testcustomer4", "Wrong@123");
        engine.login("testcustomer4", "Wrong@123");

        User user = engine.getUsers().get("testcustomer4");

        assertTrue(user.isLocked());
    }

    @Test
    public void testStrongPasswordAccepted() {
        ShipTrackEngine engine = new ShipTrackEngine();

        assertTrue(engine.validatePasswordStrength("Masa@123"));
    }

    @Test
    public void testTooShortPasswordRejected() {
        ShipTrackEngine engine = new ShipTrackEngine();

        assertFalse(engine.validatePasswordStrength("M@1a"));
    }

    @Test
    public void testPasswordMissingUppercaseRejected() {
        ShipTrackEngine engine = new ShipTrackEngine();

        assertFalse(engine.validatePasswordStrength("masa@123"));
    }

    @Test
    public void testPasswordMissingLowercaseRejected() {
        ShipTrackEngine engine = new ShipTrackEngine();

        assertFalse(engine.validatePasswordStrength("MASA@123"));
    }

    @Test
    public void testPasswordMissingDigitRejected() {
        ShipTrackEngine engine = new ShipTrackEngine();

        assertFalse(engine.validatePasswordStrength("Masa@test"));
    }

    @Test
    public void testPasswordMissingSpecialRejected() {
        ShipTrackEngine engine = new ShipTrackEngine();

        assertFalse(engine.validatePasswordStrength("Masa1234"));
    }

    @Test
    public void testNullPasswordRejected() {
        ShipTrackEngine engine = new ShipTrackEngine();

        assertFalse(engine.validatePasswordStrength(null));
    }
}