package persistencia;

import dominio.partida.ResultadoPartida;
import dominio.personagem.guardiao.TipoGuardiao;
import dominio.ranking.Ranking;
import dominio.ranking.RegistroRanking;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Lê e grava o ranking num arquivo de texto, para que ele continue disponível depois de fechar o jogo.
 * <p>
 * Formato: a primeira linha é o cabeçalho com a versão, {@code GUARDIOES-RANKING;1}, e cada linha seguinte
 * é um registro com 6 campos separados por ponto e vírgula:
 * {@code nome;classe;pontuação;resultado;turnos;data}. Exemplo:</p>
 * <pre>
 * GUARDIOES-RANKING;1
 * Ícaro;MAGO;638;VITORIA;34;2026-12-05T14:30:12
 * </pre>
 * <p>A gravação passa por um arquivo temporário, como no salvamento da partida.</p>
 */
public class RepositorioRanking {
    private static final String CABECALHO = "GUARDIOES-RANKING;1";
    private static final String SEPARADOR = ";";
    private static final int CAMPOS_POR_LINHA = 6;

    private final ConfiguracaoDados configuracao;

    /**
     * @param configuracao define a pasta onde fica o arquivo de ranking
     * @throws IllegalArgumentException se a configuração for nula
     */
    public RepositorioRanking(ConfiguracaoDados configuracao) {
        if (configuracao == null)
            throw new IllegalArgumentException("A configuração de dados é obrigatória.");

        this.configuracao = configuracao;
    }

    /**
     * Lê o ranking do arquivo. Se o arquivo ainda não existe, devolve um ranking vazio.
     *
     * @return ranking lido do arquivo
     * @throws PersistenciaException se o arquivo estiver em outro formato ou tiver alguma linha inválida
     */
    public Ranking carregar() throws PersistenciaException {
        Path caminho = configuracao.getArquivoRanking();
        ArquivoTexto arquivo = new ArquivoTexto(caminho); // cria na hora porque o usuário pode ter trocado a pasta

        if (!arquivo.existe())
            return new Ranking(); // na primeira vez ainda não há arquivo, e isso não é erro

        List<String> linhas = arquivo.lerLinhas();

        if (linhas.isEmpty() || !linhas.get(0).equals(CABECALHO))
            throw new PersistenciaException("O arquivo de ranking não está no formato esperado: " + caminho);

        Ranking ranking = new Ranking(); // monta um ranking novo, então um arquivo ruim não estraga nada que já esteja em uso
        for (int i = 1; i < linhas.size(); i++)
            ranking.adicionar(converterLinha(linhas.get(i), i + 1));

        return ranking;
    }

    /**
     * Adiciona um resultado ao ranking e regrava o arquivo já ordenado.
     *
     * @param registro resultado da partida encerrada
     * @throws PersistenciaException se o nome tiver ponto e vírgula ou se a leitura ou gravação falhar
     * @throws IllegalArgumentException se o registro for nulo
     */
    public void registrar(RegistroRanking registro) throws PersistenciaException {
        if (registro == null)
            throw new IllegalArgumentException("O registro não pode ser nulo.");

        if (registro.getNome().contains(SEPARADOR))
            throw new PersistenciaException("O nome do jogador não pode conter \"" + SEPARADOR + "\".");

        Ranking ranking = carregar(); // relê o arquivo para não perder os registros gravados antes
        ranking.adicionar(registro);

        List<String> linhas = new ArrayList<>();
        linhas.add(CABECALHO);
        for (RegistroRanking registroOrdenado : ranking.getOrdenado())
            linhas.add(converterRegistro(registroOrdenado));

        new ArquivoTexto(configuracao.getArquivoRanking()).gravarComTemporario(linhas);
    }

    private RegistroRanking converterLinha(String linha, int numeroLinha) throws PersistenciaException {
        String[] campos = linha.split(SEPARADOR, -1); // o -1 mantém os campos vazios do fim, para a contagem pegar linha incompleta

        if (campos.length != CAMPOS_POR_LINHA)
            throw new PersistenciaException("A linha " + numeroLinha + " do ranking tem " + campos.length
                    + " campos, eram esperados " + CAMPOS_POR_LINHA + ".");

        try {
            return new RegistroRanking(campos[0], TipoGuardiao.valueOf(campos[1]), Integer.parseInt(campos[2]),
                    ResultadoPartida.valueOf(campos[3]), Integer.parseInt(campos[4]), LocalDateTime.parse(campos[5]));
        } catch (IllegalArgumentException | DateTimeParseException e) { // valueOf e parseInt lançam IllegalArgumentException, e o construtor do registro também
            throw new PersistenciaException("A linha " + numeroLinha + " do ranking é inválida: " + e.getMessage(), e);
        }
    }

    private String converterRegistro(RegistroRanking registro) {
        return String.join(SEPARADOR, registro.getNome(), registro.getClasse().name(), // grava o name() do enum, que é o que o valueOf sabe ler de volta
                String.valueOf(registro.getPontuacao()), registro.getResultado().name(),
                String.valueOf(registro.getTurnos()), registro.getData().truncatedTo(ChronoUnit.SECONDS).toString()); // sem as frações de segundo, que só poluem o arquivo
    }
}
