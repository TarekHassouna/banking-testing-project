package banking;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class StateBasedTest {

    @Test
    void testUnverifiedToVerifiedByVerify() {
        Account acc = new Account("ACC-1001", 0.0, "Unverified");
        acc.updateStatus("Verify");
        assertEquals("Verified", acc.getStatus());
    }

    @Test
    void testVerifiedToSuspendedByViolation() {
        Account acc = new Account("ACC-1001", 500.0, "Verified");
        acc.updateStatus("Violation");
        assertEquals("Suspended", acc.getStatus());
    }

    @Test
    void testUnverifiedToSuspendedByViolation() {
        Account acc = new Account("ACC-1001", 0.0, "Unverified");
        acc.updateStatus("Violation");
        assertEquals("Suspended", acc.getStatus());
    }

    @Test
    void testSuspendedToVerifiedByAppeal() {
        Account acc = new Account("ACC-1001", 500.0, "Suspended");
        acc.updateStatus("Appeal");
        assertEquals("Verified", acc.getStatus());
    }

    @Test
    void testClosedToSuspendedByAppeal() {
        Account acc = new Account("ACC-1001", 500.0, "Closed");
        acc.updateStatus("Appeal");
        assertEquals("Suspended", acc.getStatus());
    }

    @Test
    void testSuspendedToClosedByAdminAction() {
        Account acc = new Account("ACC-1001", 500.0, "Suspended");
        acc.updateStatus("AdminAction");
        assertEquals("Closed", acc.getStatus());
    }

    @Test
    void testVerifiedToClosedByAdminAction() {
        Account acc = new Account("ACC-1001", 500.0, "Verified");
        acc.updateStatus("AdminAction");
        assertEquals("Closed", acc.getStatus());
    }

    @Test
    void testIllegalAdminActionFromUnverified() {
        Account acc = new Account("ACC-1001", 0.0, "Unverified");
        acc.updateStatus("AdminAction");
        assertEquals("Unverified", acc.getStatus());
    }

    @Test
    void testIllegalTransitionsStayInSameState() {
        Account unverified = new Account("ACC-1001", 0.0, "Unverified");
        unverified.updateStatus("Appeal");
        assertEquals("Unverified", unverified.getStatus());

        Account verified = new Account("ACC-1002", 500.0, "Verified");
        verified.updateStatus("Appeal");
        assertEquals("Verified", verified.getStatus());
        verified.updateStatus("InvalidTrigger");
        assertEquals("Verified", verified.getStatus());

        Account closed = new Account("ACC-1003", 500.0, "Closed");
        closed.updateStatus("Verify");
        assertEquals("Closed", closed.getStatus());
        closed.updateStatus("Violation");
        assertEquals("Closed", closed.getStatus());
    }

    @Test
    void testVerifiedAccountAllowedActions() {
        Account acc = new Account("ACC-1001", 500.0, "Verified");
        Account target = new Account("ACC-2000", 100.0, "Verified");
        assertTrue(acc.deposit(100.0));
        assertTrue(acc.withdraw(50.0));
        assertTrue(acc.transfer(target, 50.0, 1000.0));
    }

    @Test
    void testSuspendedAccountBlocksWithdrawAndTransfer() {
        Account acc = new Account("ACC-1001", 500.0, "Suspended");
        Account target = new Account("ACC-2000", 100.0, "Verified");
        assertFalse(acc.withdraw(50.0));
        assertFalse(acc.transfer(target, 50.0, 1000.0));
    }

    @Test
    void testSuspendedAccountBlocksDeposit() {
        Account acc = new Account("ACC-1001", 500.0, "Suspended");
        assertFalse(acc.deposit(100.0));
    }

    @Test
    void testUnverifiedAccountBlocksTransactions() {
        Account acc = new Account("ACC-1001", 500.0, "Unverified");
        Account target = new Account("ACC-2000", 100.0, "Verified");
        assertFalse(acc.deposit(100.0));
        assertFalse(acc.withdraw(50.0));
        assertFalse(acc.transfer(target, 50.0, 1000.0));
    }

    @Test
    void testClosedAccountBlocksAllActions() {
        Account acc = new Account("ACC-1001", 500.0, "Closed");
        Account target = new Account("ACC-2000", 100.0, "Verified");
        assertFalse(acc.deposit(50.0));
        assertFalse(acc.withdraw(50.0));
        assertFalse(acc.transfer(target, 50.0, 1000.0));
    }
}
