package view.theme;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.Border;

/**
 * Tema rústico de madeira para a interface do jogo de xadrez.
 * Fornece cores, componentes e texturas consistentes.
 */
public class RusticWoodTheme {

    // Cores do tema
    public static final Color BACKGROUND = new Color(139, 117, 92); // Marrom claro amadeirado
    public static final Color PANEL_BACKGROUND = new Color(160, 135, 108); // Painel mais claro
    public static final Color BUTTON_COLOR = new Color(101, 84, 63); // Marrom escuro para botões
    public static final Color BUTTON_HOVER = new Color(121, 101, 76); // Hover dos botões
    public static final Color TEXT_COLOR = new Color(245, 245, 245); // Texto claro
    public static final Color ACCENT_COLOR = new Color(205, 133, 63); // Cor de destaque

    // Cores do tabuleiro
    public static final Color BOARD_LIGHT = new Color(240, 217, 181); // Casas claras
    public static final Color BOARD_DARK = new Color(181, 136, 99); // Casas escuras
    public static final Color BOARD_BORDER = new Color(87, 72, 54); // Borda do tabuleiro
    public static final Color SELECTED_SQUARE = new Color(255, 255, 0, 120); // Casa selecionada
    public static final Color POSSIBLE_MOVE = new Color(0, 255, 0, 80); // Movimentos possíveis

    /**
     * Aplica o tema à janela principal
     */
    public static void applyToWindow(JFrame window) {
        window.getContentPane().setBackground(BACKGROUND);
    }

    /**
     * Cria um botão com estilo de madeira
     */
    public static JButton createWoodButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(BUTTON_COLOR);
        button.setForeground(TEXT_COLOR);
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setBorder(createWoodBorder());
        button.setFocusPainted(false);

        // Efeito hover
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(BUTTON_HOVER);
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(BUTTON_COLOR);
            }
        });

        return button;
    }

    /**
     * Cria um label com estilo de madeira
     */
    public static JLabel createWoodLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(TEXT_COLOR);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        return label;
    }

    /**
     * Cria um título com estilo de madeira
     */
    public static JLabel createWoodTitle(String text) {
        JLabel title = new JLabel(text, SwingConstants.CENTER);
        title.setForeground(TEXT_COLOR);
        title.setFont(new Font("Serif", Font.BOLD, 24));
        return title;
    }

    /**
     * Cria um ComboBox com estilo de madeira
     */
    public static JComboBox<String> createWoodComboBox(String[] items) {
        JComboBox<String> comboBox = new JComboBox<>(items);
        comboBox.setBackground(BUTTON_COLOR);
        comboBox.setForeground(TEXT_COLOR);
        comboBox.setFont(new Font("SansSerif", Font.PLAIN, 12));
        return comboBox;
    }

    /**
     * Cria um painel com borda e título
     */
    public static JPanel createBorderedPanel(String title) {
        JPanel panel = new JPanel();
        panel.setBackground(PANEL_BACKGROUND);
        panel.setBorder(BorderFactory.createTitledBorder(
                createWoodBorder(), title, 0, 0,
                new Font("SansSerif", Font.BOLD, 12), TEXT_COLOR));
        return panel;
    }

    /**
     * Cria uma borda com estilo de madeira
     */
    public static Border createWoodBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createRaisedBevelBorder(),
                BorderFactory.createLoweredBevelBorder());
    }

    /**
     * Cria textura de madeira para as casas do tabuleiro
     */
    public static Paint createWoodTexture(Color baseColor, int width, int height) {
        // Para simplicidade, retorna a cor base
        // Em uma implementação mais avançada, poderia criar uma textura real
        return baseColor;
    }

    /**
     * Pinta sombra das peças
     */
    public static void paintPieceShadow(Graphics2D g2d, int x, int y, int size) {
        Color shadow = new Color(0, 0, 0, 50);
        g2d.setColor(shadow);
        g2d.fillOval(x, y, size, size);
    }
}
