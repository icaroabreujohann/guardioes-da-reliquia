package dominio.personagem.guardiao;

/**
 * Classes que o jogador pode escolher. O nome da constante é o que vai para os arquivos de salvamento e de ranking.
 */
public enum TipoGuardiao {
    /** Arqueiro, com a habilidade Tiro Certeiro. */
    ARQUEIRO("Arqueiro"),
    /** Guerreiro, com a habilidade Golpe Poderoso. */
    GUERREIRO("Guerreiro"),
    /** Mago, com a habilidade Bola de Fogo. */
    MAGO("Mago");

    private final String descricao;

    TipoGuardiao(String descricao) {
        this.descricao = descricao;
    }

    /**
     * @return nome da classe para exibir na tela
     */
    public String getDescricao() {
        return descricao;
    }
}
