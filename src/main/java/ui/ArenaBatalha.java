package ui;

import dominio.personagem.Personagem;
import dominio.personagem.guardiao.Guardiao;
import dominio.personagem.inimigo.Inimigo;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * Área do cenário onde os personagens lutam, no estilo Pokémon: o inimigo fica no alto à direita
 * com a caixa de status no canto oposto, e o jogador fica embaixo à esquerda.
 * Os sprites são desenhados direto sobre o cenário, sem cartão em volta.
 */
public class ArenaBatalha extends JPanel {
    private static final int ESCALA_SPRITE = 3;
    private static final Color SOMBRA = new Color(0, 0, 0, 110);
    private static final float OPACIDADE_DERROTADO = 0.3f;

    // posição dos pés de cada personagem, em fração da largura e da altura da arena
    private static final double JOGADOR_X = 0.27;
    private static final double JOGADOR_Y = 0.97;
    private static final double INIMIGO_X = 0.74;
    private static final double INIMIGO_Y = 0.58;

    private final Guardiao jogador;
    private final BufferedImage spriteJogador;
    private final PainelGuardiao statusJogador;
    private final PainelStatus statusInimigo = new PainelStatus();
    private Inimigo inimigo;
    private BufferedImage spriteInimigo;

    /**
     * @param jogador guardião exibido embaixo à esquerda durante toda a partida
     */
    public ArenaBatalha(Guardiao jogador) {
        this.jogador = jogador;
        this.spriteJogador = carregarSprite(jogador.getTipo().name());
        this.statusJogador = new PainelGuardiao(jogador);

        setOpaque(false);
        setLayout(new GridLayout(2, 2)); // cada caixa de status fica num quarto da arena, os sprites ocupam os outros dois
        add(posicionar(statusInimigo, GridBagConstraints.NORTHWEST));
        add(criarEspacoVazio());
        add(criarEspacoVazio());
        add(posicionar(statusJogador, GridBagConstraints.SOUTHEAST));
    }

    /**
     * Mostra o inimigo do encontro atual. A tela de combate chama quando a partida avança de encontro.
     *
     * @param inimigo inimigo a exibir
     * @param encontro número do encontro, usado no texto da caixa de status
     */
    public void exibirInimigo(Inimigo inimigo, int encontro) {
        this.inimigo = inimigo;
        this.spriteInimigo = carregarSprite(inimigo.getTipo().name());
        statusInimigo.exibir(inimigo, "Inimigo do encontro " + encontro);
        repaint();
    }

    /**
     * Relê a vida e o recurso dos dois personagens e redesenha a arena.
     */
    public void atualizar() {
        statusJogador.atualizar();
        statusInimigo.atualizar();
        repaint(); // o sprite de quem foi derrotado fica apagado
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        desenharPersonagem(g2, inimigo, spriteInimigo, INIMIGO_X, INIMIGO_Y);
        desenharPersonagem(g2, jogador, spriteJogador, JOGADOR_X, JOGADOR_Y);
    }

    private void desenharPersonagem(Graphics2D g, Personagem personagem, BufferedImage sprite,
                                    double fracaoX, double fracaoY) {
        int largura = sprite.getWidth() * ESCALA_SPRITE;
        int altura = sprite.getHeight() * ESCALA_SPRITE;
        int centroX = (int) (getWidth() * fracaoX);
        int pes = Math.max((int) (getHeight() * fracaoY), altura); // sprite alto desce um pouco em vez de ser cortado no topo

        g.setColor(SOMBRA);
        g.fillOval(centroX - largura / 2, pes - altura / 10, largura, altura / 5);

        Composite original = g.getComposite();
        if (!personagem.estaVivo())
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, OPACIDADE_DERROTADO));

        g.drawImage(sprite, centroX - largura / 2, pes - altura, largura, altura, null); // sem suavização, o pixel art continua nítido
        g.setComposite(original);
    }

    private JPanel posicionar(JComponent componente, int ancora) {
        GridBagConstraints restricoes = new GridBagConstraints();
        restricoes.anchor = ancora;
        restricoes.weightx = 1;
        restricoes.weighty = 1;

        JPanel celula = new JPanel(new GridBagLayout());
        celula.setOpaque(false);
        celula.add(componente, restricoes);
        return celula;
    }

    private JPanel criarEspacoVazio() {
        JPanel vazio = new JPanel();
        vazio.setOpaque(false);
        return vazio;
    }

    private BufferedImage carregarSprite(String tipo) {
        return Imagens.carregar("/sprites/" + tipo.toLowerCase() + ".png");
    }
}
