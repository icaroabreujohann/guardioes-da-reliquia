package ui;

import javax.swing.*;
import java.awt.*;

/**
 * Painel com fundo escuro semitransparente, para o texto ficar legível por cima do cenário.
 */
public class PainelTranslucido extends JPanel {

    /**
     * @param layout gerenciador de layout do painel
     */
    public PainelTranslucido(LayoutManager layout) {
        super(layout);
        setOpaque(false); // o Swing não desenha fundo com transparência sozinho, então o paintComponent faz isso
    }

    @Override
    protected void paintComponent(Graphics g) {
        g.setColor(Tema.FUNDO_PAINEL);
        g.fillRect(0, 0, getWidth(), getHeight());
        super.paintComponent(g);
    }
}
