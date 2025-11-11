package Main;

import DataBase.DatabaseManager;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class GameWindow extends JFrame {
    private MainMenu menu;
    private Game game;

    private JPanel currentGamePanel;

    public GameWindow() throws SQLException {
        setTitle("Game Window");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setSize(1920, 1080);
        setLocationRelativeTo(null);

        menu = new MainMenu(this);
        setContentPane(menu);
        setVisible(true);
    }

    private void showGamePanel(Game game) {
        this.game = game;

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(game, BorderLayout.CENTER);

        currentGamePanel = panel;
        setContentPane(panel);
        revalidate();
        game.requestFocusInWindow();
        game.startGameLoop();
    }

    public void startNewGame() throws SQLException {
        DatabaseManager dbManager = DatabaseManager.getInstance();

        game = new Game();
        game.setCurrentSaveId(-1);

        showGamePanel(game);
    }

    public void loadGameBySaveId(int saveId) throws SQLException {
        game = new Game();
        boolean loaded = game.loadFromSaveId(saveId);

        if (!loaded) {
            JOptionPane.showMessageDialog(this, "Eroare la încărcarea jocului!", "Eroare", JOptionPane.ERROR_MESSAGE);
            return;
        }

        showGamePanel(game);
    }

    public void returnToMainMenuFromGame() throws SQLException {

        if (game != null) {
            game.stopGameLoop();
            game = null;
        }

        if (currentGamePanel != null) {
            remove(currentGamePanel);
            currentGamePanel = null;
        }

        menu = new MainMenu(this);
        setContentPane(menu);
        revalidate();
        repaint();
    }
}