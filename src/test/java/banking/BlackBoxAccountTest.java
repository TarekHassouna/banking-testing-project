package banking;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class BlackBoxAccountTest {

    @Test
    void testDepositNegativeAmount() {
        Account acc = new Account("ACC-1001", 500.0, "Verified");
        assertFalse(acc.deposit(-100.0));
        assertEquals(500.0, acc.getBalance());
    }

    @Test
    void testDepositZeroAmount() {
        Account acc = new Account("ACC-1001", 500.0, "Verified");
        assertFalse(acc.deposit(0.0));
        assertEquals(500.0, acc.getBalance());
    }

    @Test
    void testDepositMinPositiveBoundary() {
        Account acc = new Account("ACC-1001", 500.0, "Verified");
        assertTrue(acc.deposit(0.01));
        assertEquals(500.01, acc.getBalance(), 0.001);
    }

    @Test
    void testDepositValidAmount() {
        Account acc = new Account("ACC-1001", 500.0, "Verified");
        assertTrue(acc.deposit(200.0));
        assertEquals(700.0, acc.getBalance());
    }

    @Test
    void testDepositClosedAccount() {
        Account acc = new Account("ACC-1001", 500.0, "Closed");
        assertFalse(acc.deposit(100.0));
        assertEquals(500.0, acc.getBalance());
    }

    @Test
    void testWithdrawValidAmount() {
        Account acc = new Account("ACC-1001", 100.0, "Verified");
        assertTrue(acc.withdraw(50.0));
        assertEquals(50.0, acc.getBalance());
    }

    @Test
    void testWithdrawEqualToBalance() {
        Account acc = new Account("ACC-1001", 100.0, "Verified");
        assertTrue(acc.withdraw(100.0));
        assertEquals(0.0, acc.getBalance());
    }

    @Test
    void testWithdrawOverdraft() {
        Account acc = new Account("ACC-1001", 100.0, "Verified");
        assertFalse(acc.withdraw(500.0));
        assertEquals(100.0, acc.getBalance());
    }

    @Test
    void testWithdrawZeroAndNegative() {
        Account acc = new Account("ACC-1001", 100.0, "Verified");
        assertFalse(acc.withdraw(0.0));
        assertFalse(acc.withdraw(-50.0));
        assertEquals(100.0, acc.getBalance());
    }

    @Test
    void testWithdrawSuspendedAccount() {
        Account acc = new Account("ACC-1001", 100.0, "Suspended");
        assertFalse(acc.withdraw(50.0));
        assertEquals(100.0, acc.getBalance());
    }

    @Test
    void testWithdrawClosedAccount() {
        Account acc = new Account("ACC-1001", 100.0, "Closed");
        assertFalse(acc.withdraw(50.0));
        assertEquals(100.0, acc.getBalance());
    }

    @Test
    void testTransferValidWithinLimit() {
        Account source = new Account("ACC-1001", 1500.0, "Verified");
        Account target = new Account("ACC-1002", 200.0, "Verified");
        assertTrue(source.transfer(target, 500.0, 1000.0));
        assertEquals(1000.0, source.getBalance());
        assertEquals(700.0, target.getBalance());
    }

    @Test
    void testTransferAtExactLimit() {
        Account source = new Account("ACC-1001", 1500.0, "Verified");
        Account target = new Account("ACC-1002", 200.0, "Verified");
        assertTrue(source.transfer(target, 1000.0, 1000.0));
        assertEquals(500.0, source.getBalance());
        assertEquals(1200.0, target.getBalance());
    }

    @Test
    void testTransferAboveLimit() {
        Account source = new Account("ACC-1001", 2000.0, "Verified");
        Account target = new Account("ACC-1002", 200.0, "Verified");
        assertFalse(source.transfer(target, 1000.01, 1000.0));
        assertEquals(2000.0, source.getBalance());
        assertEquals(200.0, target.getBalance());
    }

    @Test
    void testTransferInvalidAmountsAndStates() {
        Account source = new Account("ACC-1001", 500.0, "Verified");
        Account target = new Account("ACC-1002", 200.0, "Verified");
        Account closed = new Account("ACC-1003", 200.0, "Closed");
        Account suspended = new Account("ACC-1004", 500.0, "Suspended");
        assertFalse(source.transfer(target, 0.0, 1000.0));
        assertFalse(source.transfer(target, -10.0, 1000.0));
        assertFalse(source.transfer(target, 600.0, 1000.0));
        assertFalse(source.transfer(null, 100.0, 1000.0));
        assertFalse(source.transfer(closed, 100.0, 1000.0));
        assertFalse(suspended.transfer(target, 100.0, 1000.0));
        assertFalse(closed.transfer(target, 100.0, 1000.0));
    }
}
