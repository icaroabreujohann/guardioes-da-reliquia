package dominio.personagem.inimigo;

/**
 * Tipos de inimigo do jogo. O nome da constante é o que vai para o arquivo de salvamento.
 */
public enum TipoInimigo {
    /** Chefe do terceiro encontro. */
    FEITICEIRO("Feiticeiro"),
    /** Inimigo do primeiro encontro. */
    GOBLIN("Goblin"),
    /** Inimigo do segundo encontro. */
    ORC("Orc");

    private final String descricao;

    TipoInimigo(String descricao) {
        this.descricao = descricao;
    }

    /**
     * @return nome do inimigo para exibir na tela
     */
    public String getDescricao() {
        return descricao;
    }
}
