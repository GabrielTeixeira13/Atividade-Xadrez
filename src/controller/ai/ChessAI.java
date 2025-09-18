package controller.ai;

import model.board.Board;
import model.board.Move;

/**
 * Interface para implementações de IA do jogo de xadrez.
 * Define o contrato básico que todas as IAs devem seguir.
 */
public interface ChessAI {

    /**
     * Encontra o melhor movimento para a posição atual
     * 
     * @param board       O tabuleiro atual
     * @param isWhiteTurn Se é a vez das peças brancas
     * @return O melhor movimento encontrado
     */
    Move findBestMove(Board board, boolean isWhiteTurn);

    /**
     * Retorna o nome da dificuldade
     * 
     * @return Nome da dificuldade (Easy, Medium, Hard)
     */
    String getDifficultyName();

    /**
     * Retorna a profundidade máxima de busca
     * 
     * @return Profundidade máxima
     */
    int getMaxDepth();

    /**
     * Retorna uma estimativa do rating da IA
     * 
     * @return Rating estimado em pontos Elo
     */
    int getEstimatedRating();
}
