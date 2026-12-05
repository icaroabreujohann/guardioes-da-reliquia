package ui;

import javax.swing.*;
import java.awt.*;

/**
 * Barra de vida ou de recurso desenhada no estilo pixel art, com o valor escrito por cima.
 */
public class BarraStatus extends JComponent {
    private static final Color FUNDO = new Color(20, 14, 30);
    private static final int ALTURA = 22;

    private final Color cor;
    private int atual;
    private int maximo = 1;

    /**
     * @param cor cor da parte preenchida da barra
     */
    public BarraStatus(Color cor) {
        this.cor = cor;
        setFont(Fontes.leitura(13f));
        setPreferredSize(new Dimension(260, ALTURA));
    }

    /**
     * Atualiza os valores e redesenha a barra.
     *
     * @param atual valor atual
     * @param maximo valor máximo
     */
    public void setValores(int atual, int maximo) {
        this.atual = atual;
        this.maximo = Math.max(1, maximo); // evita divisão por zero no paintComponent
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        int largura = getWidth();
        int altura = getHeight();
        int preenchido = (largura - 4) * atual / maximo;

        g.setColor(FUNDO);
        g.fillRect(0, 0, largura, altura);
        g.setColor(cor);
        g.fillRect(2, 2, preenchido, altura - 4);
        g.setColor(Tema.DOURADO);
        g.drawRect(0, 0, largura - 1, altura - 1);

        desenharTextoCentralizado(g, atual + " / " + maximo);
    }

    private void desenharTextoCentralizado(Graphics g, String texto) {
        FontMetrics metricas = g.getFontMetrics(getFont());
        int x = (getWidth() - metricas.stringWidth(texto)) / 2;
        int y = (getHeight() - metricas.getHeight()) / 2 + metricas.getAscent();
        g.setFont(getFont());
        g.setColor(Tema.TEXTO);
        g.drawString(texto, x, y);
    }
}
