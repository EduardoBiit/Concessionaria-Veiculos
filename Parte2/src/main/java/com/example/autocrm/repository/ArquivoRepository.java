package com.example.autocrm.repository;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

public class ArquivoRepository {
    private static final Path BASE = Paths.get("dados");

    public String guardar(File origem, String subpasta, String nomeDestino) {
        try {
            Path pasta = BASE.resolve(subpasta);
            Files.createDirectories(pasta);
            Path destino = pasta.resolve(nomeDestino);
            Files.copy(origem.toPath(), destino, StandardCopyOption.REPLACE_EXISTING);
            return destino.toString();
        } catch (IOException e) {
            throw new PersistenciaException("Erro ao salvar o arquivo em disco.", e);
        }
    }

    public void exportar(String caminho, File destino) {
        try {
            Files.copy(Paths.get(caminho), destino.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new PersistenciaException("Erro ao baixar o arquivo.", e);
        }
    }

    public void apagar(String caminho) {
        if (caminho == null) return;
        try {
            Files.deleteIfExists(Paths.get(caminho));
        } catch (IOException e) {
            throw new PersistenciaException("Erro ao apagar o arquivo.", e);
        }
    }
}
