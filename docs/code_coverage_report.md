# Code Coverage Report — Banking System Testing Project

## How to Generate the Live JaCoCo Report

Run the following Maven command from the project root (`banking-testing-project/`):

```bash
mvn test jacoco:report
```

The generated HTML report will be available at `target/site/jacoco/index.html`.

---

## Statement & Branch Coverage Summary

| Class | Methods Tested | Instruction Coverage | Branch Coverage | Test Suites Covering Class |
| :--- | :--- | :---: | :---: | :--- |
| `banking.Account` | `deposit`, `withdraw`, `transfer`, `updateStatus`, getters/setters | **100%** | **100%** | `BlackBoxAccountTest`, `WhiteBoxTest`, `MutationOriginalTest`, `StateBasedTest`, `IntegrationTest` |
| `banking.AccountService` | `addAccount`, `findAccount`, `processDeposit`, `processWithdrawal` | **100%** | **100%** | `IntegrationTest` |
| `banking.ClientController` | `handleDeposit`, `handleWithdrawal`, `handleTransfer` | **100%** | **100%** | `IntegrationTest` |
| `banking.TransactionProcessor` | `validateTransactionMetrics` | **100%** | **100%** | `WhiteBoxTest` |
| `banking.CreditScoreChecker` | `checkCreditScore`, `getLastMessage` | **100%** | **100%** | `CreditScoreCheckerTest` |

---

## Detailed Branch Coverage Breakdown

### 1. `Account.deposit(double amount)`
- `status.equals("Closed") == true` -> Covered (`WB01`, `BB04`, `testDepositToClosedAccount`)
- `status.equals("Closed") == false && amount <= 0 == true` -> Covered (`WB02`, `BB01`, `BB02`, `testZeroDeposit`, `testNegativeDeposit`)
- `status.equals("Closed") == false && amount <= 0 == false` -> Covered (`WB03`, `BB03`, `testValidDeposit`)

### 2. `Account.withdraw(double amount)`
- `status.equals("Closed") == true` -> Covered (`WB04`, `BB08`)
- `status.equals("Suspended") == true` -> Covered (`WB05`, `BB07`)
- `amount <= 0 == true` -> Covered (`WB06`, `testWithdrawZeroAndNegative`)
- `amount > balance == true` -> Covered (`WB07`, `BB06`)
- `amount > balance == false` -> Covered (`WB08`, `BB05`, `testWithdrawEqualToBalance`)

### 3. `TransactionProcessor.validateTransactionMetrics(double amount, double balance, String status, int creditScore)`
- `status.equals("Closed")` (True / False) -> Covered (`WB09` / `WB10`–`WB15`)
- `amount <= 0` (True / False) -> Covered (`WB10` / `WB11`–`WB15`)
- `status.equals("Suspended") && amount > 100.0` (T&T, T&F, F) -> Covered (`WB11`, `WB12`, `WB13`)
- `creditScore < 600 && amount > 500.0` (T&T, T&F, F) -> Covered (`WB13`, `WB14`, `WB15`)

### 4. `CreditScoreChecker.checkCreditScore(int creditScore, double amount, String accountStatus)`
- `Closed || Suspended` (True / False) -> Covered (`testClosedAccountRejectedRegardlessOfScore`, `testSuspendedAccountRejectedRegardlessOfScore`)
- `creditScore < 300 || creditScore > 850` (True / False) -> Covered (`testCreditScoreBelowMinimumThrowsException`, `testCreditScoreAboveMaximumThrowsException`)
- `!accountStatus.equals("Verified")` (True / False) -> Covered (`testUnverifiedAccountRejected`)
- `amount <= 500.0` (True / False) -> Covered (`testLowToMediumValueApprovedForAnyValidScore`)
- `creditScore >= 600` (True / False) -> Covered (`testHighValueApprovedAtOrAboveThreshold`, `testHighValueDeniedBelowThresholdWithMessage`)
