package persistencia;

/**
 * Falha ao ler, gravar ou interpretar os arquivos do jogo: arquivo inexistente,
 * formato inválido, dados inconsistentes ou erro de entrada e saída.
 * <p>
 * É uma exceção verificada para que o compilador obrigue a interface a tratar essas falhas
 * e mostrar a mensagem ao usuário, sem encerrar o jogo.</p>
 */
public class PersistenciaException extends Exception { // verificada, para o compilador obrigar a tela a tratar as falhas de arquivo
    /**
     * @param mensagem descrição do problema, mostrada ao usuário
     */
    public PersistenciaException(String mensagem) {
        super(mensagem);
    }

    /**
     * @param mensagem descrição do problema, mostrada ao usuário
     * @param causa exceção original, como a {@code IOException} do sistema de arquivos
     */
    public PersistenciaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
