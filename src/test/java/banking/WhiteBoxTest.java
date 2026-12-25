package banking;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class WhiteBoxTest {

    @Test
    @DisplayName("Account.deposit - Branch: Closed status true")
    void testDepositBranchClosed() {
        Account acc = new Account("ACC-1001", 100.0, "Verified");
        acc.setStatus("Closed");
        assertFalse(acc.deposit(50.0));
    }

    @Test
    @DisplayName("Account.deposit - Branch: amount <= 0 true")
    void testDepositBranchNonPositive() {
        Account acc = new Account("ACC-1001", 100.0, "Verified");
        assertFalse(acc.deposit(0.0));
    }

    @Test
    @DisplayName("Account.deposit - Branch: valid deposit")
    void testDepositBranchValid() {
        Account acc = new Account("ACC-1001", 100.0, "Verified");
        assertTrue(acc.deposit(50.0));
        assertEquals(150.0, acc.getBalance());
    }

    @Test
    @DisplayName("Account.withdraw - Branch: Closed status true")
    void testWithdrawBranchClosed() {
        Account acc = new Account("ACC-1001", 100.0, "Closed");
        assertFalse(acc.withdraw(50.0));
    }

    @Test
    @DisplayName("Account.withdraw - Branch: Suspended status true")
    void testWithdrawBranchSuspended() {
        Account acc = new Account("ACC-1001", 100.0, "Suspended");
        assertFalse(acc.withdraw(50.0));
    }

    @Test
    @DisplayName("Account.withdraw - Branch: amount <= 0 true")
    void testWithdrawBranchNonPositive() {
        Account acc = new Account("ACC-1001", 100.0, "Verified");
        assertFalse(acc.withdraw(-10.0));
    }

    @Test
    @DisplayName("Account.withdraw - Branch: overdraft amount > balance true")
    void testWithdrawBranchOverdraft() {
        Account acc = new Account("ACC-1001", 100.0, "Verified");
        assertFalse(acc.withdraw(150.0));
    }

    @Test
    @DisplayName("Account.withdraw - Branch: valid withdrawal")
    void testWithdrawBranchValid() {
        Account acc = new Account("ACC-1001", 100.0, "Verified");
        assertTrue(acc.withdraw(40.0));
        assertEquals(60.0, acc.getBalance());
    }

    @Test
    @DisplayName("TransactionProcessor - Path 1: Closed status returns false")
    void testMetricsPathClosed() {
        assertFalse(TransactionProcessor.validateTransactionMetrics(100.0, 500.0, "Closed", 700));
    }

    @Test
    @DisplayName("TransactionProcessor - Path 2: amount <= 0 returns false")
    void testMetricsPathInvalidAmount() {
        assertFalse(TransactionProcessor.validateTransactionMetrics(0.0, 500.0, "Verified", 700));
    }

    @Test
    @DisplayName("TransactionProcessor - Path 3: Suspended and amount > 100 returns false")
    void testMetricsPathSuspendedHighAmount() {
        assertFalse(TransactionProcessor.validateTransactionMetrics(150.0, 500.0, "Suspended", 700));
    }

    @Test
    @DisplayName("TransactionProcessor - Path 4: Suspended and amount <= 100 returns true")
    void testMetricsPathSuspendedLowAmount() {
        assertTrue(TransactionProcessor.validateTransactionMetrics(100.0, 500.0, "Suspended", 700));
    }

    @Test
    @DisplayName("TransactionProcessor - Path 5: creditScore < 600 and amount > 500 returns false")
    void testMetricsPathLowCreditHighAmount() {
        assertFalse(TransactionProcessor.validateTransactionMetrics(600.0, 1000.0, "Verified", 550));
    }

    @Test
    @DisplayName("TransactionProcessor - Path 6: creditScore < 600 and amount <= 500 returns true")
    void testMetricsPathLowCreditLowAmount() {
        assertTrue(TransactionProcessor.validateTransactionMetrics(500.0, 1000.0, "Verified", 550));
    }

    @Test
    @DisplayName("TransactionProcessor - Path 7: Verified with creditScore >= 600 and amount > 500 returns true")
    void testMetricsPathVerifiedHighAmount() {
        assertTrue(TransactionProcessor.validateTransactionMetrics(600.0, 1000.0, "Verified", 650));
    }
}
