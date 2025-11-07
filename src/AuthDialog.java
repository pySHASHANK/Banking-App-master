import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class AuthDialog extends JDialog {
    private String username = null;

    public AuthDialog(Frame owner) {
        super(owner, "Login", true);
        setLayout(new BorderLayout());
        JPanel p = new JPanel(new GridLayout(2,2,8,8));
        JTextField userField = new JTextField();
        JPasswordField passField = new JPasswordField();
        p.add(new JLabel("Username:")); p.add(userField);
        p.add(new JLabel("Password:")); p.add(passField);
        add(p, BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        JButton login = new JButton("Login");
        JButton cancel = new JButton("Cancel");
        buttons.add(login); buttons.add(cancel);
        add(buttons, BorderLayout.SOUTH);

        // simple in-memory users (local only)
        Map<String,String> users = new HashMap<>();
        users.put("user1","password");
        users.put("admin","admin");

        login.addActionListener(e -> {
            String u = userField.getText().trim();
            String ptxt = new String(passField.getPassword());
            if (users.containsKey(u) && users.get(u).equals(ptxt)) {
                username = u;
                setVisible(false);
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials (try user1/password)");
            }
        });
        cancel.addActionListener(e -> {
            username = null; setVisible(false);
        });

        // make dialog larger for easier input
        setPreferredSize(new Dimension(480,150));
        pack();
        setLocationRelativeTo(owner);
    }

    public static String showLogin(Frame owner) {
        AuthDialog d = new AuthDialog(owner);
        d.setVisible(true);
        return d.username;
    }
}
