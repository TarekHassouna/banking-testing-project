const STORAGE_KEY = "banking_testing_accounts_v1";
const AUDIT_KEY = "banking_testing_audit_v1";
const SESSION_KEY = "banking_testing_session_v1";
const DAILY_TRANSFER_LIMIT = 1000.0;

const DEFAULT_ACCOUNTS = [
    {
        accountNumber: "ACC-1001",
        name: "John Doe",
        balance: 1000.0,
        status: "Verified",
        creditScore: 720,
        statements: [
            { date: "2026-12-20 09:30", type: "Opening Balance", amount: 1000.0, balanceAfter: 1000.0 }
        ]
    },
    {
        accountNumber: "ACC-1002",
        name: "Sara Ahmed",
        balance: 750.0,
        status: "Suspended",
        creditScore: 580,
        statements: [
            { date: "2026-12-19 14:15", type: "Opening Balance", amount: 750.0, balanceAfter: 750.0 }
        ]
    },
    {
        accountNumber: "ACC-1003",
        name: "Omar Hassan",
        balance: 300.0,
        status: "Closed",
        creditScore: 650,
        statements: [
            { date: "2026-12-18 11:00", type: "Account Closed", amount: 0.0, balanceAfter: 300.0 }
        ]
    },
    {
        accountNumber: "ACC-1004",
        name: "Mona Khaled",
        balance: 0.0,
        status: "Unverified",
        creditScore: 610,
        statements: []
    },
    {
        accountNumber: "ACC-1005",
        name: "Youssef Ali",
        balance: 2500.0,
        status: "Verified",
        creditScore: 550,
        statements: [
            { date: "2026-12-21 16:00", type: "Opening Balance", amount: 2500.0, balanceAfter: 2500.0 }
        ]
    }
];

function getAccounts() {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) {
        saveAccounts(DEFAULT_ACCOUNTS);
        return JSON.parse(JSON.stringify(DEFAULT_ACCOUNTS));
    }
    return JSON.parse(raw);
}

function saveAccounts(accounts) {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(accounts));
}

function resetDemoData() {
    saveAccounts(DEFAULT_ACCOUNTS);
    localStorage.setItem(AUDIT_KEY, JSON.stringify([]));
}

function getAuditLog() {
    const raw = localStorage.getItem(AUDIT_KEY);
    return raw ? JSON.parse(raw) : [];
}

function addAuditEntry(message) {
    const log = getAuditLog();
    log.unshift({
        time: new Date().toLocaleTimeString(),
        message: message
    });
    localStorage.setItem(AUDIT_KEY, JSON.stringify(log.slice(0, 50)));
}

function getSession() {
    const raw = localStorage.getItem(SESSION_KEY);
    return raw ? JSON.parse(raw) : null;
}

function setSession(session) {
    localStorage.setItem(SESSION_KEY, JSON.stringify(session));
}

function clearSession() {
    localStorage.removeItem(SESSION_KEY);
}

function findAccount(accNo) {
    return getAccounts().find(a => a.accountNumber === accNo) || null;
}

function ensureAccountExists(accNo) {
    const accounts = getAccounts();
    let acc = accounts.find(a => a.accountNumber === accNo);
    if (!acc) {
        acc = {
            accountNumber: accNo,
            name: "Client " + accNo,
            balance: 1000.0,
            status: "Verified",
            creditScore: 700,
            statements: []
        };
        accounts.push(acc);
        saveAccounts(accounts);
    }
    return acc;
}

function formatMoney(val) {
    return "$" + Number(val).toLocaleString("en-US", { minimumFractionDigits: 2, maximumFractionDigits: 2 });
}

function statusClass(status) {
    if (status === "Verified") return "status-verified";
    if (status === "Suspended") return "status-suspended";
    if (status === "Closed") return "status-closed";
    return "status-unverified";
}

function applyTransition(accountNumber, trigger) {
    const accounts = getAccounts();
    const acc = accounts.find(a => a.accountNumber === accountNumber);
    if (!acc) return { ok: false, message: "Account not found." };

    const oldStatus = acc.status;
    let nextStatus = null;

    if ((trigger === "Verify" || trigger === "AdminVerify") && oldStatus === "Unverified") {
        nextStatus = "Verified";
    } else if (trigger === "AdminReject" && oldStatus === "Unverified") {
        nextStatus = "Closed";
    } else if (trigger === "Violation" && oldStatus === "Verified") {
        nextStatus = "Suspended";
    } else if (trigger === "Appeal" && oldStatus === "Suspended") {
        nextStatus = "Verified";
    } else if ((trigger === "AdminClose" || trigger === "AdminAction") && oldStatus !== "Closed") {
        nextStatus = "Closed";
    }

    if (!nextStatus) {
        addAuditEntry("BLOCKED illegal transition [" + trigger + "] on " + accountNumber + " (" + oldStatus + ")");
        return { ok: false, message: "Illegal transition from " + oldStatus + " via " + trigger };
    }

    acc.status = nextStatus;
    saveAccounts(accounts);
    addAuditEntry(accountNumber + ": " + oldStatus + " -> " + nextStatus + " (" + trigger + ")");
    return { ok: true, oldStatus: oldStatus, newStatus: nextStatus };
}

function checkCreditScore(creditScore, amount, status) {
    if (status === "Closed" || status === "Suspended") {
        return { ok: false, message: "Transaction blocked by account state." };
    }
    if (creditScore < 300 || creditScore > 850) {
        return { ok: false, message: "Invalid credit score. Score must be between 300 and 850." };
    }
    if (amount > 500.0 && creditScore < 600) {
        return { ok: false, message: "Transaction denied: Credit score below 600 threshold for high-value requests." };
    }
    return { ok: true };
}
