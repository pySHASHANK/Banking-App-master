

import com.formdev.flatlaf.FlatDarkLaf;
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        // enable modern UI
        FlatDarkLaf.setup();

        SwingUtilities.invokeLater(() -> {
            new BankUI().setVisible(true);
        });
    }
}