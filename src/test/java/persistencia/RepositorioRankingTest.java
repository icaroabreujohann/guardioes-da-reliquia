package persistencia;

import dominio.partida.ResultadoPartida;
import dominio.personagem.guardiao.TipoGuardiao;
import dominio.ranking.RegistroRanking;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RepositorioRankingTest {

    @TempDir
    Path pastaTemporaria;

    @Test
    @DisplayName("extra (positivo) ranking continua salvo e ordenado depois de reabrir, com desempate por turnos")
    void rankingContinuaOrdenadoDepoisDeReabrir() throws PersistenciaException {
        ConfiguracaoDados configuracao = new ConfiguracaoDados(pastaTemporaria);
        LocalDateTime data = LocalDateTime.of(2026, 12, 4, 10, 0);
        RepositorioRanking repositorio = new RepositorioRanking(configuracao);
        repositorio.registrar(new RegistroRanking("Ana", TipoGuardiao.GUERREIRO, 200, ResultadoPartida.DERROTA, 40, data));
        repositorio.registrar(new RegistroRanking("Bia", TipoGuardiao.ARQUEIRO, 570, ResultadoPartida.VITORIA, 30, data));
        repositorio.registrar(new RegistroRanking("Caio", TipoGuardiao.MAGO, 200, ResultadoPartida.DERROTA, 25, data));

        List<RegistroRanking> ordenado = new RepositorioRanking(configuracao).carregar().getOrdenado(); // um repositório novo faz o papel de fechar e reabrir o jogo

        assertEquals(3, ordenado.size());
        assertEquals("Bia", ordenado.get(0).getNome());
        assertEquals("Caio", ordenado.get(1).getNome()); // empatou com a Ana nos pontos, mas usou menos turnos
        assertEquals("Ana", ordenado.get(2).getNome());
    }
}
