package dominio.personagem.guardiao;

import dominio.personagem.Personagem;

/**
 * Guardião Guerreiro. Vida 110, ataque 12, defesa 5, energia 30.
 * <p>
 * Habilidade <b>Golpe Poderoso</b>: custa 10 de energia e causa 2 × ataque, menos a defesa do alvo.</p>
 */
public class Guerreiro extends Guardiao {
    private static final int VIDA_MAXIMA = 110;
    private static final int ATAQUE = 12;
    private static final int DEFESA = 5;
    private static final int RECURSO_MAXIMO = 30;
    private static final int CUSTO_HABILIDADE = 10;

    /**
     * Cria um Guerreiro com os atributos fixos da classe.
     *
     * @param nome nome escolhido pelo jogador
     * @throws IllegalArgumentException se o nome for nulo ou vazio
     */
    public Guerreiro(String nome) {
        super(nome, VIDA_MAXIMA, ATAQUE, DEFESA, RECURSO_MAXIMO, CUSTO_HABILIDADE);
    }

    /**
     * Aplica Golpe Poderoso: custa 10 de energia e causa 2 × ataque, menos a defesa do alvo.
     *
     * @param alvo personagem que recebe a habilidade
     * @return dano causado no alvo
     */
    @Override
    protected int aplicarHabilidade(Personagem alvo) {
        return alvo.receberDano(ATAQUE * 2); //Golpe Poderoso: 2 × ataque − defesa do alvo
    }

    @Override
    public TipoGuardiao getTipo() {
        return TipoGuardiao.GUERREIRO;
    }

    @Override
    public String getNomeRecurso() {
        return "Energia";
    }

    @Override
    public String getNomeHabilidade() {
        return "Golpe Poderoso";
    }
}