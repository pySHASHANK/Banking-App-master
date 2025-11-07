import org.w3c.dom.*;
import javax.xml.parsers.*;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.util.*;

public class BankData {
    private final File dataDir = new File("data");
    private final File accountsFile = new File(dataDir, "accounts.xml");
    private final File txFile = new File(dataDir, "transactions.xml");

    public BankData() {
        if (!dataDir.exists()) dataDir.mkdirs();
        try {
            if (!accountsFile.exists()) {
                // create default accounts file with a sample user and accounts
                List<Account> defaults = new ArrayList<>();
                defaults.add(new Account("user1", "Savings", 1000));
                defaults.add(new Account("user1", "Current", 250));
                saveAccounts(defaults);
            }
            if (!txFile.exists()) {
                saveTransactions(new ArrayList<>());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<Account> loadAccounts() throws Exception {
        List<Account> list = new ArrayList<>();
        Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(accountsFile);
        NodeList nodes = doc.getElementsByTagName("account");
        for (int i=0;i<nodes.getLength();i++){
            Element a = (Element) nodes.item(i);
            Account acc = new Account();
            acc.setBalance(Double.parseDouble(a.getAttribute("balance")));
            acc.setOwner(a.getAttribute("owner"));
            acc.setType(a.getAttribute("type"));
            // set id by reflection? use the id attribute via setter is not present; workaround: use toString later
            // As id is generated in constructor, we can't set it easily. We'll use owner+type to identify locally.
            list.add(acc);
        }
        return list;
    }

    public void saveAccounts(List<Account> accounts) throws Exception {
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        DocumentBuilder db = dbf.newDocumentBuilder();
        Document doc = db.newDocument();
        Element root = doc.createElement("accounts");
        doc.appendChild(root);
        for (Account a : accounts) {
            Element ae = doc.createElement("account");
            ae.setAttribute("id", a.getId() == null ? UUID.randomUUID().toString() : a.getId());
            ae.setAttribute("owner", a.getOwner() == null ? "" : a.getOwner());
            ae.setAttribute("type", a.getType() == null ? "" : a.getType());
            ae.setAttribute("balance", String.valueOf(a.getBalance()));
            root.appendChild(ae);
        }
        writeXml(doc, accountsFile);
    }

    public List<Transaction> loadTransactions() throws Exception {
        List<Transaction> list = new ArrayList<>();
        Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(txFile);
        NodeList nodes = doc.getElementsByTagName("transaction");
        for (int i=0;i<nodes.getLength();i++){
            Element t = (Element) nodes.item(i);
            Transaction tx = new Transaction();
            if (t.hasAttribute("id")) tx.setId(t.getAttribute("id"));
            tx.setFromAccountId(t.getAttribute("from"));
            tx.setToAccountId(t.getAttribute("to"));
            tx.setType(t.getAttribute("type"));
            try { tx.setAmount(Double.parseDouble(t.getAttribute("amount"))); } catch(Exception ex) { tx.setAmount(0); }
            tx.setTimestamp(t.getAttribute("timestamp"));
            list.add(tx);
        }
        return list;
    }

    public void appendTransaction(Transaction tx) throws Exception {
        List<Transaction> txs = loadTransactions();
        txs.add(tx);
        saveTransactions(txs);
    }

    public void saveTransactions(List<Transaction> txs) throws Exception {
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        DocumentBuilder db = dbf.newDocumentBuilder();
        Document doc = db.newDocument();
        Element root = doc.createElement("transactions");
        doc.appendChild(root);
        for (Transaction t : txs) {
            Element te = doc.createElement("transaction");
            te.setAttribute("id", t.getId());
            te.setAttribute("from", t.getFromAccountId() == null ? "" : t.getFromAccountId());
            te.setAttribute("to", t.getToAccountId() == null ? "" : t.getToAccountId());
            te.setAttribute("type", t.getType());
            te.setAttribute("amount", String.valueOf(t.getAmount()));
            te.setAttribute("timestamp", t.getTimestamp());
            root.appendChild(te);
        }
        writeXml(doc, txFile);
    }

    private void writeXml(Document doc, File f) throws Exception {
        Transformer t = TransformerFactory.newInstance().newTransformer();
        t.setOutputProperty(OutputKeys.INDENT, "yes");
        DOMSource src = new DOMSource(doc);
        StreamResult r = new StreamResult(f);
        t.transform(src, r);
    }
}
