package dominio.partida;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CalculadoraPontuacaoTest {

    @Test
    @DisplayName("extra (positivo) vitória soma encontros, bônus, vida e rapidez e desconta os descansos")
    void vitoriaSomaBonusEDescontaDescansos() {
        int pontos = CalculadoraPontuacao.calcular(3, ResultadoPartida.VITORIA, 50, 30, 1);

        assertEquals(570, pontos); // 300 + 200 + 50 + (100 - 30) - 50
    }

    @Test
    @DisplayName("extra (limite) derrota com muitos descansos não fica negativa")
    void derrotaNuncaFicaNegativa() {
        int pontos = CalculadoraPontuacao.calcular(0, ResultadoPartida.DERROTA, 0, 5, 3);

        assertEquals(0, pontos); // seriam -150 por causa dos descansos
    }
}
