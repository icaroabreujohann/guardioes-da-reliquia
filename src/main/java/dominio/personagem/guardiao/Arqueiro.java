package dominio.personagem.guardiao;

import dominio.personagem.Personagem;

/**
 * Guardião Arqueiro. Vida 100, ataque 15, defesa 3, 6 flechas.
 * <p>
 * Habilidade <b>Tiro Certeiro</b>: custa 2 flechas e causa 1,5 × ataque, ignorando o atributo de defesa do alvo.</p>
 */
public class Arqueiro extends Guardiao {
    private static final int VIDA_MAXIMA = 100;
    private static final int ATAQUE = 15;
    private static final int DEFESA = 3;
    private static final int RECURSO_MAXIMO = 6;
    private static final int CUSTO_HABILIDADE = 2;

    /**
     * Cria um Arqueiro com os atributos fixos da classe.
     *
     * @param nome nome escolhido pelo jogador
     * @throws IllegalArgumentException se o nome for nulo ou vazio
     */
    public Arqueiro(String nome) {
        super(nome, VIDA_MAXIMA, ATAQUE, DEFESA, RECURSO_MAXIMO, CUSTO_HABILIDADE);
    }

    /**
     * Aplica Tiro Certeiro: custa 2 flechas e causa 1,5 × ataque, ignorando o atributo de defesa do alvo.
     *
     * @param alvo personagem que recebe a habilidade
     * @return dano causado no alvo
     */
    @Override
    protected int aplicarHabilidade(Personagem alvo) {
        return alvo.receberDanoDireto(ATAQUE * 3 / 2); //Tiro Certeiro: 1,5 × ataque, ignora o ATRIBUTO    defesa
    }

    @Override
    public TipoGuardiao getTipo() {
        return TipoGuardiao.ARQUEIRO;
    }

    @Override
    public String getNomeRecurso() {
        return "Flechas";
    }

    @Override
    public String getNomeHabilidade() {
        return "Tiro Certeiro";
    }
}