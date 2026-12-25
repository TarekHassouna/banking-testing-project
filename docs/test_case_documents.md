# Test Case Documents — Banking System Testing Project

## Section A: Black-Box Testing

### 1. Equivalence Partitioning (EP)

| Test ID | Method | Partition | Preconditions | Input | Expected Output |
| :--- | :--- | :--- | :--- | :--- | :--- |
| BB01 | `deposit()` | Invalid (negative) | Balance = 500, Status = `Verified` | `deposit(-100)` | `false`, Balance = 500 |
| BB02 | `deposit()` | Invalid (zero) | Balance = 500, Status = `Verified` | `deposit(0)` | `false`, Balance = 500 |
| BB03 | `deposit()` | Valid (positive) | Balance = 500, Status = `Verified` | `deposit(200)` | `true`, Balance = 700 |
| BB04 | `deposit()` | Invalid state (`Closed`) | Balance = 500, Status = `Closed` | `deposit(100)` | `false`, Balance = 500 |
| BB05 | `withdraw()` | Valid (`amount <= balance`) | Balance = 100, Status = `Verified` | `withdraw(50)` | `true`, Balance = 50 |
| BB06 | `withdraw()` | Overdraft (`amount > balance`) | Balance = 100, Status = `Verified` | `withdraw(500)` | `false`, Balance = 100 |
| BB07 | `withdraw()` | Invalid state (`Suspended`) | Balance = 100, Status = `Suspended` | `withdraw(50)` | `false`, Balance = 100 |
| BB08 | `withdraw()` | Invalid state (`Closed`) | Balance = 100, Status = `Closed` | `withdraw(50)` | `false`, Balance = 100 |
| BB09 | `transfer()` | Valid within daily limit | Source = 1500 (`Verified`), Target = 200 (`Verified`), Limit = 1000 | `transfer(target, 500, 1000)` | `true`, Source = 1000, Target = 700 |
| BB10 | `transfer()` | Above daily limit | Source = 2000 (`Verified`), Target = 200 (`Verified`), Limit = 1000 | `transfer(target, 1000.01, 1000)` | `false`, balances unchanged |
| BB11 | `transfer()` | Null or Closed target | Source = 500 (`Verified`), Target = `null` / `Closed` | `transfer(target, 100, 1000)` | `false`, balances unchanged |

### 2. Boundary Value Analysis (BVA)

| Test ID | Target | Boundary Condition | Input | Expected Result |
| :--- | :--- | :--- | :--- | :--- |
| BVA01 | `deposit()` | Lower invalid boundary | `0.0` | `false` |
| BVA02 | `deposit()` | Lower valid boundary | `0.01` | `true` |
| BVA03 | `withdraw()` | Lower invalid boundary | `0.0` | `false` |
| BVA04 | `withdraw()` | Exact balance boundary | `100.0` (balance = 100.0) | `true`, balance = `0.0` |
| BVA05 | `withdraw()` | Just above balance | `100.01` (balance = 100.0) | `false`, balance = `100.0` |
| BVA06 | `transfer()` | Exact daily transfer limit | `1000.0` (limit = 1000.0) | `true` |
| BVA07 | `transfer()` | Just above transfer limit | `1000.01` (limit = 1000.0) | `false` |

---

## Section B: White-Box Testing & Control Flow Graphs

### Control Flow Graph — `TransactionProcessor.validateTransactionMetrics()`

```mermaid
flowchart TD
    S([Start]) --> D1{"status.equals('Closed')?"}
    D1 -- True --> R1([return false])
    D1 -- False --> D2{"amount <= 0?"}
    D2 -- True --> R2([return false])
    D2 -- False --> D3{"status.equals('Suspended') && amount > 100.0?"}
    D3 -- True --> R3([return false])
    D3 -- False --> D4{"creditScore < 600 && amount > 500.0?"}
    D4 -- True --> R4([return false])
    D4 -- False --> R5([return true])
```

### Control Flow Graph — `Account.deposit()`

```mermaid
flowchart TD
    S([Start]) --> D1{"status.equals('Closed') || amount <= 0?"}
    D1 -- True --> R1([return false])
    D1 -- False --> A1["balance += amount"] --> R2([return true])
```

