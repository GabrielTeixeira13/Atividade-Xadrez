package controller.ai;

import java.util.List;
import model.board.Board;
import model.board.Move;
import model.board.Position;
import model.pieces.Piece;

/**
 * IA de nível difícil - usa algoritmo minimax com poda alpha-beta
 */
public class HardAI implements ChessAI {

    private static final int MAX_DEPTH = 4;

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
            Board tempBoard = copyBoard(board);
            makeMove(tempBoard, move);

            int score = minimax(tempBoard, MAX_DEPTH - 1, Integer.MIN_VALUE, Integer.MAX_VALUE, !isWhiteTurn);

            if (score > bestScore) {
                bestScore = score;
                bestMove = move;
            }
        }

        return bestMove;
    }

    private int minimax(Board board, int depth, int alpha, int beta, boolean isMaximizing) {
        if (depth == 0) {
            return evaluateBoard(board);
        }

        List<Move> moves = getAllPossibleMoves(board, isMaximizing);

        if (moves.isEmpty()) {
            return evaluateBoard(board);
        }

        if (isMaximizing) {
            int maxEval = Integer.MIN_VALUE;
            for (Move move : moves) {
                Board tempBoard = copyBoard(board);
                makeMove(tempBoard, move);
                int eval = minimax(tempBoard, depth - 1, alpha, beta, false);
                maxEval = Math.max(maxEval, eval);
                alpha = Math.max(alpha, eval);
                if (beta <= alpha) {
                    break; // Poda alpha-beta
                }
            }
            return maxEval;
        } else {
            int minEval = Integer.MAX_VALUE;
            for (Move move : moves) {
                Board tempBoard = copyBoard(board);
                makeMove(tempBoard, move);
                int eval = minimax(tempBoard, depth - 1, alpha, beta, true);
                minEval = Math.min(minEval, eval);
                beta = Math.min(beta, eval);
                if (beta <= alpha) {
                    break; // Poda alpha-beta
                }
            }
            return minEval;
        }
    }

    private int evaluateBoard(Board board) {
        int score = 0;

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Position pos = new Position(row, col);
                Piece piece = board.get(pos);
                if (piece != null) {
                    int pieceValue = getPieceValue(piece);
                    score += piece.isWhite() ? pieceValue : -pieceValue;
                }
            }
        }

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

    private Board copyBoard(Board original) {
        // Implementação simplificada - em um jogo real seria mais complexa
        Board copy = new Board();

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Position pos = new Position(row, col);
                Piece piece = original.get(pos);
                if (piece != null) {
                    // Cópia simplificada - assumindo que as peças são imutáveis para avaliação
                    copy.set(pos, piece);
                }
            }
        }

        return copy;
    }

    private void makeMove(Board board, Move move) {
        // Move a peça
        board.set(move.getTo(), move.getMoved());
        board.set(move.getFrom(), null);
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
        return "Hard";
    }

    @Override
    public int getMaxDepth() {
        return MAX_DEPTH;
    }

    @Override
    public int getEstimatedRating() {
        return 1800; // Rating avançado
    }
}
