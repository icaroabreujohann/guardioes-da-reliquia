package dominio.partida;

/**
 * Ações que o jogador pode escolher em cada rodada de combate.
 */
public enum TipoAcao {
    /** Golpe comum: ataque menos a defesa do inimigo. */
    ATACAR,
    /** Corta pela metade o próximo dano recebido. */
    DEFENDER,
    /** Habilidade especial da classe; gasta recurso. */
    HABILIDADE,
    /** Bebe uma poção e recupera até 40 de vida. */
    POCAO
}
