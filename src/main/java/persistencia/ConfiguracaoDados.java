package persistencia;

import java.nio.file.Path;

/**
 * Define a pasta onde ficam os arquivos do jogo: {@code partida.sav} (salvamento)
 * e {@code ranking.txt} (ranking).
 * <p>
 * A pasta padrão é {@code GuardioesDaReliquia} dentro da pasta do usuário, e pode ser trocada pela tela inicial.
 * Os caminhos são montados com {@link Path#resolve(String)}, então espaços e acentos não causam problema.</p>
 */
public class ConfiguracaoDados {
    private static final String NOME_PASTA_PADRAO = "GuardioesDaReliquia";
    private static final String ARQUIVO_SALVAMENTO = "partida.sav";
    private static final String ARQUIVO_RANKING = "ranking.txt";

    private Path pastaDados;

    /**
     * Usa a pasta padrão, {@code GuardioesDaReliquia} dentro da pasta do usuário.
     */
    public ConfiguracaoDados() {
        this(Path.of(System.getProperty("user.home"), NOME_PASTA_PADRAO)); // começa na pasta do usuário até ele escolher outra
    }

    /**
     * Usa uma pasta escolhida. Os testes passam aqui um diretório temporário.
     *
     * @param pastaDados pasta dos arquivos do jogo
     * @throws IllegalArgumentException se a pasta for nula
     */
    public ConfiguracaoDados(Path pastaDados) { // os testes passam aqui um diretório temporário
        definirPasta(pastaDados);
    }

    /**
     * Troca a pasta de dados. Os repositórios passam a usar a nova pasta na próxima leitura ou gravação.
     *
     * @param pasta nova pasta de dados
     * @throws IllegalArgumentException se a pasta for nula
     */
    public void definirPasta(Path pasta) {
        if (pasta == null)
            throw new IllegalArgumentException("A pasta de dados é obrigatória.");

        pastaDados = pasta;
    }

    /**
     * @return pasta de dados atual
     */
    public Path getPastaDados() {
        return pastaDados;
    }

    /**
     * @return caminho do arquivo de salvamento dentro da pasta de dados
     */
    public Path getArquivoSalvamento() {
        return pastaDados.resolve(ARQUIVO_SALVAMENTO); // resolve monta o caminho sem concatenar texto, então espaços e acentos não atrapalham
    }

    /**
     * @return caminho do arquivo de ranking dentro da pasta de dados
     */
    public Path getArquivoRanking() {
        return pastaDados.resolve(ARQUIVO_RANKING);
    }
}
