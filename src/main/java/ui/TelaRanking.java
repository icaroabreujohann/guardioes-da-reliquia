package ui;

import dominio.partida.ResultadoPartida;
import dominio.ranking.RegistroRanking;
import persistencia.PersistenciaException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Mostra o ranking gravado em arquivo, já ordenado pelo domínio (pontuação decrescente, desempate por menos turnos).
 */
public class TelaRanking extends JPanel {
    private static final String[] COLUNAS = {"#", "Nome", "Classe", "Resultado", "Pontuação", "Turnos", "Data"};
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final JanelaPrincipal janela;
    private final BufferedImage fundo = Imagens.carregar("/cenarios/inicio.png");
    private final DefaultTableModel modelo = new DefaultTableModel(COLUNAS, 0) {
        @Override
        public boolean isCellEditable(int linha, int coluna) {
            return false; // o ranking só é consultado, nunca editado pela tela
        }
    };

    /**
     * @param janela janela principal, usada para ler o ranking e voltar ao menu
     */
    public TelaRanking(JanelaPrincipal janela) {
        this.janela = janela;
        setLayout(new BorderLayout(0, 20));
        setBorder(BorderFactory.createEmptyBorder(30, 80, 30, 80));

        JLabel titulo = Tema.rotulo("Ranking", Fontes.titulo(54f), Tema.DOURADO);
        titulo.setHorizontalAlignment(SwingConstants.CENTER);

        add(titulo, BorderLayout.NORTH);
        add(criarTabela(), BorderLayout.CENTER);
        add(criarRodape(), BorderLayout.SOUTH);
    }

    /**
     * Relê o arquivo de ranking. A janela chama sempre que a tela é aberta, porque uma partida pode ter acabado.
     */
    public void atualizar() {
        modelo.setRowCount(0);
        try {
            List<RegistroRanking> registros = janela.getRepositorioRanking().carregar().getOrdenado();
            for (int i = 0; i < registros.size(); i++)
                modelo.addRow(converterEmLinha(i + 1, registros.get(i)));
        } catch (PersistenciaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Não foi possível ler o ranking",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private Object[] converterEmLinha(int posicao, RegistroRanking registro) {
        String resultado = registro.getResultado() == ResultadoPartida.VITORIA ? "Vitória" : "Derrota";
        return new Object[]{posicao, registro.getNome(), registro.getClasse().getDescricao(), resultado,
                registro.getPontuacao(), registro.getTurnos(), registro.getData().format(FORMATO_DATA)};
    }

    private JScrollPane criarTabela() {
        JTable tabela = new JTable(modelo);
        tabela.setFont(Fontes.leitura(15f));
        tabela.setRowHeight(30);
        tabela.setBackground(Tema.FUNDO_ESCURO);
        tabela.setForeground(Tema.TEXTO);
        tabela.setGridColor(Tema.BORDA_APAGADA);
        tabela.setSelectionBackground(Tema.BORDA_APAGADA);
        tabela.setSelectionForeground(Tema.DOURADO);
        tabela.getColumnModel().getColumn(0).setMaxWidth(50);
        estilizarCabecalho(tabela.getTableHeader());

        JScrollPane rolagem = new JScrollPane(tabela);
        rolagem.getViewport().setBackground(Tema.FUNDO_ESCURO);
        rolagem.setBorder(BorderFactory.createLineBorder(Tema.DOURADO, 2));
        return rolagem;
    }

    private void estilizarCabecalho(JTableHeader cabecalho) {
        cabecalho.setFont(Fontes.negrito(17f));
        cabecalho.setBackground(Tema.BORDA_APAGADA);
        cabecalho.setForeground(Tema.DOURADO);
        cabecalho.setReorderingAllowed(false);
    }

    private JPanel criarRodape() {
        JButton botaoVoltar = new BotaoJogo("Voltar");
        botaoVoltar.addActionListener(e -> janela.mostrarInicio());

        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.CENTER));
        rodape.setOpaque(false);
        rodape.add(botaoVoltar);
        return rodape;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(fundo, 0, 0, getWidth(), getHeight(), null);
    }
}
