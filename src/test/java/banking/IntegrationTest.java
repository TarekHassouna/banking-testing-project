package banking;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class IntegrationTest {

    @Test
    void testDepositFlowSuccessAndFailure() {
        AccountService service = new AccountService();
        service.addAccount(new Account("ACC-1001", 500.0, "Verified"));
        service.addAccount(new Account("ACC-1002", 500.0, "Closed"));
        ClientController controller = new ClientController(service);

        assertEquals("Deposit successful", controller.handleDeposit("ACC-1001", 200.0));
        assertEquals(700.0, service.findAccount("ACC-1001").getBalance());
        assertEquals("Deposit failed: Invalid amount or account closed", controller.handleDeposit("ACC-1002", 100.0));
        assertEquals("Deposit failed: Invalid amount or account closed", controller.handleDeposit("ACC-9999", 100.0));
    }

    @Test
    void testWithdrawalFlowSuccessAndFailure() {
        AccountService service = new AccountService();
        service.addAccount(new Account("ACC-1001", 500.0, "Verified"));
        service.addAccount(new Account("ACC-1002", 500.0, "Suspended"));
        ClientController controller = new ClientController(service);

        assertEquals("Withdrawal successful", controller.handleWithdrawal("ACC-1001", 200.0));
        assertEquals(300.0, service.findAccount("ACC-1001").getBalance());
        assertEquals(
            "Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount",
            controller.handleWithdrawal("ACC-1002", 50.0)
        );
        assertEquals(
            "Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount",
            controller.handleWithdrawal("ACC-9999", 50.0)
        );
    }

    @Test
    void testTransferFlowEndToEnd() {
        AccountService service = new AccountService();
        service.addAccount(new Account("ACC-1001", 1500.0, "Verified"));
        service.addAccount(new Account("ACC-1002", 300.0, "Verified"));
        ClientController controller = new ClientController(service);

        assertEquals("Transfer successful", controller.handleTransfer("ACC-1001", "ACC-1002", 500.0));
        assertEquals(1000.0, service.findAccount("ACC-1001").getBalance());
        assertEquals(800.0, service.findAccount("ACC-1002").getBalance());
        assertEquals("Transfer failed: Account not found", controller.handleTransfer("ACC-9999", "ACC-1002", 100.0));
        assertEquals("Transfer failed: Account not found", controller.handleTransfer("ACC-1001", "ACC-9999", 100.0));
        assertEquals(
            "Transfer failed: Check status, balance, or transfer limit ($1000.0)",
            controller.handleTransfer("ACC-1001", "ACC-1002", 1200.0)
        );
    }

    @Test
    void testControllerWithMockedAccountService() {
        boolean[] called = {false, false};
        AccountService mockService = new AccountService() {
            @Override
            public boolean processDeposit(String accountNumber, double amount) {
                called[0] = accountNumber.equals("ACC-1001") && amount == 250.0;
                return true;
            }

            @Override
            public boolean processWithdrawal(String accountNumber, double amount) {
                called[1] = accountNumber.equals("ACC-1001") && amount == 900.0;
                return false;
            }
        };

        ClientController controller = new ClientController(mockService);
        assertEquals("Deposit successful", controller.handleDeposit("ACC-1001", 250.0));
        assertEquals(
            "Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount",
            controller.handleWithdrawal("ACC-1001", 900.0)
        );
        assertTrue(called[0]);
        assertTrue(called[1]);
    }
}