### Control Flow Graph — `Account.withdraw()`

```mermaid
flowchart TD
    S([Start]) --> D1{"Closed || Suspended || amount <= 0?"}
    D1 -- True --> R1([return false])
    D1 -- False --> D2{"amount > balance?"}
    D2 -- True --> R2([return false])
    D2 -- False --> A1["balance -= amount"] --> R3([return true])
```

### Decision Paths & Branch Coverage Table (`WhiteBoxTest.java`)

| Path ID | Method | Decision Path / Branch Covered | Inputs | Expected Output |
| :--- | :--- | :--- | :--- | :--- |
| WB01 | `Account.deposit` | `status == Closed` (True) | `status="Closed", amount=50` | `false` |
| WB02 | `Account.deposit` | `amount <= 0` (True) | `status="Verified", amount=0` | `false` |
| WB03 | `Account.deposit` | Both conditions False | `status="Verified", amount=50` | `true` |
| WB04 | `Account.withdraw` | `status == Closed` (True) | `status="Closed", amount=50` | `false` |
| WB05 | `Account.withdraw` | `status == Suspended` (True) | `status="Suspended", amount=50` | `false` |
| WB06 | `Account.withdraw` | `amount <= 0` (True) | `status="Verified", amount=-10` | `false` |
| WB07 | `Account.withdraw` | `amount > balance` (True) | `balance=100, amount=150` | `false` |
| WB08 | `Account.withdraw` | All checks False (Valid) | `balance=100, amount=40` | `true` |
| WB09 | `validateTransactionMetrics` | D1 True | `status="Closed"` | `false` |
| WB10 | `validateTransactionMetrics` | D1 False, D2 True | `amount=0, status="Verified"` | `false` |
| WB11 | `validateTransactionMetrics` | D3 True (Suspended & `> 100`) | `amount=150, status="Suspended"` | `false` |
| WB12 | `validateTransactionMetrics` | D3 False (Suspended & `<= 100`) | `amount=100, status="Suspended", score=700` | `true` |
| WB13 | `validateTransactionMetrics` | D4 True (`score < 600` & `> 500`) | `amount=600, status="Verified", score=550` | `false` |
| WB14 | `validateTransactionMetrics` | D4 False (`score < 600` & `<= 500`) | `amount=500, status="Verified", score=550` | `true` |
| WB15 | `validateTransactionMetrics` | D4 False (`score >= 600` & `> 500`) | `amount=600, status="Verified", score=650` | `true` |

---

## Mutation Testing (Tasks 1–4)

### Task 1: Original JUnit Test Suite (`MutationOriginalTest.java`)

| Test Case | Preconditions | Input | Expected Result | Actual Result |
| :--- | :--- | :--- | :--- | :--- |
| `testValidDeposit` | Balance = 500, `Verified` | `deposit(100)` | `true`, Balance = 600 | `true`, Balance = 600 |
| `testValidWithdrawal` | Balance = 500, `Verified` | `withdraw(100)` | `true`, Balance = 400 | `true`, Balance = 400 |
| `testZeroDeposit` | Balance = 500, `Verified` | `deposit(0)` | `false`, Balance = 500 | `false`, Balance = 500 |
| `testNegativeDeposit` | Balance = 500, `Verified` | `deposit(-50)` | `false`, Balance = 500 | `false`, Balance = 500 |
| `testWithdrawalGreaterThanBalance` | Balance = 500, `Verified` | `withdraw(600)` | `false`, Balance = 500 | `false`, Balance = 500 |
| `testWithdrawalFromSuspendedAccount` | Balance = 500, `Suspended` | `withdraw(50)` | `false`, Balance = 500 | `false`, Balance = 500 |
| `testDepositToClosedAccount` | Balance = 500, `Closed` | `deposit(100)` | `false`, Balance = 500 | `false`, Balance = 500 |
| `testWithdrawalFromClosedAccount` | Balance = 500, `Closed` | `withdraw(50)` | `false`, Balance = 500 | `false`, Balance = 500 |
| `testWithdrawalEqualToBalance` | Balance = 500, `Verified` | `withdraw(500)` | `true`, Balance = 0 | `true`, Balance = 0 |

