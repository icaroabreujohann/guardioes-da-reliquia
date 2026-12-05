package dominio.personagem.guardiao;

import dominio.personagem.Personagem;

/**
 * Guardião Mago. Vida 90, ataque 8, defesa 2, mana 45.
 * <p>
 * Habilidade <b>Bola de Fogo</b>: custa 15 de mana e causa 35 de dano fixo, ignorando o atributo de defesa do alvo.</p>
 */
public class Mago extends Guardiao {
    private static final int VIDA_MAXIMA = 90;
    private static final int ATAQUE = 8;
    private static final int DEFESA = 2;
    private static final int RECURSO_MAXIMO = 45;
    private static final int CUSTO_HABILIDADE = 15;
    private static final int DANO_HABILIDADE = 35;

    /**
     * Cria um Mago com os atributos fixos da classe.
     *
     * @param nome nome escolhido pelo jogador
     * @throws IllegalArgumentException se o nome for nulo ou vazio
     */
    public Mago(String nome) {
        super(nome, VIDA_MAXIMA, ATAQUE, DEFESA, RECURSO_MAXIMO, CUSTO_HABILIDADE);
    }

    /**
     * Aplica Bola de Fogo: custa 15 de mana e causa 35 de dano fixo, ignorando o atributo de defesa do alvo.
     *
     * @param alvo personagem que recebe a habilidade
     * @return dano causado no alvo
     */
    @Override
    protected int aplicarHabilidade(Personagem alvo) {
        return alvo.receberDanoDireto(DANO_HABILIDADE); //Bola de Fogo: Dano de 35, fixo.
    }

    @Override
    public TipoGuardiao getTipo() {
        return TipoGuardiao.MAGO;
    }

    @Override
    public String getNomeRecurso() {
        return "Mana";
    }

    @Override
    public String getNomeHabilidade() {
        return "Bola de Fogo";
    }
}