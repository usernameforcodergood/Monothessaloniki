import java.util.*;

public class GameManager {
    public static final double STARTING_BALANCE = 1500.0;
    public static final double PASS_START_BONUS = 200.0;
    public static final double JAIL_RELEASE_FEE = 50.0;
    public static final double WINNING_BALANCE = 10000.0;

    private final List<Player> players;
    private final Board board;
    private final Dice dice;
    private final Random random;
    private final StringBuilder gameLog;
    private final List<QuestCard> questCards;
    private final Map<String, Integer> questUsageCounts;
    private int currentPlayerIndex;
    private boolean gameRunning;
    private boolean rolledThisTurn;
    private int lastDiceRoll;
    private int lastDiceRoll1;
    private int lastDiceRoll2;
    private boolean lastRollFromJail;
    private boolean lastJailEscapeSucceeded;
    private boolean lastJailTransferTriggered;
    private int lastLandedSquareIndex;

    public GameManager(Board board) {
        this.players = new ArrayList<>();
        this.board = board;
        this.dice = new Dice();
        this.random = new Random();
        this.gameLog = new StringBuilder();
        this.questCards = createQuestCards();
        this.questUsageCounts = new HashMap<>();
        this.currentPlayerIndex = 0;
        this.gameRunning = false;
        this.rolledThisTurn = false;
        this.lastDiceRoll = 0;
        this.lastDiceRoll1 = 0;
        this.lastDiceRoll2 = 0;
        this.lastRollFromJail = false;
        this.lastJailEscapeSucceeded = false;
        this.lastJailTransferTriggered = false;
        this.lastLandedSquareIndex = -1;
    }

    public void startGame(int numPlayers) {
        if (numPlayers < 2 || numPlayers > 4) {
            throw new IllegalArgumentException("Το παιχνίδι υποστηρίζει 2 έως 4 παίκτες.");
        }

        players.clear();
        board.resetSquares();
        gameLog.setLength(0);
        questUsageCounts.clear();
        currentPlayerIndex = 0;
        gameRunning = true;
        rolledThisTurn = false;
        lastDiceRoll = 0;
        lastDiceRoll1 = 0;
        lastDiceRoll2 = 0;
        lastRollFromJail = false;
        lastJailEscapeSucceeded = false;
        lastJailTransferTriggered = false;
        lastLandedSquareIndex = -1;

        for (int i = 1; i <= numPlayers; i++) {
            players.add(new Player("Παίκτης " + i, STARTING_BALANCE));
        }

        addLog("Ξεκίνησε νέο παιχνίδι με " + numPlayers + " παίκτες.");
        addLog("Όλοι οι παίκτες ξεκινούν από την Αφετηρία με " + formatMoney(STARTING_BALANCE) + ".");
        addLog("Πρώτος παίζει ο " + getCurrentPlayer().getId() + ".");
    }

    public void playTurn() {
        if (!gameRunning) {
            addLog("Δεν υπάρχει ενεργή παρτίδα.");
            return;
        }
        rollAndMoveCurrentPlayer();
    }

