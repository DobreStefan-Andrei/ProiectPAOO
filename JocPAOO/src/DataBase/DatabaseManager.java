package DataBase;

import Characters.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {

    private static DatabaseManager instance;

    private Connection conn;

    private DatabaseManager() throws SQLException {
        conn = connect();
        initializeDatabase();
    }

    public static synchronized DatabaseManager getInstance() throws SQLException {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    private static final String URL = "jdbc:sqlite:savegame.db";

    public static Connection connect() {
        try {
            return DriverManager.getConnection(URL);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static class GameData {
        public int saveID;
        public int level;
        public int score;
        public int x, y;
        public int health;
        public int stamina;
        public int healCharges;

        public GameData(int saveID, int level, int score, int x, int y, int health, int stamina, int healCharges) {
            this.saveID = saveID;
            this.level = level;
            this.score = score;
            this.x = x;
            this.y = y;
            this.health = health;
            this.stamina = stamina;
            this.healCharges = healCharges;
        }
    }

    public static class EnemyData {
        public int saveID;
        public int id;
        public String category;
        public String type;
        public int x, y;
        public int health;
        public boolean isFreed;

        public EnemyData(int saveID, int id, String category, String type, int x, int y, int health, boolean isFreed) {
            this.saveID = saveID;
            this.id = id;
            this.category = category;
            this.type = type;
            this.x = x;
            this.y = y;
            this.health = health;
            this.isFreed = isFreed;
        }
    }

    public static class SaveInfo {
        public int saveID;
        public String name;
        public String timestamp;
        public String description;

        public SaveInfo(int saveID, String name, String timestamp, String description) {
            this.saveID = saveID;
            this.name = name;
            this.timestamp = timestamp;
            this.description = description;
        }
    }

    public List<SaveInfo> getAllSavesInfo() {
        List<SaveInfo> saves = new ArrayList<>();
        String sql = "SELECT * FROM SaveMetadata ORDER BY save_id ASC";

        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                saves.add(new SaveInfo(
                        rs.getInt("save_id"),
                        rs.getString("name"),
                        rs.getString("timestamp"),
                        rs.getString("description")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return saves;
    }

    public void initializeDatabase() {
        try (Connection conn = connect()) {
            Statement stmt = conn.createStatement();
            stmt.execute("CREATE TABLE IF NOT EXISTS GameSave (save_id INTEGER, level INTEGER, score INTEGER, x INTEGER, y INTEGER, health INTEGER, stamina INTEGER, healCharges INTEGER)");
            stmt.execute("CREATE TABLE IF NOT EXISTS Enemies (" +
                    "save_id INTEGER, " +
                    "id INTEGER, " +
                    "category TEXT, " +
                    "type TEXT, " +
                    "x INTEGER, " +
                    "y INTEGER, " +
                    "health INTEGER, " +
                    "isFreed BOOLEAN DEFAULT 0," +
                    "PRIMARY KEY(save_id, id)" +
                    ")");
            stmt.execute("CREATE TABLE IF NOT EXISTS SaveMetadata (" +
                    "save_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT, " +
                    "timestamp TEXT, " +
                    "description TEXT)");
            stmt.execute("CREATE TABLE IF NOT EXISTS Leaderboard (" +
                    "save_id INTEGER PRIMARY KEY, " +
                    "score INTEGER NOT NULL)");
            stmt.execute("CREATE TABLE IF NOT EXISTS LastUsedSave (" +
                    "id INTEGER PRIMARY KEY CHECK (id = 0)," +
                    "save_id INTEGER" +
                    ")");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateLastUsedSaveId(int saveId) throws SQLException {
        String sql = "INSERT OR REPLACE INTO LastUsedSave (id, save_id) VALUES (0, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, saveId);
            stmt.executeUpdate();
        }
    }

    public int getLastUsedSaveId() throws SQLException {
        String sql = "SELECT save_id FROM LastUsedSave WHERE id = 0";
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) return rs.getInt("save_id");
        }
        return -1;
    }

    public List<LeaderboardEntry> getTopScores(int limit) throws SQLException {
        List<LeaderboardEntry> leaderboard = new ArrayList<>();
        String sql = "SELECT save_id, score FROM Leaderboard ORDER BY score DESC LIMIT ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, limit);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    int saveID = rs.getInt("save_id");
                    int score = rs.getInt("score");
                    leaderboard.add(new LeaderboardEntry(saveID, score));
                }
            }
        }

        return leaderboard;
    }

    public static class LeaderboardEntry {
        public int saveID;
        public int score;

        public LeaderboardEntry(int saveID, int score) {
            this.saveID = saveID;
            this.score = score;
        }

        @Override
        public String toString() {
            return "Save #" + saveID + " - Score: " + score;
        }

        public Object getScore() {
            return score;
        }
    }

    public void updateLeaderboard(int saveID, int score) throws SQLException {
        if (conn == null || conn.isClosed()) {
            connect(); // reconectare dacă e nevoie
        }

        String sql = "INSERT INTO Leaderboard (save_id, score) VALUES (?, ?) " +
                "ON CONFLICT(save_id) DO UPDATE SET score = excluded.score";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, saveID);
            pstmt.setInt(2, score);
            pstmt.executeUpdate();
        }
    }


    public void saveMetadata(int saveID, String name, String description) {
        try (Connection conn = connect()) {

            PreparedStatement check = conn.prepareStatement("SELECT save_id FROM SaveMetadata WHERE save_id = ?");
            check.setInt(1, saveID);
            ResultSet rs = check.executeQuery();

            if (rs.next()) {

                PreparedStatement ps = conn.prepareStatement(
                        "UPDATE SaveMetadata SET name = ?, timestamp = datetime('now'), description = ? WHERE save_id = ?"
                );
                ps.setString(1, name);
                ps.setString(2, description);
                ps.setInt(3, saveID);
                ps.executeUpdate();
            } else {

                PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO SaveMetadata(name, timestamp, description) VALUES (?, datetime('now'), ?)"
                );
                ps.setString(1, name);
                ps.setString(2, description);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteSave(int saveID) {
        try (Connection conn = connect()) {
            conn.setAutoCommit(false);

            PreparedStatement ps1 = conn.prepareStatement("DELETE FROM GameSave WHERE save_id = ?");
            ps1.setInt(1, saveID);
            ps1.executeUpdate();

            PreparedStatement ps2 = conn.prepareStatement("DELETE FROM Enemies WHERE save_id = ?");
            ps2.setInt(1, saveID);
            ps2.executeUpdate();

            PreparedStatement ps3 = conn.prepareStatement("DELETE FROM SaveMetadata WHERE save_id = ?");
            ps3.setInt(1, saveID);
            ps3.executeUpdate();

            conn.commit();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static int createNewSaveId() {
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(
                     "INSERT INTO SaveMetadata (name, timestamp, description) VALUES ('New Save', datetime('now'), '')",
                     Statement.RETURN_GENERATED_KEYS)) {
            stmt.executeUpdate();
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }


    public void saveGame(GameData data) {
        try (Connection conn = connect()) {
            PreparedStatement ps = conn.prepareStatement("DELETE FROM GameSave WHERE save_id = ?");
            ps.setInt(1, data.saveID);
            ps.executeUpdate();

            ps = conn.prepareStatement("INSERT INTO GameSave(save_id, level, score, x, y, health, stamina, healCharges) VALUES (?, ?, ?, ?, ?, ?, ?, ?)");
            ps.setInt(1, data.saveID);
            ps.setInt(2, data.level);
            ps.setInt(3, data.score);
            ps.setInt(4, data.x);
            ps.setInt(5, data.y);
            ps.setInt(6, data.health);
            ps.setInt(7, data.stamina);
            ps.setInt(8, data.healCharges);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static GameData loadGame(int saveID) {
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:savegame.db")) {
            PreparedStatement ps = conn.prepareStatement("SELECT level, score, x, y, health, stamina, healCharges FROM GameSave WHERE save_id = ? LIMIT 1");
            ps.setInt(1, saveID);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new GameData(
                        saveID,
                        rs.getInt("level"),
                        rs.getInt("score"),
                        rs.getInt("x"),
                        rs.getInt("y"),
                        rs.getInt("health"),
                        rs.getInt("stamina"),
                        rs.getInt("healCharges")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }


    public void saveEnemiesAndNPCs(
            int saveID,
            ArrayList<Enemy> mobs,
            ArrayList<ExplodingEnemy> explodingEnemies,
            ArrayList<CeilingMob> ceilingMobs,
            ArrayList<TentacleMob> tentacleMobs,
            ArrayList<GhostMob> ghostMobs,
            ArrayList<Horseman> bosses,
            ArrayList<CagedNPC> cagedNPCs
    ) {
        try (Connection conn = connect()) {
            PreparedStatement clear = conn.prepareStatement("DELETE FROM Enemies WHERE save_id = ?");
            clear.setInt(1, saveID);
            clear.executeUpdate();

            PreparedStatement insert = conn.prepareStatement("INSERT OR REPLACE INTO Enemies(save_id, id, category, type, x, y, health, isFreed) VALUES (?, ?, ?, ?, ?, ?, ?, ?)");

            boolean hasBatch = false;

            for (Enemy e : mobs) if (!e.isDead()) { insertEntity(insert, saveID, "enemy", e); hasBatch = true; }
            for (ExplodingEnemy e : explodingEnemies) if (!e.isDead()) { insertEntity(insert, saveID, "enemy", e); hasBatch = true; }
            for (CeilingMob e : ceilingMobs) if (!e.isDead()) { insertEntity(insert, saveID, "enemy", e); hasBatch = true; }
            for (TentacleMob e : tentacleMobs) if (!e.isDead()) { insertEntity(insert, saveID, "enemy", e); hasBatch = true; }
            for (GhostMob e : ghostMobs) if (!e.isDead()) { insertEntity(insert, saveID, "enemy", e); hasBatch = true; }
            for (Horseman e : bosses) if (!e.isDead()) { insertEntity(insert, saveID, "enemy", e); hasBatch = true; }

            for (CagedNPC npc : cagedNPCs) {
                insert.setInt(1, saveID);
                insert.setInt(2, npc.getID());
                insert.setString(3, "npc");
                insert.setString(4, npc.getClass().getSimpleName());
                insert.setInt(5, npc.getX());
                insert.setInt(6, npc.getY());
                insert.setInt(7, 0);
                insert.setBoolean(8, npc.isFreed());
                insert.addBatch();
                hasBatch = true;
            }

            if (hasBatch) {
                insert.executeBatch();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void insertEntity(PreparedStatement insert, int saveID, String category, SavableEnemy e) throws SQLException {
        insert.setInt(1, saveID);
        insert.setInt(2, e.getID());
        insert.setString(3, category);
        insert.setString(4, e.getClass().getSimpleName());
        insert.setInt(5, e.getX());
        insert.setInt(6, e.getY());
        insert.setInt(7, e.getHealth());
        insert.setBoolean(8, false);
        insert.addBatch();
    }

    public static ArrayList<EnemyData> loadEnemiesAndNPCs(int saveID) {
        ArrayList<EnemyData> list = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:savegame.db")) {
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM Enemies WHERE save_id = ? ORDER BY id ASC");
            ps.setInt(1, saveID);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(new EnemyData(
                        saveID,
                        rs.getInt("id"),
                        rs.getString("category"),
                        rs.getString("type"),
                        rs.getInt("x"),
                        rs.getInt("y"),
                        rs.getInt("health"),
                        rs.getBoolean("isFreed")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    public static List<Integer> getAllSaveIds() {
        List<Integer> saveIds = new ArrayList<>();
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement("SELECT DISTINCT save_id FROM GameSave ORDER BY save_id ASC");
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                saveIds.add(rs.getInt("save_id"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return saveIds;
    }

    public static int getLatestSaveId() {
        int latestId = -1;
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement("SELECT MAX(save_id) AS max_id FROM GameSave");
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                latestId = rs.getInt("max_id");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return latestId;
    }
}