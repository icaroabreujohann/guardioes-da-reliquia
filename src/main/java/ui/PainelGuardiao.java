package ui;

import dominio.personagem.guardiao.Guardiao;

/**
 * Caixa de status do jogador: além da vida, mostra o recurso da habilidade (fúria, energia ou mana).
 */
public class PainelGuardiao extends PainelStatus {
    private final BarraStatus barraRecurso = new BarraStatus(Tema.RECURSO);
    private final Guardiao guardiao;

    /**
     * @param guardiao guardião do jogador
     */
    public PainelGuardiao(Guardiao guardiao) {
        this.guardiao = guardiao;
        barras.add(barraRecurso);
        exibir(guardiao, guardiao.getTipo().getDescricao() + " · " + guardiao.getNomeRecurso());
    }

    /**
     * Relê a vida e também o recurso da habilidade.
     */
    @Override
    public void atualizar() {
        super.atualizar();
        barraRecurso.setValores(guardiao.getRecurso(), guardiao.getRecursoMaximo());
    }
}
