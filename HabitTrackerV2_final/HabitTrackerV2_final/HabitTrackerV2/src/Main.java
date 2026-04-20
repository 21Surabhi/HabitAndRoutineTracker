import database.DBSetup;
import view.LoginUI;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Initialize all database tables
        DBSetup.initialize();

        // Launch Login UI on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            LoginUI loginUI = new LoginUI();
            loginUI.setVisible(true);
        });
    }
}
