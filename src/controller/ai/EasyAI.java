package controller.ai;

import java.util.List;
import java.util.Random;
import model.board.Board;
import model.board.Move;
import model.board.Position;
import model.pieces.Piece;

/**
 * IA de nível fácil - faz movimentos aleatórios válidos
 */
public class EasyAI implements ChessAI {
    private final Random random = new Random();

    @Override
    public Move findBestMove(Board board, boolean isWhiteTurn) {
        List<Move> possibleMoves = getAllPossibleMoves(board, isWhiteTurn);

        if (possibleMoves.isEmpty()) {
            return null;
        }

        // Seleciona um movimento aleatório
        return possibleMoves.get(random.nextInt(possibleMoves.size()));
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
        return "Easy";
    }

    @Override
    public int getMaxDepth() {
        return 1;
    }

    @Override
    public int getEstimatedRating() {
        return 800; // Rating iniciante
    }
}
