package ui;

import dominio.AcaoInvalidaException;
import dominio.partida.Partida;
import dominio.partida.TipoAcao;
import dominio.personagem.guardiao.Guardiao;
import dominio.ranking.RegistroRanking;
import persistencia.PersistenciaException;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.time.LocalDateTime;

/**
 * Tela do combate. Não tem regra de jogo: cada botão chama um método da {@link Partida}
 * e depois {@link #atualizarTela()} relê todo o estado da partida para redesenhar.
 */
public class TelaCombate extends JPanel {
    private static final String[] CENARIOS = {
            "/cenarios/encontro1-pantano-goblin.png",
            "/cenarios/encontro2-acampamento-orc.png",
            "/cenarios/encontro3-santuario-feiticeiro.png"};
    private static final String ACOES_COMBATE = "combate";
    private static final String ACOES_ENTRE_ENCONTROS = "entre";
    private static final String ACOES_FIM = "fim";

    private final JanelaPrincipal janela;
    private final Partida partida;

    private final ArenaBatalha arena;
    private final JLabel rotuloEncontro = Tema.rotulo("", Fontes.negrito(20f), Tema.DOURADO);
    private final JLabel rotuloTurno = Tema.rotulo("", Fontes.normal(18f), Tema.TEXTO);
    private final JLabel rotuloPocoes = Tema.rotulo("", Fontes.normal(18f), Tema.TEXTO);
    private final JTextArea historico = new JTextArea();

    private final CardLayout cartoesAcoes = new CardLayout();
    private final JPanel painelAcoes = new JPanel(cartoesAcoes);
    private final JButton botaoHabilidade;
    private final JButton botaoPocao = new BotaoJogo("Poção");
    private final JButton botaoUsarPocao = new BotaoJogo("Usar poção");
    private final JButton botaoDescansar = new BotaoJogo("Descansar");
    private final JButton botaoSalvar = new BotaoJogo("Salvar");
    private final PainelFimDeJogo painelFim;

    private BufferedImage fundo;
    private int encontroExibido; // quando a partida avança de encontro, a tela troca o inimigo e o cenário
    private boolean fimRegistrado; // garante que o resultado entra no ranking uma vez só

    /**
     * @param janela janela principal, usada para salvar, registrar no ranking e voltar ao menu
     * @param partida partida exibida e controlada pelos botões
     */
    public TelaCombate(JanelaPrincipal janela, Partida partida) {
        this.janela = janela;
        this.partida = partida;
        this.arena = new ArenaBatalha(partida.getJogador());
        this.botaoHabilidade = new BotaoJogo(partida.getJogador().getNomeHabilidade());
        this.painelFim = new PainelFimDeJogo(janela);

        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(16, 24, 20, 24));
        add(criarBarraSuperior(), BorderLayout.NORTH);
        add(arena, BorderLayout.CENTER);
        add(criarParteInferior(), BorderLayout.SOUTH);

