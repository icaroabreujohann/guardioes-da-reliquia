package dominio.personagem;

import dominio.personagem.guardiao.TipoGuardiao;
import dominio.personagem.inimigo.TipoInimigo;
import dominio.personagem.guardiao.Arqueiro;
import dominio.personagem.guardiao.Guardiao;
import dominio.personagem.guardiao.Guerreiro;
import dominio.personagem.guardiao.Mago;
import dominio.personagem.inimigo.Feiticeiro;
import dominio.personagem.inimigo.Goblin;
import dominio.personagem.inimigo.Inimigo;
import dominio.personagem.inimigo.Orc;

/**
 * Cria guardiões e inimigos a partir do tipo, para que o resto do programa
 * não precise conhecer as subclasses concretas. Também define qual inimigo aparece em cada encontro.
 */
public class FabricaPersonagens {

    /**
     * Cria o guardião da classe escolhida.
     *
     * @param tipo classe do guardião
     * @param nome nome escolhido pelo jogador
     * @return novo guardião com vida e recurso cheios
     * @throws IllegalArgumentException se o nome for nulo ou vazio
     */
    public static Guardiao criarGuardiao(TipoGuardiao tipo, String nome) {
        return switch (tipo) {
            case GUERREIRO -> new Guerreiro(nome);
            case ARQUEIRO -> new Arqueiro(nome);
            case MAGO -> new Mago(nome);
        };
    }

    /**
     * Cria o inimigo de um encontro: 1 = Goblin, 2 = Orc, 3 = Feiticeiro.
     *
     * @param encontro número do encontro, de 1 a 3
     * @return novo inimigo com a vida cheia
     * @throws IllegalArgumentException se o encontro não estiver entre 1 e 3
     */
    public static Inimigo criarInimigoDoEncontro(int encontro) {
        return switch (encontro) {
            case 1 -> criarInimigoPorTipo(TipoInimigo.GOBLIN);
            case 2 -> criarInimigoPorTipo(TipoInimigo.ORC);
            case 3 -> criarInimigoPorTipo(TipoInimigo.FEITICEIRO);
            default -> throw new IllegalArgumentException("Encontro inválido: " + encontro);
        };
    }

    /**
     * Cria um inimigo do tipo informado. Usado ao carregar um jogo salvo.
     *
     * @param tipo tipo do inimigo
     * @return novo inimigo com a vida cheia
     */
    public static Inimigo criarInimigoPorTipo(TipoInimigo tipo) {
        return switch (tipo) {
            case GOBLIN -> new Goblin();
            case ORC -> new Orc();
            case FEITICEIRO -> new Feiticeiro();
        };
    }
}
