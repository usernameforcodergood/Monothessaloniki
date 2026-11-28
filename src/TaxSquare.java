public class TaxSquare extends Square {
    private final double taxAmount;

    public TaxSquare(String name, int index, double taxAmount) {
        super(name, index);
        this.taxAmount = taxAmount;
    }

    @Override
    public void executeAction(Player player, GameManager gameManager) {
        player.pay(taxAmount);
        gameManager.addLog(player.getId() + " πλήρωσε " + gameManager.formatMoney(taxAmount) + " στο τετράγωνο " + name + ".");
        gameManager.checkBankruptcy(player);
    }

    public double getTaxAmount() {
        return taxAmount;
    }
}
