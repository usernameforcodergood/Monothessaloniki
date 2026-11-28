public abstract class Square {
    protected final String name;
    protected final int index;

    public Square(String name, int index) {
        this.name = name;
        this.index = index;
    }

    public abstract void executeAction(Player player, GameManager gameManager);

    public String getName() {
        return name;
    }

    public int getIndex() {
        return index;
    }
}
