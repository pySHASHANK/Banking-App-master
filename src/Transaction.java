import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

public class Transaction {
    private String id;
    private String fromAccountId;
    private String toAccountId;
    private String type; // DEPOSIT, WITHDRAW, TRANSFER
    private double amount;
    private String timestamp;

    public Transaction() { this.id = UUID.randomUUID().toString(); }

    public Transaction(String from, String to, String type, double amount) {
        this.id = UUID.randomUUID().toString();
        this.fromAccountId = from;
        this.toAccountId = to;
        this.type = type;
        this.amount = amount;
        this.timestamp = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss").format(new Date());
    }

    public String getId() { return id; }
    public String getFromAccountId() { return fromAccountId; }
    public String getToAccountId() { return toAccountId; }
    public String getType() { return type; }
    public double getAmount() { return amount; }
    public String getTimestamp() { return timestamp; }
    // setters for XML deserialization
    public void setId(String id) { this.id = id; }
    public void setFromAccountId(String from) { this.fromAccountId = from; }
    public void setToAccountId(String to) { this.toAccountId = to; }
    public void setType(String type) { this.type = type; }
    public void setAmount(double amount) { this.amount = amount; }
    public void setTimestamp(String ts) { this.timestamp = ts; }
}
