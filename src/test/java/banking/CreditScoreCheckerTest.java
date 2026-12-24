package banking;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class CreditScoreCheckerTest {

    @Test
    void testClosedAccountRejectedRegardlessOfScore() {
        CreditScoreChecker checker = new CreditScoreChecker();
        assertFalse(checker.checkCreditScore(750, 200.0, "Closed"));
        assertFalse(checker.checkCreditScore(100, 200.0, "Closed"));
    }

    @Test
    void testSuspendedAccountRejectedRegardlessOfScore() {
        CreditScoreChecker checker = new CreditScoreChecker();
        assertFalse(checker.checkCreditScore(750, 200.0, "Suspended"));
        assertFalse(checker.checkCreditScore(900, 200.0, "Suspended"));
    }

    @Test
    void testUnverifiedAccountRejected() {
        CreditScoreChecker checker = new CreditScoreChecker();
        assertFalse(checker.checkCreditScore(700, 200.0, "Unverified"));
    }

    @Test
    void testCreditScoreBelowMinimumThrowsException() {
        CreditScoreChecker checker = new CreditScoreChecker();
        IllegalArgumentException ex = assertThrows(
            IllegalArgumentException.class,
            () -> checker.checkCreditScore(299, 200.0, "Verified")
        );
        assertEquals("Invalid credit score. Score must be between 300 and 850.", ex.getMessage());
    }

    @Test
    void testCreditScoreAboveMaximumThrowsException() {
        CreditScoreChecker checker = new CreditScoreChecker();
        IllegalArgumentException ex = assertThrows(
            IllegalArgumentException.class,
            () -> checker.checkCreditScore(851, 200.0, "Verified")
        );
        assertEquals("Invalid credit score. Score must be between 300 and 850.", ex.getMessage());
    }

    @Test
    void testLowToMediumValueApprovedForAnyValidScore() {
        CreditScoreChecker checker = new CreditScoreChecker();
        assertTrue(checker.checkCreditScore(300, 500.0, "Verified"));
        assertTrue(checker.checkCreditScore(550, 250.0, "Verified"));
        assertTrue(checker.checkCreditScore(850, 500.0, "Verified"));
    }

    @Test
    void testHighValueApprovedAtOrAboveThreshold() {
        CreditScoreChecker checker = new CreditScoreChecker();
        assertTrue(checker.checkCreditScore(600, 500.01, "Verified"));
        assertTrue(checker.checkCreditScore(850, 1000.0, "Verified"));
    }

    @Test
    void testHighValueDeniedBelowThresholdWithMessage() {
        CreditScoreChecker checker = new CreditScoreChecker();
        assertFalse(checker.checkCreditScore(599, 500.01, "Verified"));
        assertEquals(
            "Transaction denied: Credit score below 600 threshold for high-value requests.",
            checker.getLastMessage()
        );
    }
}
