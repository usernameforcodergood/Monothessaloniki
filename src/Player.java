import java.util.*;

public class Player {
    private final String id;
    private double balance;
    private int position;
    private boolean isActive;
    private int turnsToWait;
    private boolean inJail;
    private final List<PropertySquare> ownedProperties;

    public Player(String id, double initialBalance) {
        this.id = id;
        this.balance = initialBalance;
        this.position = 0;
        this.isActive = true;
        this.turnsToWait = 0;
        this.inJail = false;
        this.ownedProperties = new ArrayList<>();
    }

    public boolean move(int steps, int totalSquares) {
        if (steps < 0) {
            throw new IllegalArgumentException("Τα βήματα πρέπει να είναι μη αρνητικά.");
        }
        int oldPosition = position;
        position = (position + steps) % totalSquares;
        return oldPosition + steps >= totalSquares;
    }

    public void pay(double amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Το ποσό πληρωμής δεν μπορεί να είναι αρνητικό.");
        }
        balance -= amount;
    }

    public void receive(double amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Το ποσό είσπραξης δεν μπορεί να είναι αρνητικό.");
        }
        balance += amount;
    }

    public void addProperty(PropertySquare property) {
        if (property != null && !ownedProperties.contains(property)) {
            ownedProperties.add(property);
        }
    }

    public boolean isBankrupt() {
        return balance <= 0;
    }

    public void clearProperties() {
        ownedProperties.clear();
    }

    public String getId() {
        return id;
    }

    public double getBalance() {
        return balance;
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public int getTurnsToWait() {
        return turnsToWait;
    }

    public void setTurnsToWait(int turnsToWait) {
        this.turnsToWait = Math.max(0, turnsToWait);
    }

    public void decreaseTurnsToWait() {
        if (turnsToWait > 0) {
            turnsToWait--;
        }
    }

    public boolean isInJail() {
        return inJail;
    }

    public void setInJail(boolean inJail) {
        this.inJail = inJail;
    }

    public List<PropertySquare> getOwnedProperties() {
        return Collections.unmodifiableList(ownedProperties);
    }
}
