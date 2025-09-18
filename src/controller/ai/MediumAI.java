package controller.ai;

import java.util.List;
import java.util.Random;
import model.board.Board;
import model.board.Move;
import model.board.Position;
import model.pieces.Piece;

/**
 * IA de nível médio - considera valor das peças e capturas
 */
public class MediumAI implements ChessAI {
    private final Random random = new Random();

    // Valores das peças
    private static final int PAWN_VALUE = 100;
    private static final int KNIGHT_VALUE = 320;
    private static final int BISHOP_VALUE = 330;
    private static final int ROOK_VALUE = 500;
    private static final int QUEEN_VALUE = 900;
    private static final int KING_VALUE = 20000;

    @Override
    public Move findBestMove(Board board, boolean isWhiteTurn) {
        List<Move> possibleMoves = getAllPossibleMoves(board, isWhiteTurn);

        if (possibleMoves.isEmpty()) {
            return null;
        }

        Move bestMove = null;
        int bestScore = Integer.MIN_VALUE;

        for (Move move : possibleMoves) {
            int score = evaluateMove(move);
            if (score > bestScore) {
                bestScore = score;
                bestMove = move;
            }
        }

        return bestMove;
    }

    private int evaluateMove(Move move) {
        int score = 0;

        // Bonifica capturas
        if (move.getCaptured() != null) {
            score += getPieceValue(move.getCaptured());
        }

        // Pequena aleatoriedade para variar o jogo
        score += random.nextInt(50) - 25;

        return score;
    }

    private int getPieceValue(Piece piece) {
        String pieceType = piece.getClass().getSimpleName().toLowerCase();

        return switch (pieceType) {
            case "pawn" -> PAWN_VALUE;
            case "knight" -> KNIGHT_VALUE;
            case "bishop" -> BISHOP_VALUE;
            case "rook" -> ROOK_VALUE;
            case "queen" -> QUEEN_VALUE;
            case "king" -> KING_VALUE;
            default -> 0;
        };
    }

    private List<Move> getAllPossibleMoves(Board board, boolean isWhiteTurn) {
        List<Move> moves = new java.util.ArrayList<>();

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Position from = new Position(row, col);
                Piece piece = board.get(from);
                if (piece != null && piece.isWhite() == isWhiteTurn) {
                    List<Position> possibleMoves = piece.getPossibleMoves();

                    for (Position to : possibleMoves) {
                        Piece captured = board.get(to);
                        moves.add(new Move(from, to, piece, captured, false, false, false, null));
                    }
                }
            }
        }

        return moves;
    }

    @Override
    public String getDifficultyName() {
        return "Medium";
    }

    @Override
    public int getMaxDepth() {
        return 2;
    }

    @Override
    public int getEstimatedRating() {
        return 1200; // Rating intermediário
    }
}
