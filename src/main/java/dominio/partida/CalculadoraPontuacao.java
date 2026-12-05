package dominio.partida;


/**
 * Calcula a pontuação da partida.
 * <pre>
 * pontos = 100 × encontros vencidos
 * se vitória: pontos += 200 + vida restante + max(0, 100 - turnos)
 * pontos -= 50 × descansos
 * pontuação = max(0, pontos)
 * </pre>
 * Vida restante e rapidez só contam na vitória, senão morrer cedo daria mais pontos.
 * O resultado nunca é negativo.
 */
public class CalculadoraPontuacao {
    private static final int PONTOS_POR_ENCONTRO = 100;
    private static final int BONUS_VITORIA = 200;
    private static final int LIMITE_BONUS_TURNOS = 100;
    private static final int PENALIDADE_DESCANSO = 50;

    /**
     * Construtor padrão. A calculadora não guarda estado; o cálculo é feito pelo método estático.
     */
    public CalculadoraPontuacao() {
    }

    /**
     * Aplica a fórmula de pontuação.
     *
     * @param encontrosVencidos quantos encontros o jogador venceu
     * @param resultado resultado atual da partida
     * @param vidaRestante vida do jogador, que só conta na vitória
     * @param turnos total de turnos da partida, que só conta na vitória
     * @param descansos quantos descansos foram usados entre os encontros
     * @return pontuação, nunca negativa
     */
    public static int calcular(int encontrosVencidos, ResultadoPartida resultado, int vidaRestante, int turnos,
                               int descansos) {
        int pontos = PONTOS_POR_ENCONTRO * encontrosVencidos;

        if (resultado == ResultadoPartida.VITORIA) // vida e rapidez só contam para quem vence; senão morrer cedo daria mais pontos
            pontos += BONUS_VITORIA + vidaRestante + Math.max(0, LIMITE_BONUS_TURNOS - turnos);

        pontos -= PENALIDADE_DESCANSO * descansos; // o descanso cura tudo, então precisa ter um custo
        return Math.max(0, pontos);
    }
}
