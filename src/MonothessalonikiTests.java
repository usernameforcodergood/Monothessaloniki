public class MonothessalonikiTests {
    public static void main(String[] args) {
        testPlayerMovementAndStartPass();
        testPropertyPurchase();
        testRentPayment();
        testTaxPayment();
        testBankruptcyReleasesProperties();
        testRankingByBalance();
        testJailTransferMarksPlayerInJail();
        System.out.println("Όλα τα ενδεικτικά tests ολοκληρώθηκαν επιτυχώς.");
    }

    private static void testPlayerMovementAndStartPass() {
        Player player = new Player("P1", 1500);
        player.setPosition(30);
        boolean passedStart = player.move(4, 32);
        assertTrue(passedStart, "Ο παίκτης πρέπει να περάσει από την Αφετηρία.");
        assertEquals(2, player.getPosition(), "Η νέα θέση πρέπει να είναι 2.");
    }

    private static void testPropertyPurchase() {
        Player player = new Player("P1", 1500);
        PropertySquare property = new PropertySquare("ΚΑΜΑΡΑ", 1, 120, 20);
        property.buy(player);
        assertEquals(player, property.getOwner(), "Η ιδιοκτησία πρέπει να ανήκει στον P1.");
        assertEquals(1380.0, player.getBalance(), "Το υπόλοιπο πρέπει να μειωθεί κατά το κόστος αγοράς.");
        assertTrue(player.getOwnedProperties().contains(property), "Η ιδιοκτησία πρέπει να μπει στη λίστα του παίκτη.");
    }

    private static void testRentPayment() {
        Player owner = new Player("P1", 1500);
        Player visitor = new Player("P2", 1500);
        PropertySquare property = new PropertySquare("ΡΟΤΟΝΤΑ", 3, 120, 20);
        property.buy(owner);
        property.payRent(visitor);
        assertEquals(1480.0, visitor.getBalance(), "Ο επισκέπτης πρέπει να πληρώσει ενοίκιο.");
        assertEquals(1400.0, owner.getBalance(), "Ο ιδιοκτήτης πρέπει να λάβει ενοίκιο μετά την αγορά.");
    }

    private static void testTaxPayment() {
        Player player = new Player("P1", 1500);
        GameManager gm = new GameManager(new Board());
        TaxSquare tax = new TaxSquare("ΠΡΟΣΤΙΜΟ ΟΑΣΘ", 2, 150);
        tax.executeAction(player, gm);
        assertEquals(1350.0, player.getBalance(), "Το πρόστιμο πρέπει να αφαιρεθεί από τον παίκτη.");
    }

    private static void testBankruptcyReleasesProperties() {
        Board board = new Board();
        GameManager gm = new GameManager(board);
        Player player = new Player("P1", 100);
        PropertySquare property = new PropertySquare("ΔΕΘ", 19, 400, 80);
        property.buy(new Player("Owner", 1500));
        property.releaseOwner();
        property.buy(player);
        player.pay(1000);
        gm.checkBankruptcy(player);
        assertTrue(!player.isActive(), "Ο παίκτης πρέπει να γίνει μη ενεργός μετά τη χρεοκοπία.");
    }

    private static void testRankingByBalance() {
        Board board = new Board();
        GameManager gm = new GameManager(board);
        gm.startGame(4);

        Player first = gm.getPlayers().get(0);
        Player second = gm.getPlayers().get(1);
        Player third = gm.getPlayers().get(2);
        Player fourth = gm.getPlayers().get(3);

        first.receive(200);
        second.pay(100);
        third.receive(50);
        fourth.pay(300);

        assertEquals(first, gm.getPlayersByBalanceDescending().get(0), "Ο πρώτος στη λίστα πρέπει να είναι ο πλουσιότερος παίκτης.");
        assertEquals(third, gm.getPlayersByBalanceDescending().get(1), "Ο δεύτερος στη λίστα πρέπει να ακολουθεί με βάση τα χρήματα.");
        assertEquals(second, gm.getPlayersByBalanceDescending().get(2), "Η κατάταξη πρέπει να είναι φθίνουσα.");
        assertEquals(fourth, gm.getPlayersByBalanceDescending().get(3), "Ο τελευταίος πρέπει να έχει τα λιγότερα χρήματα.");
    }

    private static void testJailTransferMarksPlayerInJail() {
        Board board = new Board();
        GameManager gm = new GameManager(board);
        Player player = new Player("P1", 1500);

        gm.sendToJail(player);

        assertTrue(player.isInJail(), "Ο παίκτης πρέπει να σημαδεύεται ως έγκλειστος στη Φυλακή.");
        assertEquals(board.findSquareIndexByName("ΦΥΛΑΚΗ"), player.getPosition(), "Ο παίκτης πρέπει να μεταφερθεί στη Φυλακή.");
        assertTrue(gm.wasLastJailTransferTriggered(), "Η μεταφορά στη Φυλακή πρέπει να καταγράφεται για το UI.");
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void assertEquals(double expected, double actual, String message) {
        if (Math.abs(expected - actual) > 0.0001) {
            throw new AssertionError(message + " Αναμενόταν: " + expected + ", βρέθηκε: " + actual);
        }
    }

    private static void assertEquals(int expected, int actual, String message) {
        if (expected != actual) {
            throw new AssertionError(message + " Αναμενόταν: " + expected + ", βρέθηκε: " + actual);
        }
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (expected != actual) {
            throw new AssertionError(message);
        }
    }
}
