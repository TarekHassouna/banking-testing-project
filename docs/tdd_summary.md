# TDD Summary — "Client Credit Score Check" (Section E)

## 1. Feature Overview & Test Plan

The **Client Credit Score Check** feature evaluates whether a client's high-value transaction (`> $500.00`) is permitted based on account state and credit bureau score (`300`–`850`).

### Inputs
- `creditScore (int)`: Valid range `300 <= creditScore <= 850`
- `amount (double)`: Requested transaction amount
- `accountStatus (String)`: `"Verified"`, `"Suspended"`, `"Closed"`, `"Unverified"`

### Expected Behavior & Guard Conditions
1. **Account State First**: If `accountStatus` is `"Closed"` or `"Suspended"`, reject immediately (`return false`) regardless of credit score (even if out of range).
2. **Credit Score Range Validation**: If `creditScore < 300 || creditScore > 850`, throw `IllegalArgumentException` with exact message: `"Invalid credit score. Score must be between 300 and 850."`.
3. **Verification Check**: Only `"Verified"` accounts can proceed.
4. **Threshold & Score Rule**:
   - `amount <= 500.0`: Approved (`return true`) for any valid credit score (`300`–`850`).
   - `amount > 500.0` and `creditScore >= 600`: Approved (`return true`).
   - `amount > 500.0` and `creditScore < 600`: Rejected (`return false`) with message: `"Transaction denied: Credit score below 600 threshold for high-value requests."`.

---

## 2. Red–Green–Refactor Workflow

### Phase 1 — RED (Write Stub & Failing Tests First)
1. Created minimal stub `src/main/java/banking/CreditScoreCheckerStub.java` where `checkCreditScore(...)` simply returns `false`.
2. Wrote `src/test/java/banking/CreditScoreCheckerTest.java` covering all 8 test scenarios (state rejection, out-of-range exceptions at `299` and `851`, boundary scores `300`/`599`/`600`/`850`, and boundary amounts `500.0`/`500.01`).
3. Running the test suite against the stub fails on exception tests and valid approval tests, confirming the tests actively verify behavior.

### Phase 2 — GREEN (Minimal Full Implementation)
1. Implemented `src/main/java/banking/CreditScoreChecker.java` with sequential guard clauses matching the exact priority order in the specification.
2. Added `getLastMessage()` so callers and tests can inspect the exact denial message cleanly.
3. Re-ran `CreditScoreCheckerTest` — all 8 test cases pass with 100% branch coverage.

### Phase 3 — REFACTOR
- Kept guard clauses flat (early returns, no nested `if-else` pyramids), keeping cyclomatic complexity minimal and every branch directly traceable to a business requirement.

---

## 3. Key Learning Points
- **Order of guard conditions matters**: Checking `Closed`/`Suspended` *before* credit score range validation was critical because Requirement 1 explicitly specifies rejection *"regardless of credit score"*. Writing the test case (`creditScore = 100` on `Closed`) first prevented a subtle logic bug.
- **Boundary testing catches off-by-one defects**: Testing `299`/`300`, `599`/`600`, `850`/`851`, and `500.00`/`500.01` guarantees exact inclusive/exclusive inequalities.
- **Simple, focused code is easier to verify**: Writing tests before implementation kept `CreditScoreChecker` concise, readable, and free of unnecessary complexity.
