package dominio.partida;

import dominio.AcaoInvalidaException;
import dominio.item.Inventario;
import dominio.personagem.guardiao.Arqueiro;
import dominio.personagem.guardiao.Guardiao;
import dominio.personagem.guardiao.Guerreiro;
import dominio.personagem.guardiao.Mago;
import dominio.personagem.inimigo.Feiticeiro;
import dominio.personagem.inimigo.Goblin;
import dominio.personagem.inimigo.TipoInimigo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PartidaTest {

    @Test
    @DisplayName("1 (positivo) partida nova começa com os atributos da classe, 2 poções e o Goblin")
    void partidaNovaInicializaAtributosEInventario() {
        Arqueiro arqueiro = new Arqueiro("Bia");

        Partida partida = new Partida(arqueiro);

        Guardiao jogador = partida.getJogador();
        assertEquals("Bia", jogador.getNome());
        assertEquals(100, jogador.getVida());
        assertEquals(100, jogador.getVidaMaxima());
        assertEquals(15, jogador.getAtaque());
        assertEquals(3, jogador.getDefesa());
        assertEquals(6, jogador.getRecurso());
        assertEquals(2, partida.getInventario().getPocoes());
        assertEquals(1, partida.getEncontroAtual());
        assertEquals(TipoInimigo.GOBLIN, partida.getInimigo().getTipo());
        assertEquals(0, partida.getTurnoTotal());
        assertEquals(ResultadoPartida.EM_ANDAMENTO, partida.getResultado());
    }

    @Test
    @DisplayName("7 (negativo) habilidade sem recurso é recusada sem mudar o estado nem gastar o turno")
    void habilidadeSemRecursoERecusadaSemGastarTurno() {
        Guerreiro guerreiro = new Guerreiro("Ana");
        guerreiro.restaurarRecurso(5); // o Golpe Poderoso custa 10
        Partida partida = new Partida(guerreiro);
        int tamanhoDoHistorico = partida.getHistorico().size();

        assertThrows(AcaoInvalidaException.class, () -> partida.executarRodada(TipoAcao.HABILIDADE));

        assertEquals(5, guerreiro.getRecurso());
        assertEquals(40, partida.getInimigo().getVida());
        assertEquals(110, guerreiro.getVida()); // o Goblin também não chegou a agir
        assertEquals(0, partida.getTurnoEncontro());
        assertEquals(0, partida.getTurnoTotal());
        assertEquals(tamanhoDoHistorico, partida.getHistorico().size());
    }

    @Test
    @DisplayName("8 (negativo) poção com o estoque vazio é recusada sem efeitos")
    void pocaoSemEstoqueERecusadaSemEfeitos() {
        Guerreiro guerreiro = new Guerreiro("Ana");
        guerreiro.restaurarEstado(50, false);
        Partida partida = new Partida(guerreiro, new Goblin(), new Inventario(0), 1, 3, 3, 0, false);

        assertThrows(AcaoInvalidaException.class, () -> partida.executarRodada(TipoAcao.POCAO));

        assertEquals(0, partida.getInventario().getPocoes());
        assertEquals(50, guerreiro.getVida());
        assertEquals(40, partida.getInimigo().getVida());
        assertEquals(3, partida.getTurnoTotal());
    }

    @Test
    @DisplayName("10 (negativo) depois da vitória as ações são bloqueadas e o estado final não muda")
    void acaoDepoisDaVitoriaEBloqueada() {
        Feiticeiro feiticeiro = new Feiticeiro();
        feiticeiro.restaurarEstado(1, false);
        Partida partida = new Partida(new Mago("Caio"), feiticeiro, new Inventario(2), 3, 4, 20, 0, false);
        partida.executarRodada(TipoAcao.ATACAR); // derruba o Feiticeiro e encerra o último encontro
        int pontuacaoFinal = partida.getPontuacao();

        assertThrows(AcaoInvalidaException.class, () -> partida.executarRodada(TipoAcao.ATACAR));
        assertThrows(AcaoInvalidaException.class, () -> partida.usarPocaoEntreEncontros());
        assertThrows(AcaoInvalidaException.class, () -> partida.avancarEncontro());

        assertEquals(ResultadoPartida.VITORIA, partida.getResultado());
        assertEquals(21, partida.getTurnoTotal());
        assertEquals(90, partida.getJogador().getVida());
        assertEquals(pontuacaoFinal, partida.getPontuacao());
    }

    @Test
    @DisplayName("extra (positivo) vencer o encontro dá uma poção e avançar traz o Orc com o recurso cheio")
    void vencerEncontroDaPocaoEAvancarRecuperaRecurso() {
        Mago mago = new Mago("Caio");
        mago.restaurarRecurso(0);
        Goblin goblin = new Goblin();
        goblin.restaurarEstado(1, false);
        Partida partida = new Partida(mago, goblin, new Inventario(2), 1, 5, 5, 0, false);

        partida.executarRodada(TipoAcao.ATACAR);
        boolean aguardandoDepoisDaVitoria = partida.isAguardandoProximoEncontro();
        int pocoesDepoisDaVitoria = partida.getInventario().getPocoes();
        partida.avancarEncontro();

        assertTrue(aguardandoDepoisDaVitoria);
        assertEquals(3, pocoesDepoisDaVitoria);
        assertEquals(2, partida.getEncontroAtual());
        assertEquals(TipoInimigo.ORC, partida.getInimigo().getTipo());
        assertEquals(45, mago.getRecurso());
        assertEquals(0, partida.getTurnoEncontro());
        assertEquals(6, partida.getTurnoTotal()); // o total continua contando de um encontro para o outro
    }
}
