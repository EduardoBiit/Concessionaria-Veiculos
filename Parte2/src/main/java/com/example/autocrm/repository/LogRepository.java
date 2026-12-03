package com.example.autocrm.repository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

public class LogRepository {
    private static final Path ARQUIVO = Paths.get("dados", "log.txt");

    public synchronized void acrescentar(String linha) {
        try {
            Files.createDirectories(ARQUIVO.getParent());
            Files.writeString(ARQUIVO, linha + System.lineSeparator(), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new PersistenciaException("Erro ao escrever no log.", e);
        }
    }
}
