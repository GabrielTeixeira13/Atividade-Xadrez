package model.database;

import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Database para armazenar estatísticas do jogo de xadrez.
 * Utiliza SQLite com fallback para estatísticas em memória.
 */
public class GameStatsDatabase {
    private static final Logger LOGGER = Logger.getLogger(GameStatsDatabase.class.getName());
    private static final String DB_URL = "jdbc:sqlite:chess_stats.db";
    private static GameStatsDatabase instance;

    private Connection connection;
    private boolean useDatabase = true;

    // Estatísticas em memória (fallback)
    private int wins = 0;
    private int losses = 0;
    private int draws = 0;

    private GameStatsDatabase() {
        initializeDatabase();
    }

    public static synchronized GameStatsDatabase getInstance() {
        if (instance == null) {
            instance = new GameStatsDatabase();
        }
        return instance;
    }

    private void initializeDatabase() {
        try {
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection(DB_URL);
            createTables();
        } catch (ClassNotFoundException e) {
            LOGGER.log(Level.WARNING, "SQLite JDBC driver not found. Using in-memory statistics.");
            useDatabase = false;
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Failed to connect to database. Using in-memory statistics.", e);
            useDatabase = false;
        }
    }

    private void createTables() throws SQLException {
        String createTableSQL = """
                    CREATE TABLE IF NOT EXISTS game_stats (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        result TEXT NOT NULL,
                        timestamp DATETIME DEFAULT CURRENT_TIMESTAMP
                    )
                """;

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createTableSQL);
        }
    }

    public void recordWin() {
        if (useDatabase) {
            try {
                String sql = "INSERT INTO game_stats (result) VALUES ('WIN')";
                try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
                    pstmt.executeUpdate();
                }
            } catch (SQLException e) {
                LOGGER.log(Level.WARNING, "Failed to record win in database", e);
                wins++; // Fallback para memória
            }
        } else {
            wins++;
        }
    }

    public void recordLoss() {
        if (useDatabase) {
            try {
                String sql = "INSERT INTO game_stats (result) VALUES ('LOSS')";
                try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
                    pstmt.executeUpdate();
                }
            } catch (SQLException e) {
                LOGGER.log(Level.WARNING, "Failed to record loss in database", e);
                losses++; // Fallback para memória
            }
        } else {
            losses++;
        }
    }

    public void recordDraw() {
        if (useDatabase) {
            try {
                String sql = "INSERT INTO game_stats (result) VALUES ('DRAW')";
                try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
                    pstmt.executeUpdate();
                }
            } catch (SQLException e) {
                LOGGER.log(Level.WARNING, "Failed to record draw in database", e);
                draws++; // Fallback para memória
            }
        } else {
            draws++;
        }
    }

    public GameStats getGameStats() {
        if (useDatabase) {
            try {
                String sql = """
                            SELECT
                                SUM(CASE WHEN result = 'WIN' THEN 1 ELSE 0 END) as wins,
                                SUM(CASE WHEN result = 'LOSS' THEN 1 ELSE 0 END) as losses,
                                SUM(CASE WHEN result = 'DRAW' THEN 1 ELSE 0 END) as draws
                            FROM game_stats
                        """;

                try (PreparedStatement pstmt = connection.prepareStatement(sql);
                        ResultSet rs = pstmt.executeQuery()) {

                    if (rs.next()) {
                        return new GameStats(
                                rs.getInt("wins"),
                                rs.getInt("losses"),
                                rs.getInt("draws"));
                    }
                }
            } catch (SQLException e) {
                LOGGER.log(Level.WARNING, "Failed to retrieve stats from database", e);
            }
        }

        // Retorna estatísticas em memória
        return new GameStats(wins, losses, draws);
    }

    public void resetStats() {
        if (useDatabase) {
            try {
                String sql = "DELETE FROM game_stats";
                try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
                    pstmt.executeUpdate();
                }
            } catch (SQLException e) {
                LOGGER.log(Level.WARNING, "Failed to reset database stats", e);
            }
        }

        // Reset das estatísticas em memória
        wins = 0;
        losses = 0;
        draws = 0;
    }

    public void close() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                LOGGER.log(Level.WARNING, "Failed to close database connection", e);
            }
        }
    }

    /**
     * Classe interna para representar as estatísticas do jogo
     */
    public static class GameStats {
        private final int wins;
        private final int losses;
        private final int draws;

        public GameStats(int wins, int losses, int draws) {
            this.wins = wins;
            this.losses = losses;
            this.draws = draws;
        }

        public int getWins() {
            return wins;
        }

        public int getLosses() {
            return losses;
        }

        public int getDraws() {
            return draws;
        }

        public int getTotalGames() {
            return wins + losses + draws;
        }

        public double getWinRate() {
            int total = getTotalGames();
            return total > 0 ? (double) wins / total * 100 : 0.0;
        }

        @Override
        public String toString() {
            return String.format("Vitórias: %d | Derrotas: %d | Empates: %d | Taxa de vitória: %.1f%%",
                    wins, losses, draws, getWinRate());
        }
    }
}
