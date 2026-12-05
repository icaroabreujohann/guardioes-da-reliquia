package ui;

import dominio.partida.Partida;
import persistencia.ConfiguracaoDados;
import persistencia.RepositorioPartida;
import persistencia.RepositorioRanking;

import javax.swing.*;
import java.awt.*;

/**
 * Janela única do jogo. Troca entre as telas com um CardLayout e guarda os repositórios,
 * que todas as telas usam com a mesma pasta de dados.
 */
public class JanelaPrincipal extends JFrame {
    private static final String TELA_INICIO = "inicio";
    private static final String TELA_COMBATE = "combate";
    private static final String TELA_RANKING = "ranking";

    private final CardLayout cartoes = new CardLayout();
    private final JPanel conteudo = new JPanel(cartoes);
    private final ConfiguracaoDados configuracao = new ConfiguracaoDados();
    private final RepositorioPartida repositorioPartida = new RepositorioPartida(configuracao); // os dois repositórios leem a pasta da mesma configuração,
    private final RepositorioRanking repositorioRanking = new RepositorioRanking(configuracao); // então trocar a pasta vale para os dois
    private final TelaInicio telaInicio;
    private final TelaRanking telaRanking;
    private TelaCombate telaCombate;

    /**
     * Cria a janela com a tela inicial e a tela de ranking, usando a pasta de dados padrão.
     */
    public JanelaPrincipal() {
        Tema.aplicar();
        setTitle("Guardiões da Relíquia");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        telaInicio = new TelaInicio(this);
        telaRanking = new TelaRanking(this);
        conteudo.add(telaInicio, TELA_INICIO);
        conteudo.add(telaRanking, TELA_RANKING);
        add(conteudo);

        setSize(1280, 800);
        setMinimumSize(new Dimension(1100, 720));
        setLocationRelativeTo(null);
    }

    /**
     * Abre a tela de combate para uma partida nova ou carregada, descartando a tela da partida anterior.
     *
     * @param partida partida a jogar
     */
    public void iniciarCombate(Partida partida) {
        if (telaCombate != null)
            conteudo.remove(telaCombate); // a tela antiga guarda a partida anterior, então é descartada

        telaCombate = new TelaCombate(this, partida);
        conteudo.add(telaCombate, TELA_COMBATE);
        cartoes.show(conteudo, TELA_COMBATE);
    }

    /**
     * Volta para a tela inicial, atualizando o botão Carregar.
     */
    public void mostrarInicio() {
        telaInicio.atualizar();
        cartoes.show(conteudo, TELA_INICIO);
    }

    /**
     * Abre a tela de ranking, relendo o arquivo.
     */
    public void mostrarRanking() {
        telaRanking.atualizar();
        cartoes.show(conteudo, TELA_RANKING);
    }

    /**
     * @return configuração da pasta de dados, compartilhada pelas telas
     */
    public ConfiguracaoDados getConfiguracao() {
        return configuracao;
    }

    /**
     * @return repositório do salvamento
     */
    public RepositorioPartida getRepositorioPartida() {
        return repositorioPartida;
    }

    /**
     * @return repositório do ranking
     */
    public RepositorioRanking getRepositorioRanking() {
        return repositorioRanking;
    }
}
