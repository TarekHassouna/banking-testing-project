package banking;

import banking.mutants.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class MutationKillingTest {

    @Test
    void testKillM1DepositBoundary() {
        Account original = new Account("ACC-1001", 500.0, "Verified");
        AccountM1 mutant = new AccountM1("ACC-1001", 500.0, "Verified");
        assertNotEquals(original.deposit(0.0), mutant.deposit(0.0));
    }

    @Test
    void testKillM2DepositClosedCheck() {
        Account original = new Account("ACC-1001", 500.0, "Closed");
        AccountM2 mutant = new AccountM2("ACC-1001", 500.0, "Closed");
        assertNotEquals(original.deposit(100.0), mutant.deposit(100.0));
    }

    @Test
    void testKillM3DepositCalculation() {
        Account original = new Account("ACC-1001", 500.0, "Verified");
        AccountM3 mutant = new AccountM3("ACC-1001", 500.0, "Verified");
        original.deposit(100.0);
        mutant.deposit(100.0);
        assertNotEquals(original.getBalance(), mutant.getBalance());
    }

    @Test
    void testKillM4WithdrawalBoundary() {
        Account original = new Account("ACC-1001", 500.0, "Verified");
        AccountM4 mutant = new AccountM4("ACC-1001", 500.0, "Verified");
        assertNotEquals(original.withdraw(500.0), mutant.withdraw(500.0));
    }

    @Test
    void testKillM5WithdrawalSuspendedCheck() {
        Account original = new Account("ACC-1001", 500.0, "Suspended");
        AccountM5 mutant = new AccountM5("ACC-1001", 500.0, "Suspended");
        assertNotEquals(original.withdraw(50.0), mutant.withdraw(50.0));
    }

    @Test
    void testKillM6WithdrawalCalculation() {
        Account original = new Account("ACC-1001", 500.0, "Verified");
        AccountM6 mutant = new AccountM6("ACC-1001", 500.0, "Verified");
        original.withdraw(100.0);
        mutant.withdraw(100.0);
        assertNotEquals(original.getBalance(), mutant.getBalance());
    }
}