    public int rollAndMoveCurrentPlayer() {
        if (!gameRunning) {
            addLog("Δεν υπάρχει ενεργή παρτίδα.");
            return 0;
        }
        if (rolledThisTurn) {
            addLog("Ο παίκτης έχει ήδη ρίξει ζάρι σε αυτόν τον γύρο.");
            return lastDiceRoll;
        }

        Player player = getCurrentPlayer();
        if (player == null || !player.isActive()) {
            addLog("Δεν υπάρχει διαθέσιμος ενεργός παίκτης.");
            return 0;
        }

        lastJailTransferTriggered = false;
        lastRollFromJail = player.isInJail();
        lastJailEscapeSucceeded = false;
        lastDiceRoll1 = dice.roll();
        lastDiceRoll2 = lastRollFromJail ? dice.roll() : 0;
        lastDiceRoll = lastRollFromJail ? lastDiceRoll1 + lastDiceRoll2 : lastDiceRoll1;
        rolledThisTurn = true;
        addLog("\n" + player.getId() + " έφερε " + lastDiceRoll1 + (lastRollFromJail ? " και " + lastDiceRoll2 : "") + ".");

        if (lastRollFromJail) {
            if (lastDiceRoll1 != lastDiceRoll2) {
                lastLandedSquareIndex = board.findSquareIndexByName("ΦΥΛΑΚΗ");
                addLog(player.getId() + " δεν έφερε διπλά και παραμένει στη Φυλακή.");
                return lastDiceRoll;
            }
            lastJailEscapeSucceeded = true;
            player.setInJail(false);
            addLog(player.getId() + " έφερε διπλά και βγήκε από τη Φυλακή.");
        }

        int previousPosition = player.getPosition();
        boolean passedStart = player.move(lastDiceRoll, board.getTotalSquares());

        if (passedStart && player.getPosition() != 0) {
            player.receive(PASS_START_BONUS);
            addLog(player.getId() + " πέρασε από την Αφετηρία και πήρε " + formatMoney(PASS_START_BONUS) + ".");
        }

        Square square = board.getSquare(player.getPosition());
        lastLandedSquareIndex = square.getIndex();
        addLog("Μετακίνηση: " + previousPosition + " → " + player.getPosition() + " (" + square.getName() + ").");
        square.executeAction(player, this);

        checkBankruptcy(player);
        declareWinner();
        return lastDiceRoll;
    }

    public void endTurn() {
        if (!gameRunning) {
            return;
        }
        if (!rolledThisTurn) {
            addLog("Πρώτα πρέπει να γίνει ρίψη ζαριού.");
            return;
        }

        rolledThisTurn = false;
        lastDiceRoll = 0;
        moveToNextAvailablePlayer();
        if (gameRunning && getCurrentPlayer() != null) {
            addLog("Σειρά έχει ο " + getCurrentPlayer().getId() + ".");
        }
    }

    private void moveToNextAvailablePlayer() {
        if (getActivePlayersCount() <= 1) {
            declareWinner();
            return;
        }

        int checked = 0;
        do {
            currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
            Player candidate = players.get(currentPlayerIndex);
            checked++;

            if (!candidate.isActive()) {
                continue;
            }

            return;
        } while (checked <= players.size() * 2);

        declareWinner();
    }

    public boolean canCurrentPlayerBuyCurrentProperty() {
        if (!gameRunning || !rolledThisTurn) {
            return false;
        }
        Player player = getCurrentPlayer();
        if (player == null) {
            return false;
        }
        Square square = board.getSquare(player.getPosition());
        return square instanceof PropertySquare && ((PropertySquare) square).canBeBoughtBy(player);
    }

    public void buyCurrentProperty() {
        if (!canCurrentPlayerBuyCurrentProperty()) {
            addLog("Δεν υπάρχει διαθέσιμη ιδιοκτησία για αγορά.");
            return;
        }
        Player player = getCurrentPlayer();
        PropertySquare property = (PropertySquare) board.getSquare(player.getPosition());
        property.buy(player);
        addLog(player.getId() + " αγόρασε την ιδιοκτησία " + property.getName() + " με " + formatMoney(property.getCost()) + ".");
        checkBankruptcy(player);
        declareWinner();
    }

    public void checkBankruptcy(Player player) {
        if (player == null || !player.isActive()) {
            return;
        }
        if (player.isBankrupt()) {
            player.setActive(false);
            addLog(player.getId() + " χρεοκόπησε και αφαιρείται από το παιχνίδι.");
            for (PropertySquare property : new ArrayList<>(player.getOwnedProperties())) {
                property.releaseOwner();
            }
            player.clearProperties();
        }
    }

    public void declareWinner() {
        if (!gameRunning) {
            return;
        }

        Player richPlayer = null;
        for (Player p : players) {
            if (p.isActive() && p.getBalance() >= WINNING_BALANCE) {
                richPlayer = p;
                break;
            }
        }

        Player winner = null;
        if (richPlayer != null) {
            winner = richPlayer;
        } else if (getActivePlayersCount() == 1) {
            for (Player p : players) {
                if (p.isActive()) {
                    winner = p;
                    break;
                }
            }
        }

        if (winner != null) {
            addLog("\nΝΙΚΗΤΗΣ: " + winner.getId() + " με " + formatMoney(winner.getBalance()) + ".");
            gameRunning = false;
        }
    }

