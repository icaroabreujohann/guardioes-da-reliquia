package dominio.personagem.inimigo;

import dominio.personagem.Personagem;
import dominio.personagem.guardiao.Guardiao;

/**
 * Adversário controlado pelo computador.
 * <p>
 * O turno do inimigo segue sempre o mesmo fluxo em {@link #agir(Guardiao)}, e cada subclasse
 * decide o que fazer em {@link #executarAcao(Guardiao)}. Assim a {@code Partida} trata todos
 * os inimigos do mesmo jeito, sem perguntar qual é a classe.</p>
 */
public abstract class Inimigo extends Personagem {

    /**
     * Cria um inimigo com a vida cheia.
     *
     * @param nome nome exibido
     * @param vidaMaxima vida inicial e máxima
     * @param ataque valor de ataque do golpe comum
     * @param defesa armadura fixa
     */
    protected Inimigo(String nome, int vidaMaxima, int ataque, int defesa) {
        super(nome, vidaMaxima, ataque, defesa);
    }

    /**
     * Executa a ação automática do inimigo no turno.
     *
     * @param jogador guardião que é o alvo da ação
     * @return mensagem descrevendo o que aconteceu, para o histórico
     * @throws dominio.AcaoInvalidaException se o inimigo já foi derrotado
     */
    public final String agir(Guardiao jogador) {
        exigirVivo();
        return executarAcao(jogador);
    }

    /**
     * Decisão própria de cada inimigo para o turno.
     *
     * @param jogador guardião que é o alvo da ação
     * @return mensagem descrevendo o que aconteceu
     */
    protected abstract String executarAcao(Guardiao jogador);

    /**
     * Golpe comum compartilhado pelos inimigos.
     *
     * @param jogador guardião que recebe o golpe
     * @return mensagem com o dano causado
     */
    protected final String atacarNormalmente(Guardiao jogador) {
        int dano = atacar(jogador);
        return getNome() + " atacou " + jogador.getNome() + " e causou " + dano + " de dano.";
    }

    /**
     * @return tipo do inimigo, usado no salvamento
     */
    public abstract TipoInimigo getTipo();

    /**
     * Estado próprio de cada inimigo que precisa ir para o salvamento,
     * guardado como número para todos usarem o mesmo campo do arquivo.
     *
     * @return valor do estado especial (0 quando o inimigo não tem nada a guardar)
     */
    public abstract int getEstadoEspecial(); // cada inimigo decide o que precisa guardar no salvamento, assim a persistência não precisa saber a classe

    /**
     * Restaura o estado próprio do inimigo a partir de um jogo salvo.
     *
     * @param valor valor gravado por {@link #getEstadoEspecial()}
     * @throws IllegalArgumentException se o valor não fizer sentido para este inimigo
     */
    public abstract void restaurarEstadoEspecial(int valor);
}