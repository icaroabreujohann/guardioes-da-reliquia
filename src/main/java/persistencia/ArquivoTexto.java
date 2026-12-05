package persistencia;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/**
 * Leitura e gravação de arquivos de texto em UTF-8, usada pelos repositórios.
 * Converte as {@code IOException} em {@link PersistenciaException} com uma mensagem clara.
 */
class ArquivoTexto { // sem public porque só os repositórios deste pacote usam
    private static final String BOM = "﻿";

    private final Path arquivo;

    /**
     * @param arquivo caminho do arquivo
     * @throws IllegalArgumentException se o caminho for nulo
     */
    ArquivoTexto(Path arquivo) {
        if (arquivo == null)
            throw new IllegalArgumentException("O arquivo é obrigatório.");

        this.arquivo = arquivo;
    }

    /**
     * @return {@code true} se o arquivo existe
     */
    boolean existe() {
        return Files.exists(arquivo);
    }

    /**
     * Lê todas as linhas do arquivo, removendo o BOM que alguns editores do Windows colocam no início.
     *
     * @return linhas do arquivo
     * @throws PersistenciaException se a leitura falhar
     */
    List<String> lerLinhas() throws PersistenciaException {
        try {
            List<String> linhas = new ArrayList<>(Files.readAllLines(arquivo, StandardCharsets.UTF_8));
            if (!linhas.isEmpty() && linhas.get(0).startsWith(BOM)) // alguns editores do Windows põem esse caractere invisível no começo do arquivo
                linhas.set(0, linhas.get(0).substring(BOM.length()));

            return linhas;
        } catch (IOException e) {
            throw new PersistenciaException("Não foi possível ler o arquivo " + arquivo + ".", e);
        }
    }

    /**
     * Grava as linhas primeiro num arquivo {@code .tmp} e só depois substitui o arquivo final.
     * Se a gravação falhar, o arquivo anterior continua intacto.
     *
     * @param linhas conteúdo a gravar
     * @throws PersistenciaException se a gravação falhar
     */
    void gravarComTemporario(List<String> linhas) throws PersistenciaException {
        Path temporario = arquivo.resolveSibling(arquivo.getFileName() + ".tmp");

        try {
            Files.createDirectories(arquivo.toAbsolutePath().getParent());
            Files.write(temporario, linhas, StandardCharsets.UTF_8);
            Files.move(temporario, arquivo, StandardCopyOption.REPLACE_EXISTING); // só troca o arquivo bom depois que o novo foi gravado inteiro
        } catch (IOException e) {
            throw new PersistenciaException("Não foi possível gravar o arquivo " + arquivo + ".", e);
        }
    }

    /**
     * Apaga o arquivo, se ele existir.
     *
     * @throws PersistenciaException se o arquivo existir e não puder ser apagado
     */
    void apagar() throws PersistenciaException {
        try {
            Files.deleteIfExists(arquivo); // não reclama se o arquivo não existe
        } catch (IOException e) {
            throw new PersistenciaException("Não foi possível apagar o arquivo " + arquivo + ".", e);
        }
    }
}