    public void terminateGameByUser() {
        if (!gameRunning) {
            return;
        }
        Player winner = findPlayerWithHighestBalance();
        addLog("\nΗ παρτίδα τερματίστηκε από τον χρήστη.");
        if (winner != null) {
            addLog("Προσωρινός νικητής με βάση το μεγαλύτερο υπόλοιπο: " + winner.getId() + " (" + formatMoney(winner.getBalance()) + ").");
        }
        gameRunning = false;
    }

    public boolean canCurrentPlayerPayJailReleaseFee() {
        Player player = getCurrentPlayer();
        return gameRunning && player != null && player.isActive() && player.isInJail() && player.getBalance() >= JAIL_RELEASE_FEE;
    }

    public boolean releaseCurrentPlayerFromJailByPayment() {
        Player player = getCurrentPlayer();
        if (player == null || !player.isActive() || !player.isInJail() || player.getBalance() < JAIL_RELEASE_FEE) {
            return false;
        }

        player.pay(JAIL_RELEASE_FEE);
        player.setInJail(false);
        addLog(player.getId() + " πλήρωσε " + formatMoney(JAIL_RELEASE_FEE) + " και βγήκε από τη Φυλακή.");
        checkBankruptcy(player);
        return true;
    }

    private List<QuestCard> createQuestCards() {
        List<QuestCard> cards = new ArrayList<>();
        cards.add(new QuestCard("student_coupon", 4, -1, (player, gm) -> {
            player.receive(150);
            gm.addLog("Random Side Quest: Βρήκες φοιτητικό κουπόνι. Κέρδισες €150.");
        }));
        cards.add(new QuestCard("coffee_expense", 4, -1, (player, gm) -> {
            player.pay(100);
            gm.addLog("Random Side Quest: Έξοδα για καφέδες στην παραλία. Πλήρωσες €100.");
        }));
        cards.add(new QuestCard("work_bonus", 3, -1, (player, gm) -> {
            player.receive(250);
            gm.addLog("Random Side Quest: Πήρες επιβράβευση από εργασία. Κέρδισες €250.");
        }));
        cards.add(new QuestCard("transport_damage", 3, -1, (player, gm) -> {
            player.pay(200);
            gm.addLog("Random Side Quest: Έκτακτη ζημιά στο μεταφορικό μέσο. Πλήρωσες €200.");
        }));
        cards.add(new QuestCard("nearest_station", 2, -1, (player, gm) -> gm.movePlayerToNearestStation(player)));
        cards.add(new QuestCard("back_three", 2, -1, (player, gm) -> gm.movePlayerBackThreeSpaces(player)));
        cards.add(new QuestCard("bank_dividend", 3, -1, (player, gm) -> {
            player.receive(120);
            gm.addLog("Random Side Quest: Η τράπεζα σου έδωσε μέρισμα. Κέρδισες €120.");
        }));
        cards.add(new QuestCard("city_fee", 3, -1, (player, gm) -> {
            player.pay(150);
            gm.addLog("Random Side Quest: Πλήρωσες δημοτικά τέλη. Έφυγαν €150.");
        }));
        cards.add(new QuestCard("go_start", 1, 2, (player, gm) -> gm.advancePlayerToStart(player)));
        cards.add(new QuestCard("go_jail", 1, -1, (player, gm) -> {
            gm.addLog("Random Side Quest: Πήγαινε στη Φυλακή και περίμενε διπλά για να βγεις.");
            gm.sendToJail(player);
        }));
        return cards;
    }

    private QuestCard chooseQuestCard() {
        List<QuestCard> available = new ArrayList<>();
        int totalWeight = 0;
        for (QuestCard card : questCards) {
            int uses = questUsageCounts.getOrDefault(card.key, 0);
            if (card.maxUses >= 0 && uses >= card.maxUses) {
                continue;
            }
            available.add(card);
            totalWeight += card.weight;
        }

        if (available.isEmpty() || totalWeight <= 0) {
            return null;
        }

        int pick = random.nextInt(totalWeight);
        for (QuestCard card : available) {
            pick -= card.weight;
            if (pick < 0) {
                return card;
            }
        }
        return available.get(available.size() - 1);
    }

