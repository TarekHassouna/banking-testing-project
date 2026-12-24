package banking;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class StateBasedTest {

    @Test
    void testValidTransitionUnverifiedToVerified() {
        Account acc = new Account("ACC-1001", 0.0, "Unverified");
        acc.updateStatus("Verify");
        assertEquals("Verified", acc.getStatus());
    }

    @Test
    void testValidTransitionUnverifiedToClosedByReject() {
        Account acc = new Account("ACC-1001", 0.0, "Unverified");
        acc.updateStatus("AdminReject");
        assertEquals("Closed", acc.getStatus());
    }

    @Test
    void testValidTransitionVerifiedToSuspended() {
        Account acc = new Account("ACC-1001", 500.0, "Verified");
        acc.updateStatus("Violation");
        assertEquals("Suspended", acc.getStatus());
    }

    @Test
    void testValidTransitionSuspendedToVerifiedByAppeal() {
        Account acc = new Account("ACC-1001", 500.0, "Suspended");
        acc.updateStatus("Appeal");
        assertEquals("Verified", acc.getStatus());
    }

    @Test
    void testValidTransitionsToClosed() {
        Account verified = new Account("ACC-1001", 500.0, "Verified");
        verified.updateStatus("AdminClose");
        assertEquals("Closed", verified.getStatus());

        Account suspended = new Account("ACC-1002", 500.0, "Suspended");
        suspended.updateStatus("AdminAction");
        assertEquals("Closed", suspended.getStatus());
    }

    @Test
    void testIllegalTransitionsFromClosed() {
        Account acc = new Account("ACC-1001", 500.0, "Closed");
        acc.updateStatus("Appeal");
        assertEquals("Closed", acc.getStatus());
        acc.updateStatus("Verify");
        assertEquals("Closed", acc.getStatus());
        acc.updateStatus("Violation");
        assertEquals("Closed", acc.getStatus());
    }

    @Test
    void testIllegalTransitionsFromUnverifiedAndVerified() {
        Account unverified = new Account("ACC-1001", 0.0, "Unverified");
        unverified.updateStatus("Violation");
        assertEquals("Unverified", unverified.getStatus());
        unverified.updateStatus("Appeal");
        assertEquals("Unverified", unverified.getStatus());

        Account verified = new Account("ACC-1002", 500.0, "Verified");
        verified.updateStatus("Appeal");
        assertEquals("Verified", verified.getStatus());
        verified.updateStatus("InvalidTrigger");
        assertEquals("Verified", verified.getStatus());
    }

    @Test
    void testStateDependentActions() {
        Account target = new Account("ACC-2000", 100.0, "Verified");
        Account acc = new Account("ACC-1001", 500.0, "Verified");

        assertTrue(acc.deposit(100.0));
        assertTrue(acc.withdraw(50.0));
        assertTrue(acc.transfer(target, 50.0, 1000.0));

        acc.updateStatus("Violation");
        assertEquals("Suspended", acc.getStatus());
        assertFalse(acc.withdraw(50.0));
        assertFalse(acc.transfer(target, 50.0, 1000.0));

        acc.updateStatus("AdminAction");
        assertEquals("Closed", acc.getStatus());
        assertFalse(acc.deposit(50.0));
        assertFalse(acc.withdraw(50.0));
        assertFalse(acc.transfer(target, 50.0, 1000.0));
    }
}
