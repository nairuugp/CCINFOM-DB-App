import database.DBConnection;
import javax.swing.JOptionPane;
import ui.MainFrame;

public class Main {

    public static void main(String[] args) {
        if (!DBConnection.testConnection()) {
            JOptionPane.showMessageDialog(null,
                    "Could not connect to the database.\n\n" + DBConnection.lastError
                    + "\n\nCheck DBConnection.java (user/password), that MySQL is running,\n"
                    + "and that the MySQL connector JAR is in the lib folder.",
                    "Connection error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        MainFrame.start();
    }
}
