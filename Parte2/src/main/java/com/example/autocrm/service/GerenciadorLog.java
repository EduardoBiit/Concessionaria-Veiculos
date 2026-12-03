package com.example.autocrm.service;

import com.example.autocrm.repository.LogRepository;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class GerenciadorLog {
    private static final LogRepository REPOSITORIO = new LogRepository();
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private GerenciadorLog() { }

    public static void registrar(String acao) {
        registrarComo(Sessao.nomeParaLog(), acao);
    }

    static void registrarComo(String usuario, String acao) {
        REPOSITORIO.acrescentar(LocalDateTime.now().format(FORMATO) + " | " + usuario + " | " + acao);
    }
}
