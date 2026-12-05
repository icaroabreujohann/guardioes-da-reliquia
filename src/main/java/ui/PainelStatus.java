package ui;

import dominio.personagem.Personagem;

import javax.swing.*;
import java.awt.*;

/**
 * Caixa de status de um personagem no estilo Pokémon: nome, detalhe e barra de vida.
 * O {@link PainelGuardiao} estende esta caixa para mostrar também o recurso.
 */
public class PainelStatus extends PainelTranslucido {
    private static final int LARGURA = 320;

    private final JLabel nome = Tema.rotulo("", Fontes.negrito(22f), Tema.DOURADO);
    private final JLabel aviso = Tema.rotulo("", Fontes.negrito(14f), Tema.RECURSO);
    private final JLabel detalhe = Tema.rotulo("", Fontes.leitura(13f), Tema.TEXTO);
    private final BarraStatus barraVida = new BarraStatus(Tema.VIDA);
    protected final JPanel barras = new JPanel(new GridLayout(0, 1, 0, 5));

    private Personagem personagem;

    /**
     * Cria a caixa vazia; o personagem é definido depois com {@link #exibir(Personagem, String)}.
     */
    public PainelStatus() {
        super(new BorderLayout(0, 6));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.DOURADO, 2),
                BorderFactory.createEmptyBorder(8, 14, 10, 14)));

        barras.setOpaque(false);
        barras.add(barraVida);

        add(criarCabecalho(), BorderLayout.NORTH);
        add(barras, BorderLayout.CENTER);
    }

    /**
     * Troca o personagem exibido. É chamado de novo quando o inimigo muda de um encontro para o outro.
     *
     * @param personagem personagem a exibir
     * @param detalhe texto de apoio abaixo do nome, como a classe ou o encontro
     */
    public void exibir(Personagem personagem, String detalhe) {
        this.personagem = personagem;
        this.nome.setText(personagem.getNome());
        this.detalhe.setText(detalhe);
        atualizar();
    }

    /**
     * Relê a vida e o estado do personagem. A tela de combate chama depois de cada ação.
     */
    public void atualizar() {
        barraVida.setValores(personagem.getVida(), personagem.getVidaMaxima());
        aviso.setText(personagem.isDefendendo() ? "DEFENDENDO" : "");
    }

    private JPanel criarCabecalho() {
        JPanel linhaNome = new JPanel(new BorderLayout());
        linhaNome.setOpaque(false);
        linhaNome.add(nome, BorderLayout.WEST);
        linhaNome.add(aviso, BorderLayout.EAST);

        JPanel cabecalho = new JPanel(new GridLayout(2, 1));
        cabecalho.setOpaque(false);
        cabecalho.add(linhaNome);
        cabecalho.add(detalhe);
        return cabecalho;
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(LARGURA, super.getPreferredSize().height); // largura fixa para a caixa não mudar de tamanho com o nome
    }
}
