package view;

import controller.Game;
import controller.ai.*;
import model.board.Position;
import model.database.GameStatsDatabase;
import model.pieces.Piece;
import view.theme.RusticWoodTheme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.List;
import javax.swing.SwingWorker;

/**
 * Modern chess GUI with rustic wood theme and AI difficulty selection.
 * Completely redesigned interface with better UX and visual appeal.
 */
public class ChessGUI extends JFrame {

    private static final int BOARD_SIZE = 480;
    private static final int SQUARE_SIZE = BOARD_SIZE / 8;
    private static final int WINDOW_WIDTH = 800;
    private static final int WINDOW_HEIGHT = 600;

    // Game components
    private Game game;
    private ChessAI currentAI;
    private GameStatsDatabase database;

    // UI Components
    private JPanel boardPanel;
    private JPanel sidePanel;
    private JLabel statusLabel;
    private JLabel statsLabel;
    private JComboBox<String> difficultyComboBox;
    private JComboBox<String> playerColorComboBox;
    private JButton newGameButton;
    private JButton resetStatsButton;
    private JProgressBar thinkingProgressBar;

    // Game state
    private Position selectedSquare;
    private List<Position> legalMoves;
    private boolean gameInProgress;
    private boolean playerTurn;
    private long gameStartTime;

    public ChessGUI() {
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        startNewGame();
    }

    private void initializeComponents() {
        // Initialize database
        database = GameStatsDatabase.getInstance();

        // Initialize AI (start with easy)
        currentAI = new EasyAI();

        // Setup main window
        setTitle("Chess Game - Rustic Edition");
        setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Apply wood theme to window
        RusticWoodTheme.applyToWindow(this);

        // Create main panels
        createBoardPanel();
        createSidePanel();

        // Initialize game state
        selectedSquare = null;
        legalMoves = null;
        gameInProgress = false;
        playerTurn = true;
    }

