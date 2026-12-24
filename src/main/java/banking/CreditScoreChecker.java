package banking;

public class CreditScoreChecker {
    private String lastMessage = "";

    public boolean checkCreditScore(int creditScore, double amount, String accountStatus) {
        lastMessage = "";
        if (accountStatus.equals("Closed") || accountStatus.equals("Suspended")) {
            return false;
        }
        if (creditScore < 300 || creditScore > 850) {
            throw new IllegalArgumentException("Invalid credit score. Score must be between 300 and 850.");
        }
        if (!accountStatus.equals("Verified")) {
            return false;
        }
        if (amount <= 500.0) {
            return true;
        }
        if (creditScore >= 600) {
            return true;
        }
        lastMessage = "Transaction denied: Credit score below 600 threshold for high-value requests.";
        return false;
    }

    public String getLastMessage() {
        return lastMessage;
    }
}
