import javax.swing.*;

/**
 * Ponto de entrada do jogo: abre a janela principal na thread de eventos do Swing.
 *
 * @param args não usados
 */
public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> new ui.JanelaPrincipal().setVisible(true));
}