        atualizarTela();
    }

    // ---------- montagem da tela ----------

    private JPanel criarBarraSuperior() {
        JPanel informacoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 28, 0));
        informacoes.setOpaque(false);
        informacoes.add(rotuloEncontro);
        informacoes.add(rotuloTurno);
        informacoes.add(rotuloPocoes);

        JButton botaoMenu = new BotaoJogo("Menu");
        botaoSalvar.addActionListener(e -> salvar());
        botaoMenu.addActionListener(e -> voltarAoMenu());

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botoes.setOpaque(false);
        botoes.add(botaoSalvar);
        botoes.add(botaoMenu);

        JPanel barra = new PainelTranslucido(new BorderLayout());
        barra.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 10));
        barra.add(informacoes, BorderLayout.WEST);
        barra.add(botoes, BorderLayout.EAST);
        return barra;
    }

    private JPanel criarParteInferior() {
        historico.setEditable(false);
        historico.setLineWrap(true);
        historico.setWrapStyleWord(true);
        historico.setFont(Fontes.leitura(14f));
        historico.setBackground(Tema.FUNDO_ESCURO);
        historico.setForeground(Tema.TEXTO);
        historico.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        JScrollPane rolagem = new JScrollPane(historico);
        rolagem.setBorder(BorderFactory.createLineBorder(Tema.DOURADO, 2));
        rolagem.setPreferredSize(new Dimension(0, 190));

        painelAcoes.setOpaque(false);
        painelAcoes.setPreferredSize(new Dimension(440, 190));
        painelAcoes.add(criarAcoesDeCombate(), ACOES_COMBATE);
        painelAcoes.add(criarAcoesEntreEncontros(), ACOES_ENTRE_ENCONTROS);
        painelAcoes.add(painelFim, ACOES_FIM);

        JPanel inferior = new JPanel(new BorderLayout(16, 0));
        inferior.setOpaque(false);
        inferior.add(rolagem, BorderLayout.CENTER);
        inferior.add(painelAcoes, BorderLayout.EAST);
        return inferior;
    }

    private JPanel criarAcoesDeCombate() {
        JButton botaoAtacar = new BotaoJogo("Atacar");
        JButton botaoDefender = new BotaoJogo("Defender");
        botaoAtacar.addActionListener(e -> executarRodada(TipoAcao.ATACAR));
        botaoDefender.addActionListener(e -> executarRodada(TipoAcao.DEFENDER));
        botaoHabilidade.addActionListener(e -> executarRodada(TipoAcao.HABILIDADE));
        botaoPocao.addActionListener(e -> executarRodada(TipoAcao.POCAO));

        JPanel acoes = new JPanel(new GridLayout(2, 2, 10, 10));
        acoes.setOpaque(false);
        acoes.add(botaoAtacar);
        acoes.add(botaoDefender);
        acoes.add(botaoHabilidade);
        acoes.add(botaoPocao);
        return acoes;
    }

    private JPanel criarAcoesEntreEncontros() {
        JButton botaoAvancar = new BotaoJogo("Próximo encontro");
        botaoUsarPocao.addActionListener(e -> executar(() -> partida.usarPocaoEntreEncontros()));
        botaoDescansar.addActionListener(e -> executar(() -> partida.descansar()));
        botaoAvancar.addActionListener(e -> executar(() -> partida.avancarEncontro()));

        JPanel acoes = new JPanel(new GridLayout(0, 1, 0, 10));
        acoes.setOpaque(false);
        acoes.add(botaoUsarPocao);
        acoes.add(botaoDescansar);
        acoes.add(botaoAvancar);
        return acoes;
    }

    // ---------- eventos dos botões ----------

    private void executarRodada(TipoAcao acao) {
        executar(() -> partida.executarRodada(acao));
    }

    /**
     * Roda uma ação da partida. Se o domínio recusar, mostra o motivo; a partida não muda,
     * porque o domínio valida antes de alterar o estado.
     */
    private void executar(Runnable acao) {
        try {
            acao.run();
        } catch (AcaoInvalidaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Ação inválida", JOptionPane.WARNING_MESSAGE);
        }
        atualizarTela();
    }

    private void salvar() {
        try {
            janela.getRepositorioPartida().salvar(partida);
            JOptionPane.showMessageDialog(this, "Partida salva em " + janela.getConfiguracao().getPastaDados(),
                    "Salvo", JOptionPane.INFORMATION_MESSAGE);
        } catch (PersistenciaException ex) {
            mostrarErro("Não foi possível salvar", ex);
        }
    }

    private void voltarAoMenu() {
        if (!partida.isEncerrada()) {
            int resposta = JOptionPane.showConfirmDialog(this,
                    "Voltar ao menu? O que não foi salvo será perdido.", "Menu", JOptionPane.YES_NO_OPTION);
            if (resposta != JOptionPane.YES_OPTION)
                return;
        }
        janela.mostrarInicio();
    }

    // ---------- atualização da tela ----------

    private void atualizarTela() {
        if (encontroExibido != partida.getEncontroAtual())
            exibirEncontroAtual();

        arena.atualizar();
        atualizarInformacoes();
        atualizarHistorico();
        atualizarBotoes();

        if (partida.isEncerrada() && !fimRegistrado)
            encerrarPartida();
    }

    private void exibirEncontroAtual() {
        encontroExibido = partida.getEncontroAtual();
        fundo = Imagens.carregar(CENARIOS[encontroExibido - 1]);
        arena.exibirInimigo(partida.getInimigo(), encontroExibido);
        repaint();
    }

    private void atualizarInformacoes() {
        rotuloEncontro.setText("Encontro " + partida.getEncontroAtual() + " de " + CENARIOS.length);
        rotuloTurno.setText("Turno " + partida.getTurnoEncontro() + "  (total " + partida.getTurnoTotal() + ")");
        rotuloPocoes.setText("Poções: " + partida.getInventario().getPocoes());
    }

    private void atualizarHistorico() {
        historico.setText(String.join("\n", partida.getHistorico()));
        historico.setCaretPosition(historico.getDocument().getLength()); // rola até a última ação
    }

    private void atualizarBotoes() {
        Guardiao jogador = partida.getJogador();
        boolean temPocao = partida.getInventario().temPocao();
        boolean vidaIncompleta = jogador.getVida() < jogador.getVidaMaxima();

        botaoHabilidade.setEnabled(jogador.podeUsarHabilidade());
        botaoPocao.setEnabled(temPocao && vidaIncompleta);
        botaoUsarPocao.setEnabled(temPocao && vidaIncompleta);
        botaoDescansar.setEnabled(vidaIncompleta);
        botaoSalvar.setEnabled(!partida.isEncerrada());

        cartoesAcoes.show(painelAcoes, cartaoDeAcoesAtual());
    }

    private String cartaoDeAcoesAtual() {
        if (partida.isEncerrada())
            return ACOES_FIM;

        if (partida.isAguardandoProximoEncontro())
            return ACOES_ENTRE_ENCONTROS;

        return ACOES_COMBATE;
    }

    // ---------- fim de jogo ----------

    private void encerrarPartida() {
        fimRegistrado = true;
        painelFim.mostrar(partida);
        registrarNoRanking();
        apagarSalvamento();
    }

    private void registrarNoRanking() {
        Guardiao jogador = partida.getJogador();
        RegistroRanking registro = new RegistroRanking(jogador.getNome(), jogador.getTipo(), partida.getPontuacao(),
                partida.getResultado(), partida.getTurnoTotal(), LocalDateTime.now());
        try {
            janela.getRepositorioRanking().registrar(registro);
        } catch (PersistenciaException ex) {
            mostrarErro("Não foi possível registrar no ranking", ex);
        }
    }

    private void apagarSalvamento() { // sem isso daria para carregar o último save e refazer o final
        try {
            janela.getRepositorioPartida().apagarSalvamento();
        } catch (PersistenciaException ex) {
            mostrarErro("Não foi possível apagar o salvamento antigo", ex);
        }
    }

    private void mostrarErro(String titulo, PersistenciaException ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), titulo, JOptionPane.ERROR_MESSAGE);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(fundo, 0, 0, getWidth(), getHeight(), null);
    }
}