    private void createBoardPanel() {
        boardPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawBoard((Graphics2D) g);
            }
        };

        boardPanel.setPreferredSize(new Dimension(BOARD_SIZE + 40, BOARD_SIZE + 40));
        boardPanel.setBackground(RusticWoodTheme.BACKGROUND);
        boardPanel.setBorder(RusticWoodTheme.createWoodBorder());

        // Add mouse listener for piece movement
        boardPanel.addMouseListener(new BoardMouseListener());
    }

    private void createSidePanel() {
        sidePanel = new JPanel();
        sidePanel.setLayout(new BoxLayout(sidePanel, BoxLayout.Y_AXIS));
        sidePanel.setBackground(RusticWoodTheme.PANEL_BACKGROUND);
        sidePanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        sidePanel.setPreferredSize(new Dimension(280, WINDOW_HEIGHT)); // Tamanho fixo
        sidePanel.setMinimumSize(new Dimension(280, WINDOW_HEIGHT));
        sidePanel.setMaximumSize(new Dimension(280, WINDOW_HEIGHT));

        // Title
        JLabel titleLabel = RusticWoodTheme.createWoodTitle("Xadrez");
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidePanel.add(titleLabel);
        sidePanel.add(Box.createVerticalStrut(20));

        // Game controls panel
        createGameControlsPanel();

        // Statistics panel
        createStatisticsPanel();

        // Status panel
        createStatusPanel();
    }

    private void createGameControlsPanel() {
        JPanel controlsPanel = RusticWoodTheme.createBorderedPanel("Configurações");
        controlsPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        // Difficulty selection
        gbc.gridx = 0;
        gbc.gridy = 0;
        controlsPanel.add(RusticWoodTheme.createWoodLabel("Dificuldade:"), gbc);

        gbc.gridx = 1;
        String[] difficulties = { "Fácil", "Médio", "Difícil" };
        difficultyComboBox = RusticWoodTheme.createWoodComboBox(difficulties);
        difficultyComboBox.addActionListener(e -> changeDifficulty());
        controlsPanel.add(difficultyComboBox, gbc);

        // Player color selection
        gbc.gridx = 0;
        gbc.gridy = 1;
        controlsPanel.add(RusticWoodTheme.createWoodLabel("Jogar como:"), gbc);

        gbc.gridx = 1;
        String[] colors = { "Brancas", "Pretas" };
        playerColorComboBox = RusticWoodTheme.createWoodComboBox(colors);
        controlsPanel.add(playerColorComboBox, gbc);

        // New game button
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        newGameButton = RusticWoodTheme.createWoodButton("Novo Jogo");
        newGameButton.addActionListener(e -> startNewGame());
        controlsPanel.add(newGameButton, gbc);

        // Reset stats button
        gbc.gridy = 3;
        resetStatsButton = RusticWoodTheme.createWoodButton("Zerar Estatísticas");
        resetStatsButton.addActionListener(e -> resetStatistics());
        controlsPanel.add(resetStatsButton, gbc);

        sidePanel.add(controlsPanel);
        sidePanel.add(Box.createVerticalStrut(15));
    }

    private void createStatisticsPanel() {
        JPanel statsPanel = RusticWoodTheme.createBorderedPanel("Estatísticas");
        statsPanel.setLayout(new BoxLayout(statsPanel, BoxLayout.Y_AXIS));

        statsLabel = RusticWoodTheme.createWoodLabel("Carregando estatísticas...");
        statsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        statsPanel.add(statsLabel);

        updateStatisticsDisplay();

        sidePanel.add(statsPanel);
        sidePanel.add(Box.createVerticalStrut(15));
    }

    private void createStatusPanel() {
        JPanel statusPanel = RusticWoodTheme.createBorderedPanel("Status da Partida");
        statusPanel.setLayout(new BoxLayout(statusPanel, BoxLayout.Y_AXIS));

        statusLabel = RusticWoodTheme.createWoodLabel("Bem-vindo! Inicie um novo jogo.");
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        statusPanel.add(statusLabel);
        statusPanel.add(Box.createVerticalStrut(10));

        // AI thinking progress bar
        thinkingProgressBar = new JProgressBar();
        thinkingProgressBar.setStringPainted(true);
        thinkingProgressBar.setString("IA pensando...");
        thinkingProgressBar.setVisible(false);
        thinkingProgressBar.setBackground(RusticWoodTheme.PANEL_BACKGROUND);
        thinkingProgressBar.setForeground(RusticWoodTheme.BUTTON_COLOR);
        statusPanel.add(thinkingProgressBar);

        sidePanel.add(statusPanel);
        sidePanel.add(Box.createVerticalGlue());
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        // Add board to center with some padding
        JPanel boardContainer = new JPanel(new FlowLayout());
        boardContainer.setBackground(RusticWoodTheme.BACKGROUND);
        boardContainer.add(boardPanel);
        add(boardContainer, BorderLayout.CENTER);

        // Add side panel to east
        add(sidePanel, BorderLayout.EAST);
    }

    private void setupEventHandlers() {
        // Window closing handler
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (database != null) {
                    database.close();
                }
                System.exit(0);
            }
        });
    }

    private void drawBoard(Graphics2D g2d) {
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int offsetX = 20;
        int offsetY = 20;

        // Draw board background
        g2d.setColor(RusticWoodTheme.BOARD_BORDER);
        g2d.fillRect(offsetX - 5, offsetY - 5, BOARD_SIZE + 10, BOARD_SIZE + 10);

        // Draw squares
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                drawSquare(g2d, row, col, offsetX, offsetY);
            }
        }

        // Draw pieces
        if (game != null) {
            drawPieces(g2d, offsetX, offsetY);
        }

        // Draw coordinates
        drawCoordinates(g2d, offsetX, offsetY);
    }

    private void drawSquare(Graphics2D g2d, int row, int col, int offsetX, int offsetY) {
        int x = offsetX + col * SQUARE_SIZE;
        int y = offsetY + row * SQUARE_SIZE;

        Position currentPos = new Position(row, col);
        boolean isLightSquare = (row + col) % 2 == 0;

        // Base square color
        Color squareColor = isLightSquare ? RusticWoodTheme.BOARD_LIGHT : RusticWoodTheme.BOARD_DARK;

        // Apply wood texture
        Paint woodTexture = RusticWoodTheme.createWoodTexture(squareColor, SQUARE_SIZE, SQUARE_SIZE);
        g2d.setPaint(woodTexture);
        g2d.fillRect(x, y, SQUARE_SIZE, SQUARE_SIZE);

        // Highlight selected square
        if (currentPos.equals(selectedSquare)) {
            g2d.setColor(RusticWoodTheme.SELECTED_SQUARE);
            g2d.fillRect(x, y, SQUARE_SIZE, SQUARE_SIZE);
        }

        // Highlight legal moves
        if (legalMoves != null && legalMoves.contains(currentPos)) {
            g2d.setColor(RusticWoodTheme.POSSIBLE_MOVE);
            g2d.fillOval(x + SQUARE_SIZE / 4, y + SQUARE_SIZE / 4, SQUARE_SIZE / 2, SQUARE_SIZE / 2);
        }

        // Draw square border
        g2d.setColor(RusticWoodTheme.BOARD_BORDER);
        g2d.setStroke(new BasicStroke(1));
        g2d.drawRect(x, y, SQUARE_SIZE, SQUARE_SIZE);
    }

    private void drawPieces(Graphics2D g2d, int offsetX, int offsetY) {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Position pos = new Position(row, col);
                Piece piece = game.board().get(pos);

                if (piece != null) {
                    drawPiece(g2d, piece, row, col, offsetX, offsetY);
                }
            }
        }
    }

    private void drawPiece(Graphics2D g2d, Piece piece, int row, int col, int offsetX, int offsetY) {
        int x = offsetX + col * SQUARE_SIZE;
        int y = offsetY + row * SQUARE_SIZE;

        // Draw piece shadow first
        RusticWoodTheme.paintPieceShadow(g2d, x + 2, y + 2, SQUARE_SIZE - 4);

        // Load and draw piece image using ImageUtil
        try {
            int pieceSize = (int) (SQUARE_SIZE * 0.8);
            int pieceOffset = (SQUARE_SIZE - pieceSize) / 2;

            // Use ImageUtil to get the piece icon
            ImageIcon pieceIcon = ImageUtil.getPieceIcon(piece.isWhite(), piece.getSymbol(), pieceSize);

            if (pieceIcon != null) {
                g2d.drawImage(pieceIcon.getImage(),
                        x + pieceOffset, y + pieceOffset, null);
            } else {
                // Fallback: draw text representation
                drawPieceText(g2d, piece, x, y);
            }
        } catch (Exception e) {
            // Fallback: draw text representation
            drawPieceText(g2d, piece, x, y);
        }
    }

    private void drawPieceText(Graphics2D g2d, Piece piece, int x, int y) {
        g2d.setColor(piece.isWhite() ? Color.WHITE : Color.BLACK);
        g2d.setFont(new Font("Serif", Font.BOLD, 24));
        FontMetrics fm = g2d.getFontMetrics();

        String symbol = piece.getSymbol();
        int textX = x + (SQUARE_SIZE - fm.stringWidth(symbol)) / 2;
        int textY = y + (SQUARE_SIZE + fm.getAscent()) / 2;

        // Draw text with outline for better visibility
        g2d.setColor(Color.BLACK);
        g2d.drawString(symbol, textX + 1, textY + 1);
        g2d.setColor(piece.isWhite() ? Color.WHITE : Color.DARK_GRAY);
        g2d.drawString(symbol, textX, textY);
    }

    private void drawCoordinates(Graphics2D g2d, int offsetX, int offsetY) {
        g2d.setColor(RusticWoodTheme.TEXT_COLOR);
        g2d.setFont(new Font("Serif", Font.BOLD, 12));

        // Draw file letters (a-h)
        for (int col = 0; col < 8; col++) {
            char file = (char) ('a' + col);
            int x = offsetX + col * SQUARE_SIZE + SQUARE_SIZE / 2 - 4;
            int y = offsetY + BOARD_SIZE + 15;
            g2d.drawString(String.valueOf(file), x, y);
        }

        // Draw rank numbers (1-8)
        for (int row = 0; row < 8; row++) {
            String rank = String.valueOf(8 - row);
            int x = offsetX - 15;
            int y = offsetY + row * SQUARE_SIZE + SQUARE_SIZE / 2 + 4;
            g2d.drawString(rank, x, y);
        }
    }

    private void changeDifficulty() {
        String selectedDifficulty = (String) difficultyComboBox.getSelectedItem();

        switch (selectedDifficulty) {
            case "Easy" -> currentAI = new EasyAI();
            case "Medium" -> currentAI = new MediumAI();
            case "Hard" -> currentAI = new HardAI();
        }

        updateStatus("Dificuldade alterada para " + selectedDifficulty +
                " (Força estimada: ~" + currentAI.getEstimatedRating() + ")");
    }

    private void startNewGame() {
        game = new Game();
        gameInProgress = true;
        playerTurn = playerColorComboBox.getSelectedItem().equals("White");
        selectedSquare = null;
        legalMoves = null;
        gameStartTime = System.currentTimeMillis();

        updateStatus("Novo jogo iniciado! " +
                (playerTurn ? "Sua vez." : "A IA está pensando..."));

        boardPanel.repaint();

        // If player is black, let AI make first move
        if (!playerTurn) {
            makeAIMove();
        }
    }

    private void makeAIMove() {
        if (!gameInProgress || playerTurn)
            return;

        // Show thinking indicator
        thinkingProgressBar.setVisible(true);
        thinkingProgressBar.setIndeterminate(true);

        // Disable controls during AI thinking
        setControlsEnabled(false);

        SwingWorker<Void, Void> aiWorker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                boolean isWhite = !playerColorComboBox.getSelectedItem().equals("White");
                var bestMove = currentAI.findBestMove(game.board(), isWhite);

                if (bestMove != null) {
                    game.move(bestMove.getFrom(), bestMove.getTo(), bestMove.getPromotion());
                }

                return null;
            }

            @Override
            protected void done() {
                // Hide thinking indicator
                thinkingProgressBar.setVisible(false);
                thinkingProgressBar.setIndeterminate(false);

                // Re-enable controls
                setControlsEnabled(true);

                // Check game state
                checkGameEnd();

                // Switch to player turn
                playerTurn = true;
                if (gameInProgress) {
                    updateStatus("Sua vez.");
                }

                boardPanel.repaint();
            }
        };

        aiWorker.execute();
    }

    private void setControlsEnabled(boolean enabled) {
        difficultyComboBox.setEnabled(enabled);
        playerColorComboBox.setEnabled(enabled);
        newGameButton.setEnabled(enabled);
        resetStatsButton.setEnabled(enabled);
        boardPanel.setEnabled(enabled);
    }

    private void checkGameEnd() {
        if (game.isGameOver()) {
            gameInProgress = false;

            String result;
            if (game.inCheck(true)) {
                result = "Pretas vencem por xeque-mate!";
                if (playerColorComboBox.getSelectedItem().equals("Pretas")) {
                    database.recordWin();
                } else {
                    database.recordLoss();
                }
            } else if (game.inCheck(false)) {
                result = "Brancas vencem por xeque-mate!";
                if (playerColorComboBox.getSelectedItem().equals("Brancas")) {
                    database.recordWin();
                } else {
                    database.recordLoss();
                }
            } else {
                result = "Empate!";
                database.recordDraw();
            }

            updateStatus(result);
            updateStatisticsDisplay();

            // Show end game dialog
            int choice = JOptionPane.showConfirmDialog(
                    this,
                    result + "\n\nDeseja iniciar uma nova partida?",
                    "Fim de Jogo",
                    JOptionPane.YES_NO_OPTION);

            if (choice == JOptionPane.YES_OPTION) {
                startNewGame();
            }
        }
    }

    private void updateStatus(String message) {
        statusLabel.setText("<html><center>" + message + "</center></html>");
    }

    private void updateStatisticsDisplay() {
        var stats = database.getGameStats();
        String statsText = String.format(
                "<html><center>" +
                        "Partidas: %d<br>" +
                        "Vitórias: %d (%.1f%%)<br>" +
                        "Empates: %d (%.1f%%)<br>" +
                        "Derrotas: %d (%.1f%%)" +
                        "</center></html>",
                stats.getTotalGames(),
                stats.getWins(), stats.getWinRate(),
                stats.getDraws(),
                stats.getTotalGames() > 0 ? (double) stats.getDraws() / stats.getTotalGames() * 100 : 0.0,
                stats.getLosses(),
                stats.getTotalGames() > 0 ? (double) stats.getLosses() / stats.getTotalGames() * 100 : 0.0);
        statsLabel.setText(statsText);
    }

    private void resetStatistics() {
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Tem certeza que deseja zerar todas as estatísticas?",
                "Zerar Estatísticas",
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            database.resetStats();
            updateStatisticsDisplay();
            updateStatus("Estatísticas zeradas.");
        }
    }

    private class BoardMouseListener extends MouseAdapter {
        @Override
        public void mouseClicked(MouseEvent e) {
            if (!gameInProgress || !playerTurn)
                return;

            int offsetX = 20;
            int offsetY = 20;

            int col = (e.getX() - offsetX) / SQUARE_SIZE;
            int row = (e.getY() - offsetY) / SQUARE_SIZE;

            if (row < 0 || row >= 8 || col < 0 || col >= 8)
                return;

            Position clickedPos = new Position(row, col);
            handleSquareClick(clickedPos);
        }
    }

    private void handleSquareClick(Position clickedPos) {
        boolean isPlayerWhite = playerColorComboBox.getSelectedItem().equals("Brancas");

        if (selectedSquare == null) {
            // First click - select piece
            Piece piece = game.board().get(clickedPos);
            if (piece != null && piece.isWhite() == isPlayerWhite) {
                selectedSquare = clickedPos;
                legalMoves = game.legalMovesFrom(clickedPos);
                updateStatus("Selecionado " + piece.getSymbol() +
                        ". Clique no destino ou em outra peça para mover.");
            }
        } else {
            // Second click - attempt move
            if (legalMoves != null && legalMoves.contains(clickedPos)) {
                // Valid move
                Character promotion = null;
                Piece movingPiece = game.board().get(selectedSquare);

                // Handle pawn promotion
                if (movingPiece != null && movingPiece.getSymbol().equals("P")) {
                    if ((isPlayerWhite && clickedPos.getRow() == 0) ||
                            (!isPlayerWhite && clickedPos.getRow() == 7)) {

                        String[] options = { "Dama", "Torre", "Bispo", "Cavalo" };
                        String choice = (String) JOptionPane.showInputDialog(
                                this,
                                "Escolha a peça para promoção:",
                                "Promoção de Peão",
                                JOptionPane.QUESTION_MESSAGE,
                                null,
                                options,
                                options[0]);

                        if (choice != null) {
                            promotion = switch (choice) {
                                case "Dama" -> 'Q';
                                case "Torre" -> 'R';
                                case "Bispo" -> 'B';
                                case "Cavalo" -> 'N';
                                default -> 'Q';
                            };
                        } else {
                            promotion = 'Q'; // Default para dama
                        }
                    }
                }

                // Make the move
                game.move(selectedSquare, clickedPos, promotion);

                // Clear selection
                selectedSquare = null;
                legalMoves = null;

                // Check for game end
                checkGameEnd();

                // Switch to AI turn
                if (gameInProgress) {
                    playerTurn = false;
                    updateStatus("A IA está pensando...");
                    makeAIMove();
                }

            } else {
                // Invalid move or new selection
                Piece piece = game.board().get(clickedPos);
                if (piece != null && piece.isWhite() == isPlayerWhite) {
                    selectedSquare = clickedPos;
                    legalMoves = game.legalMovesFrom(clickedPos);
                    updateStatus("Selecionado " + piece.getSymbol() +
                            ". Clique no destino ou em outra peça para mover.");
                } else {
                    selectedSquare = null;
                    legalMoves = null;
                    updateStatus("Movimento inválido. Selecione uma de suas peças.");
                }
            }
        }

        boardPanel.repaint();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new ChessGUI().setVisible(true);
        });
    }
}
