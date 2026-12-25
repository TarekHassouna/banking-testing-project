# UI Testing Checklist & UI Bug List (Section C)

## Automated Selenium Test Suite
Automated browser tests are implemented in `src/test/java/banking/SeleniumUITest.java` (`@Tag("ui")`).
Verified passing: **4/4 tests PASS** in headless Chrome.
To execute with Chrome:
```bash
mvn test -Dtest=SeleniumUITest -Dgroups=ui -DexcludedGroups=none
```

---

## Manual UI Testing Checklist

### Page 1: Login & Role Selection (`ui/login.html`)
- [x] Blank Client ID displays exact error: `Client ID cannot be blank.`
- [x] Malformed Client ID (not `ACC-XXXX`, 8 chars) displays: `Invalid format. Expected format: ACC-XXXX.`
- [x] Password shorter than 4 chars displays: `Password must be at least 4 characters long.`
- [x] Password longer than 8 chars displays: `Password cannot exceed 8 characters.`
- [x] Password with special characters displays: `Password must contain alphanumeric characters only.`
- [x] Submitting without choosing a role displays: `Please select a user role.`
- [x] Selecting **Client** with valid credentials routes to `dashboard.html`.
- [x] Selecting **Administrator** with valid credentials routes to `admin.html`.

### Page 2: Client Dashboard (`ui/dashboard.html`)
- [x] Displays Client Name, Account Number, Current Balance, Credit Score, and Status Label.
- [x] Status Label dynamically styled: **Green** (`Verified`), **Orange** (`Suspended`), **Red** (`Closed`), **Gray** (`Unverified`).
- [x] `Verified` account: Deposit, Withdraw, Transfer, and View Statement buttons all enabled.
- [x] `Suspended` account: Withdraw and Transfer buttons automatically disabled (`disabled` attribute).
- [x] `Closed` account: Deposit, Withdraw, and Transfer buttons all disabled (`disabled` attribute).
- [x] Entering negative numbers, zero, or non-numeric text displays inline validation error and blocks submission.
- [x] Successful Deposit / Withdraw / Transfer updates balance immediately, logs statement entry, and shows success notification.
- [x] High-value withdrawal/transfer (`> $500`) for a client with credit score `< 600` (e.g., `ACC-1005`) is denied with the exact credit score error message.

### Page 3: Admin Workflow (`ui/admin.html`)
- [x] Displays all client accounts with Account Number, Owner Name, Balance, Credit Score, Status badge, and lifecycle action buttons.
- [x] Only valid transitions from the State Transition Matrix are enabled per row; illegal actions (e.g., `Appeal` on `Closed`) are disabled and blocked.
- [x] Clicking **Suspend** instantly updates the table status label, logs to the Audit Log pane, and synchronizes to `dashboard.html` in real time via `localStorage`.

---

## UI Bug List & UX Findings (Analyzed & Resolved)

- **UI-BUG-01 (Login Format Enforcement)**: Without strict regex validation (`/^ACC-\d{4}$/`), partial IDs such as `ACC-12` or `ACC-12345` could bypass length checks. *Resolution*: Enforced exact 8-character prefix + 4-digit regex check with required error message.
- **UI-BUG-02 (Non-Numeric Input in Amount Field)**: Using `type="number"` alone lets users type `e`, `+`, or `-` on some browsers without clear inline feedback. *Resolution*: Validated raw string via `isNaN(Number(raw))` and `val <= 0` with immediate inline `#inputError` feedback.
- **UI-BUG-03 (State Bypass via DevTools)**: Disabling buttons only visually in CSS allows automated scripts to trigger click handlers on `Suspended` or `Closed` accounts. *Resolution*: Added both the HTML `disabled` attribute AND defensive state guards inside every click handler.
- **UI-BUG-04 (Stale Client State After Admin Suspension)**: If an admin suspends an account while the client dashboard is open in another tab, the dashboard could display stale `Verified` status. *Resolution*: Added `window.addEventListener("storage", renderDashboard)` for real-time cross-tab synchronization.
- **UI-BUG-05 (Self-Transfer Edge Case)**: Entering one's own Account Number as the Transfer target could appear to succeed without moving funds. *Resolution*: Blocked self-transfers explicitly (`target.accountNumber === source.accountNumber`).
