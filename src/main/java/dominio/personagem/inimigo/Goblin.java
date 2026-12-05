package dominio.personagem.inimigo;

import dominio.personagem.guardiao.Guardiao;

/**
 * Inimigo do primeiro encontro. Vida 40, ataque 8, defesa 1. Sempre ataca normalmente.
 */
public class Goblin extends Inimigo {
    private static final int VIDA_MAXIMA = 40;
    private static final int ATAQUE = 8;
    private static final int DEFESA = 1;

    /**
     * Cria o Goblin com os atributos fixos do tipo.
     */
    public Goblin() {
        super(TipoInimigo.GOBLIN.getDescricao(), VIDA_MAXIMA, ATAQUE, DEFESA);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected String executarAcao(Guardiao jogador) {
        return atacarNormalmente(jogador);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public TipoInimigo getTipo() {
        return TipoInimigo.GOBLIN;
    }

    /**
     * @return sempre 0, porque o Goblin não tem estado além da vida
     */
    @Override
    public int getEstadoEspecial() {
        return 0; // o Goblin não tem nada além da vida para guardar
    }

    /**
     * {@inheritDoc}
     *
     * @param valor precisa ser 0
     * @throws IllegalArgumentException se o valor for inválido
     */
    @Override
    public void restaurarEstadoEspecial(int valor) {
        if (valor != 0)
            throw new IllegalArgumentException("Estado especial inválido para o Goblin: " + valor);
    }
}