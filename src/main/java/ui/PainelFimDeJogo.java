package ui;

import dominio.partida.Partida;
import dominio.partida.ResultadoPartida;

import javax.swing.*;
import java.awt.*;

/**
 * Aparece no lugar dos botões de ação quando a partida termina: mostra o resultado, os turnos e a pontuação.
 */
public class PainelFimDeJogo extends PainelTranslucido {
    private final JLabel titulo = Tema.rotulo("", Fontes.titulo(40f), Tema.DOURADO);
    private final JLabel resumo = Tema.rotulo("", Fontes.normal(18f), Tema.TEXTO);

    /**
     * @param janela janela principal, usada pelo botão que volta ao menu
     */
    public PainelFimDeJogo(JanelaPrincipal janela) {
        super(new GridLayout(0, 1, 0, 8));
        setBorder(BorderFactory.createLineBorder(Tema.DOURADO, 2));
        titulo.setHorizontalAlignment(SwingConstants.CENTER);
        resumo.setHorizontalAlignment(SwingConstants.CENTER);

        JButton botaoRanking = new BotaoJogo("Ver ranking");
        JButton botaoMenu = new BotaoJogo("Menu inicial");
        botaoRanking.addActionListener(e -> janela.mostrarRanking());
        botaoMenu.addActionListener(e -> janela.mostrarInicio());

        add(titulo);
        add(resumo);
        add(botaoRanking);
        add(botaoMenu);
    }

    /**
     * Preenche o painel com o resultado, os turnos e a pontuação.
     *
     * @param partida partida encerrada
     */
    public void mostrar(Partida partida) {
        boolean venceu = partida.getResultado() == ResultadoPartida.VITORIA;
        titulo.setText(venceu ? "VITÓRIA!" : "DERROTA");
        titulo.setForeground(venceu ? Tema.VITORIA : Tema.DERROTA);
        resumo.setText("Turnos: " + partida.getTurnoTotal() + "   ·   Pontuação: " + partida.getPontuacao());
    }
}
