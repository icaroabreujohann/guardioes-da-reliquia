package dominio.partida;


public class CalculadoraPontuacao {
    private static final int PONTOS_POR_ENCONTRO = 100;
    private static final int BONUS_VITORIA = 200;
    private static final int LIMITE_BONUS_TURNOS = 100;
    private static final int PENALIDADE_DESCANSO = 50;

    public CalculadoraPontuacao() {
    }

    public static int calcular(int encontrosVencidos, ResultadoPartida resultado, int vidaRestante, int turnos,
                               int descansos) {
        int pontos = PONTOS_POR_ENCONTRO * encontrosVencidos;

        if (resultado == ResultadoPartida.VITORIA) // vida e rapidez só contam para quem vence; senão morrer cedo daria mais pontos
            pontos += BONUS_VITORIA + vidaRestante + Math.max(0, LIMITE_BONUS_TURNOS - turnos);

        pontos -= PENALIDADE_DESCANSO * descansos; // o descanso cura tudo, então precisa ter um custo
        return Math.max(0, pontos);
    }
}
