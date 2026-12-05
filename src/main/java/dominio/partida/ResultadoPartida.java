package dominio.partida;

/**
 * Situação da partida. Depois de {@code VITORIA} ou {@code DERROTA} nenhuma ação de combate é aceita.
 */
public enum ResultadoPartida {
    /** A partida ainda aceita ações. */
    EM_ANDAMENTO,
    /** O jogador derrotou o inimigo do terceiro encontro. */
    VITORIA,
    /** A vida do jogador chegou a zero. */
    DERROTA
}
