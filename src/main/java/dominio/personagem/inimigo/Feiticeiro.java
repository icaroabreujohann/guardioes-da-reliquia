package dominio.personagem.inimigo;

import dominio.personagem.guardiao.Guardiao;

/**
 * Chefe final, no terceiro encontro. Vida 110, ataque 18, defesa 3.
 * <p>
 * Uma única vez na partida, quando a vida fica abaixo de 40% da máxima, usa o turno para se curar em 20.
 * Nos outros turnos ataca normalmente.</p>
 */
public class Feiticeiro extends Inimigo {
    private static final int VIDA_MAXIMA = 110;
    private static final int ATAQUE = 18;
    private static final int DEFESA = 3;
    private static final int PERCENTUAL_VIDA_PARA_CURA = 40;
    private static final int CURA = 20;

    private boolean jaSeCurou;

    /**
     * Cria o Feiticeiro com os atributos fixos do tipo.
     */
    public Feiticeiro() {
        super(TipoInimigo.FEITICEIRO.getDescricao(), VIDA_MAXIMA, ATAQUE, DEFESA);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected String executarAcao(Guardiao jogador) {
        if (!jaSeCurou && estaComVidaBaixa()) {
            return seCurar();
        }
        return atacarNormalmente(jogador);
    }

    private boolean estaComVidaBaixa() {
        return getVida() * 100 < getVidaMaxima() * PERCENTUAL_VIDA_PARA_CURA;
    }

    private String seCurar() {
        jaSeCurou = true;
        int curado = curar(CURA);
        return getNome() + " se curou em " + curado + " de vida.";
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public TipoInimigo getTipo() {
        return TipoInimigo.FEITICEIRO;
    }

    /**
     * @return 1 se o Feiticeiro já se curou, 0 se ainda não
     */
    @Override
    public int getEstadoEspecial() {
        return jaSeCurou ? 1 : 0; // guardado como número para todos os inimigos usarem o mesmo campo do arquivo
    }

    /**
     * {@inheritDoc}
     *
     * @param valor 0 ou 1
     * @throws IllegalArgumentException se o valor for inválido
     */
    @Override
    public void restaurarEstadoEspecial(int valor) {
        if (valor != 0 && valor != 1)
            throw new IllegalArgumentException("Estado especial inválido para o Feiticeiro: " + valor);

        jaSeCurou = valor == 1;
    }
}