package dominio;

/**
 * Exceção de domínio lançada quando o jogador tenta uma ação que as regras não permitem,
 * como usar a habilidade sem recurso, usar poção sem estoque ou agir depois do fim da partida.
 * <p>
 * É uma {@link RuntimeException} porque representa um erro de regra do jogo, não de ambiente.
 * Quem lança sempre valida antes de alterar o estado, então a partida continua igual
 * depois da exceção e a interface só precisa mostrar a mensagem.</p>
 */
public class AcaoInvalidaException extends RuntimeException {
    /**
     * Cria a exceção com a mensagem que será mostrada ao jogador.
     *
     * @param message motivo pelo qual a ação foi recusada
     */
    public AcaoInvalidaException(String message) {
        super(message);
    }
}