### Task 2: Created Mutants (`banking.mutants.AccountM1` – `AccountM6`)

| Mutant ID | Original Statement | Mutated Statement | Defect Represented | Detecting Test Input |
| :--- | :--- | :--- | :--- | :--- |
| **M1** | `if (status.equals("Closed") \|\| amount <= 0)` | `if (status.equals("Closed") \|\| amount < 0)` | Accepts zero-amount deposit | `deposit(0.0)` on `Verified` account |
| **M2** | `if (status.equals("Closed") \|\| amount <= 0)` | `if (amount <= 0)` | Allows deposit into Closed account | `deposit(100.0)` on `Closed` account |
| **M3** | `balance += amount;` | `balance -= amount;` | Subtracts instead of adding on deposit | `deposit(100.0)` on balance `500.0` |
| **M4** | `if (amount > balance)` | `if (amount >= balance)` | Blocks withdrawing full available balance | `withdraw(500.0)` on balance `500.0` |
| **M5** | `if (status.equals("Closed") \|\| status.equals("Suspended") \|\| amount <= 0)` | `if (status.equals("Closed") \|\| amount <= 0)` | Allows withdrawal from Suspended account | `withdraw(50.0)` on `Suspended` account |
| **M6** | `balance -= amount;` | `balance += amount;` | Adds instead of subtracting on withdrawal | `withdraw(100.0)` on balance `500.0` |

### Task 3: Killing the Mutants (`MutationKillingTest.java`)

| Mutant | Test Input | Original Result | Mutant Result | Outcome |
| :--- | :--- | :--- | :--- | :--- |
| **M1** | `Verified`, bal=500, `deposit(0.0)` | `false` | `true` | **Killed** |
| **M2** | `Closed`, bal=500, `deposit(100.0)` | `false` | `true` | **Killed** |
| **M3** | `Verified`, bal=500, `deposit(100.0)` | `balance = 600.0` | `balance = 400.0` | **Killed** |
| **M4** | `Verified`, bal=500, `withdraw(500.0)` | `true` (`balance = 0.0`) | `false` (`balance = 500.0`) | **Killed** |
| **M5** | `Suspended`, bal=500, `withdraw(50.0)` | `false` | `true` | **Killed** |
| **M6** | `Verified`, bal=500, `withdraw(100.0)` | `balance = 400.0` | `balance = 600.0` | **Killed** |

### Task 4: Mutation Score Calculation

- **Total Mutants**: 6
- **Killed Mutants**: 6
- **Survived Mutants**: 0
- **Equivalent Mutants**: 0

$$\text{Mutation Score} = \frac{100 \times \text{Killed Mutants}}{\text{Total Mutants} - \text{Equivalent Mutants}} = \frac{100 \times 6}{6 - 0} = 100\%$$

---

## Section D: State-Based Testing (`StateBasedTest.java`)

### State Diagram (Project Specification: Diagram + Written Transitions)

```mermaid
stateDiagram-v2
    [*] --> Unverified
    Unverified --> Verified : Verify
    Unverified --> Suspended : Violation
    Verified --> Suspended : Violation
    Verified --> Closed : AdminAction
    Suspended --> Verified : Appeal
    Suspended --> Closed : AdminAction
    Closed --> Suspended : Appeal
```

### State Transition Matrix (Expected per State Diagram vs. Actual in Provided `Account.java`)

| Test ID | Current State | Trigger Event | Expected Target State | Actual Result in `Account.java` | Status |
| :--- | :--- | :--- | :--- | :--- | :--- |
| ST01 | `Unverified` | `Verify` | `Verified` | `Verified` | **PASS** |
| ST02 | `Verified` | `Violation` | `Suspended` | `Suspended` | **PASS** |
| ST03 | `Unverified` | `Violation` | `Suspended` | `Unverified` | **FAIL — BUG-01** |
| ST04 | `Suspended` | `Appeal` | `Verified` | `Verified` | **PASS** |
| ST05 | `Closed` | `Appeal` | `Suspended` | `Closed` | **FAIL — BUG-02** |
| ST06 | `Suspended` | `AdminAction` | `Closed` | `Closed` | **PASS** |
| ST07 | `Verified` | `AdminAction` | `Closed` | `Closed` | **PASS** |
| ST08 | `Unverified` | `AdminAction` | `Unverified` (illegal) | `Closed` | **FAIL — BUG-05** |
| ST09 | `Unverified` | `Appeal` | `Unverified` (illegal) | `Unverified` | **PASS** |
| ST10 | `Verified` | `Appeal` | `Verified` (illegal) | `Verified` | **PASS** |
| ST11 | `Closed` | `Verify` / `Violation` | `Closed` (illegal) | `Closed` | **PASS** |

