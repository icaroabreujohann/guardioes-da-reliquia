package dominio.item;

import dominio.AcaoInvalidaException;
import dominio.personagem.Personagem;

/**
 * Inventário de poções do jogador, mantido entre os encontros.
 * <p>
 * O jogador começa com 2 poções e ganha mais uma ao vencer os encontros 1 e 2.
 * Cada poção recupera até 40 de vida.</p>
 */
public class Inventario {
    private static final int POCOES_INICIAIS = 2;
    private static final int CURA_POCAO = 40;

    private int pocoes;

    /**
     * Cria o inventário inicial, com 2 poções.
     */
    public Inventario() {
        this(POCOES_INICIAIS);
    }

    /**
     * Cria o inventário com uma quantidade definida. Usado ao carregar um jogo salvo.
     *
     * @param pocoes quantidade de poções; não pode ser negativa
     * @throws IllegalArgumentException se a quantidade for negativa
     */
    public Inventario(int pocoes) { // recebe a quantidade para poder restaurar um jogo salvo
        if (pocoes < 0)
            throw new IllegalArgumentException("Quantidade de poções inválida: " + pocoes);

        this.pocoes = pocoes;
    }

    /**
     * Usa uma poção no personagem. A poção só é gasta depois que todas as verificações passam.
     *
     * @param personagem quem bebe a poção
     * @return vida recuperada de fato, que pode ser menos de 40 perto da vida máxima
     * @throws AcaoInvalidaException se não houver poção, se o personagem já foi derrotado
     *         ou se a vida já estiver cheia
     */
    public int usarPocao(Personagem personagem) throws AcaoInvalidaException {
        if (!temPocao())
            throw new AcaoInvalidaException("Não há poções no inventário.");

        if (!personagem.estaVivo())
            throw new AcaoInvalidaException(personagem.getNome() + " foi derrotado e não pode usar poção.");

        if (personagem.getVida() == personagem.getVidaMaxima()) // a poção não curaria nada e, em combate, ainda gastaria o turno
            throw new AcaoInvalidaException("A vida já está cheia.");

        pocoes--; // só gasta a poção depois que todas as verificações passaram
        return personagem.curar(CURA_POCAO); // devolve o quanto curou de fato, que pode ser menos de 40 perto da vida máxima
    }

    /**
     * Adiciona uma poção, recebida como recompensa por vencer um encontro.
     */
    public void adicionarPocao() {
        pocoes++;
    }

    /**
     * @return {@code true} se ainda há pelo menos uma poção
     */
    public boolean temPocao() {
        return pocoes > 0;
    }

    /**
     * @return quantidade atual de poções
     */
    public int getPocoes() {
        return pocoes;
    }

    /**
     * @return quantidade de poções com que toda partida começa
     */
    public static int getPocoesIniciais() {
        return POCOES_INICIAIS;
    }
}