    public void drawRandomQuest(Player player) {
        if (player == null || !player.isActive()) {
            return;
        }

        QuestCard card = chooseQuestCard();
        if (card == null) {
            addLog("Random Side Quest: Δεν υπάρχει διαθέσιμη κάρτα.");
            return;
        }

        questUsageCounts.put(card.key, questUsageCounts.getOrDefault(card.key, 0) + 1);
        card.effect.apply(player, this);
        checkBankruptcy(player);
        declareWinner();
    }

    private void advancePlayerToStart(Player player) {
        if (player == null || !player.isActive()) {
            return;
        }

        movePlayerTo(player, 0);
        player.receive(PASS_START_BONUS);
        addLog("Random Side Quest: Πήγαινε στην Αφετηρία και πάρε " + formatMoney(PASS_START_BONUS) + ".");
    }

    private void movePlayerBackThreeSpaces(Player player) {
        if (player == null || !player.isActive()) {
            return;
        }

        int totalSquares = board.getTotalSquares();
        int previousPosition = player.getPosition();
        int targetPosition = (previousPosition - 3 + totalSquares) % totalSquares;
        movePlayerTo(player, targetPosition);
        Square square = board.getSquare(targetPosition);
        addLog("Random Side Quest: Πήγαινε 3 τετράγωνα πίσω.");
        addLog("Μετακίνηση: " + previousPosition + " → " + targetPosition + " (" + square.getName() + ").");
        square.executeAction(player, this);
    }

    private void movePlayerToNearestStation(Player player) {
        if (player == null || !player.isActive()) {
            return;
        }

        int targetIndex = findNearestStationIndex(player.getPosition());
        if (targetIndex < 0) {
            addLog("Random Side Quest: Δεν βρέθηκε σιδηροδρομικός σταθμός.");
            return;
        }

        int previousPosition = player.getPosition();
        movePlayerTo(player, targetIndex);
        if (targetIndex < previousPosition) {
            player.receive(PASS_START_BONUS);
            addLog(player.getId() + " πέρασε από την Αφετηρία και πήρε " + formatMoney(PASS_START_BONUS) + ".");
        }

        Square square = board.getSquare(targetIndex);
        addLog("Random Side Quest: Πήγαινε στον πιο κοντινό σιδηροδρομικό σταθμό — " + square.getName() + ".");

        if (square instanceof PropertySquare) {
            PropertySquare station = (PropertySquare) square;
            Player owner = station.getOwner();
            if (owner == null) {
                addLog("Ο σταθμός είναι ελεύθερος.");
            } else if (owner == player) {
                addLog("Ο σταθμός είναι δικός σου. Έμεινες εκεί.");
            } else {
                double doubleRent = station.getRent() * 2;
                station.payRent(player, doubleRent);
                addLog(player.getId() + " πλήρωσε διπλό ενοίκιο " + formatMoney(doubleRent) + " στον " + owner.getId() + ".");
            }
        }
    }

    private int findNearestStationIndex(int fromPosition) {
        int totalSquares = board.getTotalSquares();
        int bestIndex = -1;
        int bestDistance = Integer.MAX_VALUE;

        for (int i = 0; i < totalSquares; i++) {
            Square square = board.getSquare(i);
            if (!square.getName().startsWith("ΜΕΤΡΟ")) {
                continue;
            }

            int distance = (i - fromPosition + totalSquares) % totalSquares;
            if (distance == 0) {
                distance = totalSquares;
            }
            if (distance < bestDistance) {
                bestDistance = distance;
                bestIndex = i;
            }
        }
        return bestIndex;
    }

