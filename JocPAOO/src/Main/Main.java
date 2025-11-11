package Main;

import javax.swing.*;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GameWindow window = null;
            try {
                window = new GameWindow();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            window.setTitle("JocPAOO");
            window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            window.setResizable(false);
            window.pack();
            window.setLocationRelativeTo(null);
            window.setVisible(true);
        });
    }

}
