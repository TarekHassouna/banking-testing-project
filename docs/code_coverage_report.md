# Code Coverage Report — Banking System Testing Project

## How to Generate the Live JaCoCo Report

Run the following Maven command from the project root (`banking-testing-project/`):

```bash
mvn test jacoco:report -Dmaven.test.failure.ignore=true
```

*(Note: `-Dmaven.test.failure.ignore=true` ensures JaCoCo generates the report even though the 5 defect-detecting tests in `StateBasedTest` intentionally fail against the provided buggy `Account.java`.)*

The generated HTML report will be available at `target/site/jacoco/index.html` (and raw CSV at `target/site/jacoco/jacoco.csv`).

---

## Verified JaCoCo Coverage Summary (Live Export)

| Class | Instructions Covered | Branches Covered | Lines Covered | Methods Covered |
| :--- | :---: | :---: | :---: | :---: |
| `banking.Account` | 163 / 163 (**100%**) | 37 / 37 (**100%**) | 36 / 36 (**100%**) | 9 / 9 (**100%**) |
| `banking.AccountService` | 59 / 59 (**100%**) | 8 / 8 (**100%**) | 15 / 15 (**100%**) | 5 / 5 (**100%**) |
| `banking.ClientController` | 64 / 64 (**100%**) | 10 / 10 (**100%**) | 20 / 20 (**100%**) | 4 / 4 (**100%**) |
| `banking.TransactionProcessor` | 33 / 36 (**91.7%** — 100% of `validateTransactionMetrics`) | 12 / 12 (**100%**) | 9 / 10 (**90%**) | 1 / 2 (static utility) |
| `banking.CreditScoreChecker` | 55 / 55 (**100%**) | 14 / 14 (**100%**) | 16 / 16 (**100%**) | 3 / 3 (**100%**) |
| **Core Total (5 Classes)** | **374 / 377 (99.2%)** | **81 / 81 (100%)** | **96 / 97 (99.0%)** | **22 / 23** |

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