### State-Dependent Action Matrix (Expected vs. Actual in Provided `Account.java`)

| State | Allowed Actions | Illegal Actions | Actual Behavior in `Account.java` | Status |
| :--- | :--- | :--- | :--- | :--- |
| `Verified` | Deposit, Withdraw, Transfer, View | None | All allowed | **PASS** |
| `Suspended` | View only | Deposit, Withdraw, Transfer | Withdraw & Transfer blocked, **Deposit allowed (`true`)** | **FAIL — BUG-03** |
| `Unverified` | View only | Deposit, Withdraw, Transfer | **Deposit, Withdraw & Transfer all allowed (`true`)** | **FAIL — BUG-04** |
| `Closed` | View only | Deposit, Withdraw, Transfer | All blocked (`false`) | **PASS** |

### Bugs Discovered in Provided `Account.java` (Caught by `StateBasedTest.java`)

| Bug ID | Failing JUnit Test | Description | Expected (State Diagram / Spec) | Actual (`Account.java`) | Root Cause in Code |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **BUG-01** | `testUnverifiedToSuspendedByViolation` | `Violation` from `Unverified` does not transition | `Unverified` → `Suspended` | Remains `Unverified` | `case "Violation"` only checks `status.equals("Verified")` |
| **BUG-02** | `testClosedToSuspendedByAppeal` | `Appeal` from `Closed` does not transition | `Closed` → `Suspended` | Remains `Closed` | `case "Appeal"` only checks `status.equals("Suspended")` |
| **BUG-03** | `testSuspendedAccountBlocksDeposit` | `deposit()` succeeds on `Suspended` account | Returns `false` (View only) | Returns `true` & adds to balance | `deposit()` only checks `status.equals("Closed")` and omits `"Suspended"` |
| **BUG-04** | `testUnverifiedAccountBlocksTransactions` | `deposit()`, `withdraw()`, `transfer()` succeed on `Unverified` | All return `false` | All return `true` & modify balance | None of the transaction methods check `status.equals("Unverified")` |
| **BUG-05** | `testIllegalAdminActionFromUnverified` | `AdminAction` closes an `Unverified` account | Remains `Unverified` (not in diagram) | Changes to `Closed` | `case "AdminAction"` sets `status = "Closed"` with no current-state guard |

---

## Integration Testing (`IntegrationTest.java`)

| Test ID | Flow Tested | Input | Expected Response / State |
| :--- | :--- | :--- | :--- |
| INT01 | Controller → Service → Account (Deposit) | `handleDeposit("ACC-1001", 200)` | `"Deposit successful"`, balance updated to `700.0` |
| INT02 | Controller → Service → Account (Closed Deposit) | `handleDeposit("ACC-1002", 100)` | `"Deposit failed: Invalid amount or account closed"` |
| INT03 | Controller → Service → Account (Withdraw) | `handleWithdrawal("ACC-1001", 200)` | `"Withdrawal successful"`, balance updated to `300.0` |
| INT04 | Controller → Service → Account (Suspended Withdraw) | `handleWithdrawal("ACC-1002", 50)` | `"Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount"` |
| INT05 | Controller → Service → Account (Transfer) | `handleTransfer("ACC-1001", "ACC-1002", 500)` | `"Transfer successful"`, balances updated |
| INT06 | Controller → Service → Account (Transfer > Limit) | `handleTransfer("ACC-1001", "ACC-1002", 1200)` | `"Transfer failed: Check status, balance, or transfer limit ($1000.0)"` |
| INT07 | Controller with Mocked `AccountService` | Mock `AccountService` subclass & call verification | Exact response messages and verified delegation |
