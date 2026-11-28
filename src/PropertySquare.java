public class PropertySquare extends Square {
    private final double cost;
    private final double rent;
    private Player owner;

    public PropertySquare(String name, int index, double cost, double rent) {
        super(name, index);
        this.cost = cost;
        this.rent = rent;
        this.owner = null;
    }

    public boolean canBeBoughtBy(Player player) {
        return owner == null && player != null && player.isActive() && player.getBalance() >= cost;
    }

    public void buy(Player player) {
        if (!canBeBoughtBy(player)) {
            return;
        }
        player.pay(cost);
        owner = player;
        player.addProperty(this);
    }

    public void payRent(Player player) {
        if (owner == null || owner == player || player == null) {
            return;
        }
        player.pay(rent);
        owner.receive(rent);
    }

    public void payRent(Player player, double rentAmount) {
        if (owner == null || owner == player || player == null || rentAmount < 0) {
            return;
        }
        player.pay(rentAmount);
        owner.receive(rentAmount);
    }

    @Override
    public void executeAction(Player player, GameManager gameManager) {
        if (owner == null) {
            gameManager.addLog("Η ιδιοκτησία " + name + " είναι διαθέσιμη. Κόστος: " + gameManager.formatMoney(cost) + ", ενοίκιο: " + gameManager.formatMoney(rent) + ".");
            if (player.getBalance() < cost) {
                gameManager.addLog("Ο " + player.getId() + " δεν έχει αρκετά χρήματα για αγορά.");
            } else {
                gameManager.addLog("Μπορεί να γίνει αγορά από το αντίστοιχο κουμπί.");
            }
        } else if (owner == player) {
            gameManager.addLog("Η ιδιοκτησία " + name + " ανήκει ήδη στον " + player.getId() + ".");
        } else {
            payRent(player);
            gameManager.addLog(player.getId() + " πλήρωσε ενοίκιο " + gameManager.formatMoney(rent) + " στον " + owner.getId() + " για την ιδιοκτησία " + name + ".");
            gameManager.checkBankruptcy(player);
        }
    }

    public void releaseOwner() {
        owner = null;
    }

    public double getCost() {
        return cost;
    }

    public double getRent() {
        return rent;
    }

    public Player getOwner() {
        return owner;
    }
}
