package persistencia;

import dominio.item.Inventario;
import dominio.partida.Partida;
import dominio.personagem.guardiao.Guerreiro;
import dominio.personagem.guardiao.TipoGuardiao;
import dominio.personagem.inimigo.Orc;
import dominio.personagem.inimigo.TipoInimigo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class RepositorioPartidaTest {

    @TempDir
    Path pastaTemporaria; // o JUnit cria e apaga sozinho, então os dados reais do usuário nunca são tocados

    private ConfiguracaoDados configuracao;
    private RepositorioPartida repositorio;

    @BeforeEach
    void criarRepositorio() {
        configuracao = new ConfiguracaoDados(pastaTemporaria.resolve("Dados do Guardião")); // o enunciado pede caminhos com espaço e acento
        repositorio = new RepositorioPartida(configuracao);
    }

    private Partida criarPartidaNoSegundoEncontro() {
        Guerreiro guerreiro = new Guerreiro("Ana Júlia");
        guerreiro.restaurarEstado(70, true);
        guerreiro.restaurarRecurso(10);
        Orc orc = new Orc();
        orc.restaurarEstado(30, false);
        orc.restaurarEstadoEspecial(2); // o próximo turno do Orc é o do Golpe Forte

        return new Partida(guerreiro, orc, new Inventario(3), 2, 4, 12, 1, false);
    }

    @Test
    @DisplayName("5 (positivo) salvar e carregar preserva o estado completo de uma partida em andamento")
    void salvarECarregarPreservaEstadoCompleto() throws PersistenciaException {
        Partida original = criarPartidaNoSegundoEncontro();

        repositorio.salvar(original);
        Partida carregada = repositorio.carregar();

        assertEquals("Ana Júlia", carregada.getJogador().getNome());
        assertEquals(TipoGuardiao.GUERREIRO, carregada.getJogador().getTipo());
        assertEquals(70, carregada.getJogador().getVida());
        assertTrue(carregada.getJogador().isDefendendo());
        assertEquals(10, carregada.getJogador().getRecurso()); // o valor salvo, não o máximo
        assertEquals(3, carregada.getInventario().getPocoes());
        assertEquals(2, carregada.getEncontroAtual());
        assertEquals(4, carregada.getTurnoEncontro());
        assertEquals(12, carregada.getTurnoTotal());
        assertEquals(1, carregada.getDescansosUsados());
        assertFalse(carregada.isAguardandoProximoEncontro());
        assertEquals(TipoInimigo.ORC, carregada.getInimigo().getTipo());
        assertEquals(30, carregada.getInimigo().getVida());
        assertEquals(2, carregada.getInimigo().getEstadoEspecial());
        assertEquals(original.getPontuacao(), carregada.getPontuacao());
    }

    @Test
    @DisplayName("9 (negativo) arquivo corrompido é recusado e a partida atual continua igual")
    void arquivoCorrompidoERecusado() throws IOException {
        Partida atual = criarPartidaNoSegundoEncontro();
        Files.createDirectories(configuracao.getPastaDados());
        Files.writeString(configuracao.getArquivoSalvamento(), "isto não é um salvamento", StandardCharsets.UTF_8);

        assertThrows(PersistenciaException.class, () -> repositorio.carregar());

        assertEquals(70, atual.getJogador().getVida());
        assertEquals(30, atual.getInimigo().getVida());
        assertEquals(12, atual.getTurnoTotal());
    }

    @Test
    @DisplayName("9 (negativo) salvamento com dados inconsistentes é recusado e a partida atual continua igual")
    void salvamentoInconsistenteERecusado() throws IOException, PersistenciaException {
        Partida atual = criarPartidaNoSegundoEncontro();
        repositorio.salvar(atual);
        Path arquivo = configuracao.getArquivoSalvamento();
        String adulterado = Files.readString(arquivo, StandardCharsets.UTF_8).replace("pocoes=3", "pocoes=9"); // no encontro 2 o máximo possível é 3
        Files.writeString(arquivo, adulterado, StandardCharsets.UTF_8);

        assertThrows(PersistenciaException.class, () -> repositorio.carregar());

        assertEquals(3, atual.getInventario().getPocoes());
        assertEquals(70, atual.getJogador().getVida());
        assertEquals(12, atual.getTurnoTotal());
    }
}
