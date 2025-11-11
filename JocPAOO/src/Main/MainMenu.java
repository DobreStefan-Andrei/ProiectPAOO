package Main;

import DataBase.DatabaseManager;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import Graphics.Assets;

public class MainMenu extends JPanel {
    private final Rectangle[] buttonBounds;
    private final String[] labels = {
            "Start Game", "Continue", "Load Game", "Leaderboard", "Quit"
    };
    private GameWindow parentWindow;
    private DatabaseManager dbManager;

    public MainMenu(GameWindow parentWindow) throws SQLException {
        this.parentWindow = parentWindow;
        dbManager = DatabaseManager.getInstance();
        buttonBounds = new Rectangle[labels.length];

        int btnWidth = 600;
        int btnHeight = 60;
        int spacing = 30;
        int startX = 450;
        int startY = 200;

        for (int i = 0; i < labels.length; i++) {
            buttonBounds[i] = new Rectangle(startX, startY + i * (btnHeight + spacing), btnWidth, btnHeight);
        }

        setPreferredSize(new Dimension(1920, 1080));
        setBackground(new Color(30, 30, 30));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                Point click = e.getPoint();
                for (int i = 0; i < buttonBounds.length; i++) {
                    if (buttonBounds[i].contains(click)) {
                        try {
                            handleButtonClick(labels[i]);
                        } catch (SQLException ex) {
                            throw new RuntimeException(ex);
                        }
                    }
                }
            }
        });
    }

    private void handleButtonClick(String label) throws SQLException {
        switch (label) {
            case "Start Game":
                parentWindow.startNewGame();
                break;
            case "Continue":
                int latestSaveId = DatabaseManager.getInstance().getLastUsedSaveId();
                if (latestSaveId == -1) {
                    JOptionPane.showMessageDialog(this, "Nu există joc salvat în baza de date!", "Eroare", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                Game.currentSaveID = latestSaveId;
                Game.loadGameRequested = true;
                parentWindow.loadGameBySaveId(latestSaveId); // Apelează metoda care creează Game
                break;

            case "Load Game":
                showLoadGameDialog(this);
                break;

            case "Leaderboard":
                System.out.println("Leaderboard apăsat!");
                showLeaderboard();
                break;

            case "Quit":
                System.exit(0);
                break;
        }
    }

    public void showLoadGameDialog(Component parent) {
        List<DatabaseManager.SaveInfo> savesInfo = dbManager.getAllSavesInfo();
        if (savesInfo.isEmpty()) {
            JOptionPane.showMessageDialog(parent, "Nu există niciun save disponibil!", "Eroare", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String[] columnNames = {"Save ID", "Nume", "Dată", "Descriere"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (DatabaseManager.SaveInfo si : savesInfo) {
            Object[] row = {
                    si.saveID,
                    si.name,
                    si.timestamp,
                    si.description
            };
            model.addRow(row);
        }

        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);

        JButton loadButton = new JButton("Încarcă jocul");
        JButton deleteButton = new JButton("Șterge salvarea");
        JButton cancelButton = new JButton("Renunță");

        Window window = SwingUtilities.getWindowAncestor(parent);
        JDialog dialog = new JDialog(window, "Selectează o salvare", Dialog.ModalityType.APPLICATION_MODAL);

        dialog.setLayout(new BorderLayout());
        dialog.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(loadButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(cancelButton);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setSize(600, 300);
        dialog.setLocationRelativeTo(parent);

        loadButton.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                int selectedSaveId = (int) table.getValueAt(selectedRow, 0);
                Game.currentSaveID = selectedSaveId;
                try {
                    dbManager.updateLastUsedSaveId(selectedSaveId);
                    Game.loadGameRequested = true;
                    parentWindow.loadGameBySaveId(selectedSaveId);
                    dialog.dispose();
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(dialog, "Eroare la încărcarea jocului!", "Eroare", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(dialog, "Selectează o salvare!", "Avertisment", JOptionPane.WARNING_MESSAGE);
            }
        });

        deleteButton.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                int selectedSaveId = (int) table.getValueAt(selectedRow, 0);

                int confirm = JOptionPane.showConfirmDialog(
                        dialog,
                        "Sigur vrei să ștergi salvarea cu ID " + selectedSaveId + "?",
                        "Confirmare ștergere",
                        JOptionPane.YES_NO_OPTION
                );

                if (confirm == JOptionPane.YES_OPTION) {
                    dbManager.deleteSave(selectedSaveId);
                    model.removeRow(selectedRow); // elimină rândul din tabel
                    JOptionPane.showMessageDialog(dialog, "Salvarea a fost ștearsă.");
                }
            } else {
                JOptionPane.showMessageDialog(dialog, "Selectează o salvare pentru a o șterge!", "Avertisment", JOptionPane.WARNING_MESSAGE);
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        dialog.setVisible(true);
    }

    public void showLeaderboard() {
        try {
            List<DatabaseManager.LeaderboardEntry> topScores = DatabaseManager.getInstance().getTopScores(10);

            String[] columnNames = {"Rank", "Score"};


            Object[][] data = new Object[topScores.size()][2];
            for (int i = 0; i < topScores.size(); i++) {
                DatabaseManager.LeaderboardEntry entry = topScores.get(i);
                data[i][0] = i + 1;
                data[i][1] = entry.getScore();
            }


            DefaultTableModel model = new DefaultTableModel(data, columnNames) {

                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            JTable table = new JTable(model);


            JScrollPane scrollPane = new JScrollPane(table);


            JFrame frame = new JFrame("Leaderboard - Top Scores");
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.setLayout(new BorderLayout());
            frame.add(scrollPane, BorderLayout.CENTER);
            frame.setSize(400, 300);
            frame.setLocationRelativeTo(null); // centru ecran

            frame.setVisible(true);

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Eroare la încărcarea leaderboard-ului: " + e.getMessage());
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        BufferedImage background = Assets.getInstance().Meniu;
        if (background != null) {
            g2.drawImage(background, 0, 0, getWidth(), getHeight(), null);
        }

        g2.setFont(new Font("Arial", Font.BOLD, 24));

        for (int i = 0; i < labels.length; i++) {
            Rectangle btn = buttonBounds[i];


            g2.setColor(new Color(0, 0, 0, 50));
            g2.fillRoundRect(btn.x, btn.y, btn.width, btn.height, 20, 20);


            g2.setColor(Color.WHITE);
            g2.drawRoundRect(btn.x, btn.y, btn.width, btn.height, 20, 20);


            drawCenteredText(g2, labels[i], btn);
        }
    }

    private void drawCenteredText(Graphics2D g2, String text, Rectangle rect) {
        FontMetrics metrics = g2.getFontMetrics();
        int x = rect.x + (rect.width - metrics.stringWidth(text)) / 2;
        int y = rect.y + ((rect.height - metrics.getHeight()) / 2) + metrics.getAscent();
        g2.setColor(Color.WHITE);
        g2.drawString(text, x, y);
    }
}