    public void sendToJail(Player player) {
        if (player == null || !player.isActive()) {
            return;
        }

        int jailIndex = board.findSquareIndexByName("ΦΥΛΑΚΗ");
        if (jailIndex >= 0) {
            movePlayerTo(player, jailIndex);
            player.setInJail(true);
            player.setTurnsToWait(0);
            lastJailTransferTriggered = true;
            addLog("BUSTED! Ο " + player.getId() + " πηγαίνει στη Φυλακή.");
        }
    }

    private interface QuestEffect {
        void apply(Player player, GameManager gameManager);
    }

    private static final class QuestCard {
        private final String key;
        private final int weight;
        private final int maxUses;
        private final QuestEffect effect;

        private QuestCard(String key, int weight, int maxUses, QuestEffect effect) {
            this.key = key;
            this.weight = weight;
            this.maxUses = maxUses;
            this.effect = effect;
        }
    }

    public void movePlayerTo(Player player, int position) {
        if (position >= 0 && position < board.getTotalSquares()) {
            player.setPosition(position);
        }
    }

    public Player getCurrentPlayer() {
        if (players.isEmpty() || currentPlayerIndex < 0 || currentPlayerIndex >= players.size()) {
            return null;
        }
        return players.get(currentPlayerIndex);
    }

    public List<Player> getPlayers() {
        return Collections.unmodifiableList(players);
    }

    public List<Player> getPlayersByBalanceDescending() {
        List<Player> ranking = new ArrayList<>(players);
        Map<Player, Integer> originalOrder = new IdentityHashMap<>();
        for (int i = 0; i < players.size(); i++) {
            originalOrder.put(players.get(i), i);
        }
        ranking.sort(Comparator.comparingDouble(Player::getBalance)
                .reversed()
                .thenComparingInt(originalOrder::get));
        return Collections.unmodifiableList(ranking);
    }

    public boolean isGameRunning() {
        return gameRunning;
    }

    public boolean hasRolledThisTurn() {
        return rolledThisTurn;
    }

    public int getLastDiceRoll() {
        return lastDiceRoll;
    }

    public int getLastDiceRoll1() {
        return lastDiceRoll1;
    }

    public int getLastDiceRoll2() {
        return lastDiceRoll2;
    }

    public boolean wasLastRollFromJail() {
        return lastRollFromJail;
    }

    public boolean didLastJailEscapeSucceed() {
        return lastJailEscapeSucceeded;
    }

    public boolean wasLastJailTransferTriggered() {
        return lastJailTransferTriggered;
    }

    public Square getLastLandedSquare() {
        if (lastLandedSquareIndex < 0) {
            return null;
        }
        return board.getSquare(lastLandedSquareIndex);
    }

    public int getActivePlayersCount() {
        int count = 0;
        for (Player p : players) {
            if (p.isActive()) {
                count++;
            }
        }
        return count;
    }

    private Player findPlayerWithHighestBalance() {
        Player best = null;
        for (Player p : players) {
            if (best == null || p.getBalance() > best.getBalance()) {
                best = p;
            }
        }
        return best;
    }

    public void addLog(String message) {
        gameLog.append(message).append('\n');
    }

    public String getStatusText() {
        StringBuilder text = new StringBuilder();
        text.append("ΚΑΤΑΣΤΑΣΗ ΠΑΙΚΤΩΝ\n");
        for (Player p : players) {
            text.append(p.getId())
                    .append(" | Θέση: ").append(p.getPosition())
                    .append(" | Χρήματα: ").append(formatMoney(p.getBalance()))
                    .append(" | ").append(p.isActive() ? "Ενεργός" : "Χρεοκοπημένος")
                    .append("\n");
            if (!p.getOwnedProperties().isEmpty()) {
                text.append("  Ιδιοκτησίες: ");
                for (int i = 0; i < p.getOwnedProperties().size(); i++) {
                    if (i > 0) {
                        text.append(", ");
                    }
                    text.append(p.getOwnedProperties().get(i).getName());
                }
                text.append("\n");
            }
        }
        text.append("\nΙΣΤΟΡΙΚΟ\n").append(gameLog);
        return text.toString();
    }

    public String getGameLogText() {
        return gameLog.toString();
    }

    public String formatMoney(double amount) {
        return String.format("€%.0f", amount);
    }
}
