package banking;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class MutationOriginalTest {

    @Test
    void testValidDeposit() {
        Account acc = new Account("ACC-1001", 500.0, "Verified");
        assertTrue(acc.deposit(100.0));
        assertEquals(600.0, acc.getBalance());
    }

    @Test
    void testValidWithdrawal() {
        Account acc = new Account("ACC-1001", 500.0, "Verified");
        assertTrue(acc.withdraw(100.0));
        assertEquals(400.0, acc.getBalance());
    }

    @Test
    void testZeroDeposit() {
        Account acc = new Account("ACC-1001", 500.0, "Verified");
        assertFalse(acc.deposit(0.0));
        assertEquals(500.0, acc.getBalance());
    }

    @Test
    void testNegativeDeposit() {
        Account acc = new Account("ACC-1001", 500.0, "Verified");
        assertFalse(acc.deposit(-50.0));
        assertEquals(500.0, acc.getBalance());
    }

    @Test
    void testWithdrawalGreaterThanBalance() {
        Account acc = new Account("ACC-1001", 500.0, "Verified");
        assertFalse(acc.withdraw(600.0));
        assertEquals(500.0, acc.getBalance());
    }

    @Test
    void testWithdrawalFromSuspendedAccount() {
        Account acc = new Account("ACC-1001", 500.0, "Suspended");
        assertFalse(acc.withdraw(50.0));
        assertEquals(500.0, acc.getBalance());
    }

    @Test
    void testDepositToClosedAccount() {
        Account acc = new Account("ACC-1001", 500.0, "Closed");
        assertFalse(acc.deposit(100.0));
        assertEquals(500.0, acc.getBalance());
    }

    @Test
    void testWithdrawalFromClosedAccount() {
        Account acc = new Account("ACC-1001", 500.0, "Closed");
        assertFalse(acc.withdraw(50.0));
        assertEquals(500.0, acc.getBalance());
    }

    @Test
    void testWithdrawalEqualToBalance() {
        Account acc = new Account("ACC-1001", 500.0, "Verified");
        assertTrue(acc.withdraw(500.0));
        assertEquals(0.0, acc.getBalance());
    }
}
