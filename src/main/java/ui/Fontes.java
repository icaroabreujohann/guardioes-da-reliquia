package ui;

import java.awt.Font;
import java.awt.FontFormatException;
import java.io.IOException;
import java.io.InputStream;

/**
 * Fontes do jogo, carregadas de dentro do {@code .jar}, para não depender de estarem instaladas no computador.
 * Pixelify Sans é a fonte de pixel art dos títulos e botões; Inter é usada para textos pequenos e longos.
 */
public class Fontes {
    // as fontes vão dentro do .jar, então o jogo não depende de elas estarem instaladas no PC
    private static final Font REGULAR = carregar("/fontes/PixelifySans-Regular.ttf");
    private static final Font NEGRITO = carregar("/fontes/PixelifySans-Bold.ttf");
    private static final float MENOR_TAMANHO_NEGRITO = 30f;
    private static final Font LEITURA = carregar("/fontes/Inter-Regular.ttf"); // pixel art fica difícil de ler em texto pequeno e corrido

    /**
     * @param tamanho tamanho em pontos
     * @return fonte de pixel art regular
     */
    public static Font normal(float tamanho) {
        return REGULAR.deriveFont(tamanho);
    }

    /**
     * Fonte de pixel art em negrito. Abaixo de 30 pontos devolve a regular, porque a negrito fica ilegível.
     *
     * @param tamanho tamanho em pontos
     * @return fonte para destaques
     */
    public static Font negrito(float tamanho) {
        if (tamanho < MENOR_TAMANHO_NEGRITO) // abaixo disso as aberturas finas da Bold somem (o "c" vira "o"), e a Regular continua legível
            return REGULAR.deriveFont(tamanho);

        return NEGRITO.deriveFont(tamanho);
    }

    /**
     * @param tamanho tamanho em pontos
     * @return fonte para títulos
     */
    public static Font titulo(float tamanho) {
        return negrito(tamanho);
    }

    /**
     * A Pixelify Sans não tem itálico, então devolve a regular.
     *
     * @param tamanho tamanho em pontos
     * @return fonte regular
     */
    public static Font italico(float tamanho) { // a Pixelify Sans não tem itálico; um itálico sintético borraria os pixels
        return REGULAR.deriveFont(tamanho);
    }

    /**
     * Fonte para textos pequenos ou longos, como o histórico, a tabela do ranking e as mensagens.
     *
     * @param tamanho tamanho em pontos
     * @return fonte Inter regular
     */
    public static Font leitura(float tamanho) {
        return LEITURA.deriveFont(tamanho);
    }

    private static Font carregar(String caminho) {
        try (InputStream arquivo = Fontes.class.getResourceAsStream(caminho)) {
            if (arquivo == null)
                throw new IllegalStateException("Fonte não encontrada: " + caminho);

            return Font.createFont(Font.TRUETYPE_FONT, arquivo);
        } catch (IOException | FontFormatException e) {
            throw new IllegalStateException("Não foi possível ler a fonte: " + caminho, e);
        }
    }
}
