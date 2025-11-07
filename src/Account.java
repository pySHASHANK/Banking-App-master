import java.util.UUID;

public class Account {
    private String id;
    private String owner; // username
    private String type; // savings/current
    private double balance;

    public Account() {
        this.id = UUID.randomUUID().toString();
    }

    public Account(String owner, String type, double balance) {
        this.id = UUID.randomUUID().toString();
        this.owner = owner;
        this.type = type;
        this.balance = balance;
    }

    public String getId() { return id; }
    public String getOwner() { return owner; }
    public String getType() { return type; }
    public double getBalance() { return balance; }

    public void setOwner(String owner) { this.owner = owner; }
    public void setType(String type) { this.type = type; }
    public void setBalance(double balance) { this.balance = balance; }
    public void setId(String id) { this.id = id; }

    public void deposit(double amount) { balance += amount; }
    public boolean withdraw(double amount) {
        if (amount <= balance) { balance -= amount; return true; }
        return false;
    }

    @Override
    public String toString() {
        return String.format("%s (%s) - %.2f", type, id.substring(0,8), balance);
    }
}
