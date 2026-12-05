package ui;

import javax.swing.*;
import java.awt.*;

/**
 * Cores e estilos visuais compartilhados por todas as telas.
 */
public class Tema {
    public static final Color DOURADO = new Color(240, 192, 80);
    public static final Color TEXTO = new Color(232, 226, 214);
    public static final Color TEXTO_APAGADO = new Color(120, 112, 132);
    public static final Color BORDA_APAGADA = new Color(90, 80, 112);
    public static final Color FUNDO_ESCURO = new Color(28, 20, 42);
    public static final Color FUNDO_PAINEL = new Color(14, 10, 24, 215);
    public static final Color VIDA = new Color(200, 60, 60);
    public static final Color RECURSO = new Color(70, 130, 220);
    public static final Color VITORIA = new Color(120, 210, 110);
    public static final Color DERROTA = new Color(220, 80, 80);

    /**
     * Define as fontes padrão dos componentes do Swing. Precisa ser chamado antes de criar as telas.
     */
    public static void aplicar() {
        Font texto = Fontes.normal(15f);
        Font destaque = Fontes.negrito(15f);
        Font leitura = Fontes.leitura(15f);
        UIManager.put("Label.font", texto);
        UIManager.put("TextField.font", leitura);
        UIManager.put("TextArea.font", leitura);
        UIManager.put("Table.font", leitura);
        UIManager.put("TableHeader.font", destaque);
        UIManager.put("Button.font", destaque);
        UIManager.put("OptionPane.messageFont", leitura);
        UIManager.put("OptionPane.buttonFont", destaque);
        UIManager.put("Button.disabledText", TEXTO_APAGADO);
    }

    /**
     * Cria um rótulo já com a fonte e a cor do jogo, para as telas não repetirem as mesmas três linhas.
     *
     * @param texto texto do rótulo
     * @param fonte fonte do rótulo
     * @param cor cor do texto
     * @return rótulo configurado
     */
    public static JLabel rotulo(String texto, Font fonte, Color cor) {
        JLabel rotulo = new JLabel(texto);
        rotulo.setFont(fonte);
        rotulo.setForeground(cor);
        return rotulo;
    }
}
