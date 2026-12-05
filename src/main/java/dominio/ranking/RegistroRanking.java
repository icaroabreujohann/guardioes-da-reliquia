package dominio.ranking;

import dominio.partida.ResultadoPartida;
import dominio.personagem.guardiao.TipoGuardiao;

import java.time.LocalDateTime;

/**
 * Resultado de uma partida encerrada, como aparece no ranking. É imutável.
 */
public class RegistroRanking {
    private final String nome;
    private final TipoGuardiao classe;
    private final int pontuacao;
    private final ResultadoPartida resultado;
    private final int turnos;
    private final LocalDateTime data;

    /**
     * Cria um registro do ranking.
     *
     * @param nome nome do jogador; não pode ser vazio
     * @param classe classe do guardião usado
     * @param pontuacao pontuação final; não pode ser negativa
     * @param resultado vitória ou derrota; partida em andamento não entra no ranking
     * @param turnos total de turnos da partida; não pode ser negativo
     * @param data momento em que a partida terminou
     * @throws IllegalArgumentException se algum dado for inválido
     */
    public RegistroRanking(String nome, TipoGuardiao classe, int pontuacao, ResultadoPartida resultado,
                           int turnos, LocalDateTime data) {
        if (nome == null || nome.isBlank())
            throw new IllegalArgumentException("O nome do jogador não pode ser vazio.");

        if (classe == null)
            throw new IllegalArgumentException("A classe do guardião é obrigatória.");

        if (pontuacao < 0)
            throw new IllegalArgumentException("Pontuação inválida: " + pontuacao);

        if (resultado == null || resultado == ResultadoPartida.EM_ANDAMENTO) // partida em andamento ainda não tem pontuação final
            throw new IllegalArgumentException("Só entra no ranking partida com vitória ou derrota.");

        if (turnos < 0)
            throw new IllegalArgumentException("Quantidade de turnos inválida: " + turnos);

        if (data == null)
            throw new IllegalArgumentException("A data do registro é obrigatória.");

        this.nome = nome;
        this.classe = classe;
        this.pontuacao = pontuacao;
        this.resultado = resultado;
        this.turnos = turnos;
        this.data = data;
    }

    /**
     * Compara dois registros para a ordem do ranking.
     *
     * @param outro registro com que comparar
     * @return {@code true} se este registro tem mais pontos ou, com a mesma pontuação, menos turnos
     */
    public boolean vemAntes(RegistroRanking outro) {
        if (pontuacao != outro.pontuacao)
            return pontuacao > outro.pontuacao; // quem fez mais pontos fica na frente

        return turnos < outro.turnos; // no empate, leva vantagem quem precisou de menos turnos
    }

    /**
     * @return nome do jogador
     */
    public String getNome() {
        return nome;
    }

    /**
     * @return classe do guardião usado
     */
    public TipoGuardiao getClasse() {
        return classe;
    }

    /**
     * @return pontuação final
     */
    public int getPontuacao() {
        return pontuacao;
    }

    /**
     * @return vitória ou derrota
     */
    public ResultadoPartida getResultado() {
        return resultado;
    }

    /**
     * @return total de turnos da partida
     */
    public int getTurnos() {
        return turnos;
    }

    /**
     * @return momento em que a partida terminou
     */
    public LocalDateTime getData() {
        return data;
    }
}
