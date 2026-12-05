package dominio.personagem.guardiao;


import dominio.AcaoInvalidaException;
import dominio.personagem.Personagem;

/**
 * Personagem controlado pelo jogador.
 * <p>
 * Além dos atributos de {@link Personagem}, tem um recurso limitado (energia, flechas ou mana)
 * gasto pela habilidade especial. Cada subclasse define o efeito da habilidade em
 * {@link #aplicarHabilidade(Personagem)}; esta classe cuida das regras comuns: validar o alvo,
 * recusar quando falta recurso e descontar o custo.</p>
 */
public abstract class Guardiao extends Personagem {
    private final int recursoMaximo;
    private final int custoHabilidade;
    private int recurso;

    /**
     * Cria um guardião com a vida e o recurso cheios.
     *
     * @param nome nome escolhido pelo jogador
     * @param vidaMaxima vida inicial e máxima
     * @param ataque valor de ataque do golpe comum
     * @param defesa armadura fixa
     * @param recursoMaximo quantidade inicial e máxima do recurso da habilidade
     * @param custoHabilidade quanto do recurso cada uso da habilidade gasta
     * @throws IllegalArgumentException se o nome for nulo ou vazio
     */
    protected Guardiao(String nome, int vidaMaxima, int ataque, int defesa,
                       int recursoMaximo, int custoHabilidade) {
        super(nome, vidaMaxima, ataque, defesa);
        this.recursoMaximo = recursoMaximo;
        this.custoHabilidade = custoHabilidade;
        this.recurso = recursoMaximo;
    }

    /**
     * Usa a habilidade especial da classe no alvo.
     * <p>
     * Todas as verificações acontecem antes de gastar o recurso, então uma ação recusada não muda nada.
     * A chamada é polimórfica: quem chama só conhece {@code Guardiao}, e o efeito vem da subclasse.</p>
     *
     * @param alvo personagem que recebe a habilidade
     * @return mensagem descrevendo o que aconteceu, para o histórico
     * @throws AcaoInvalidaException se o guardião ou o alvo já foram derrotados,
     *         ou se não há recurso suficiente
     */
    public String usarHabilidade(Personagem alvo) throws AcaoInvalidaException {
        exigirVivo();
        if (!alvo.estaVivo()) {
            throw new AcaoInvalidaException(alvo.getNome() + " já foi derrotado.");
        }
        if (!podeUsarHabilidade()) {
            throw new AcaoInvalidaException(getNomeRecurso() + " insuficiente para " + getNomeHabilidade() + ".");
        }
        recurso -= custoHabilidade;
        int dano = aplicarHabilidade(alvo);
        return getNome() + " usou " + getNomeHabilidade() + " e causou " + dano + " de dano em " + alvo.getNome() + ".";
    }

    /**
     * Efeito próprio da habilidade de cada classe. Só é chamado depois que
     * {@link #usarHabilidade(Personagem)} validou tudo e descontou o recurso.
     *
     * @param alvo personagem que recebe a habilidade
     * @return dano causado no alvo
     */
    protected abstract int aplicarHabilidade(Personagem alvo);

    /**
     * Informa se há recurso suficiente para a habilidade. A interface usa para habilitar o botão.
     *
     * @return {@code true} se o recurso atual cobre o custo da habilidade
     */
    public boolean podeUsarHabilidade() {
        return recurso >= custoHabilidade;
    }

    /**
     * Enche o recurso até o máximo. É chamado no início de cada encontro.
     */
    public void recuperarRecurso() {
        recurso = recursoMaximo;
    }

    /**
     * Restaura o recurso a partir de um jogo salvo, usando o valor gravado e não o máximo.
     *
     * @param recurso quantidade salva, entre 0 e o máximo
     * @throws IllegalArgumentException se o valor estiver fora dos limites
     */
    public void restaurarRecurso(int recurso) { // ao carregar volta o valor salvo, não o máximo, para não devolver recurso indevidamente
        if (recurso < 0 || recurso > recursoMaximo)
            throw new IllegalArgumentException("Quantidade de " + getNomeRecurso() + " inválida: " + recurso);

        this.recurso = recurso;
    }

    /**
     * @return classe do guardião, usada no salvamento e no ranking
     */
    public abstract TipoGuardiao getTipo();

    /**
     * @return nome do recurso da habilidade, como "Mana"
     */
    public abstract String getNomeRecurso();

    /**
     * @return nome da habilidade especial, como "Bola de Fogo"
     */
    public abstract String getNomeHabilidade();

    /**
     * @return quantidade atual do recurso
     */
    public int getRecurso() {
        return recurso;
    }

    /**
     * @return quantidade máxima do recurso
     */
    public int getRecursoMaximo() {
        return recursoMaximo;
    }
}