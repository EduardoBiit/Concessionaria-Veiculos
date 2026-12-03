package com.example.autocrm.service;

import com.example.autocrm.model.Administrador;
import com.example.autocrm.model.Usuarios;

public final class Sessao {
    private static Usuarios usuarioLogado;

    private Sessao() { }

    static void iniciar(Usuarios usuario) { usuarioLogado = usuario; }
    static void encerrar() { usuarioLogado = null; }

    public static Usuarios getUsuarioLogado() { return usuarioLogado; }

    public static boolean isAdministrador() { return usuarioLogado instanceof Administrador; }

    public static String nomeParaLog() {
        return usuarioLogado == null ? "sistema" : usuarioLogado.getLogin();
    }

    public static void exigirLogin() {
        if (usuarioLogado == null) throw new AcessoNegadoException("Acesso negado: faça login primeiro.");
    }

    public static void exigirAdministrador() {
        exigirLogin();
        if (!isAdministrador()) {
            throw new AcessoNegadoException("Acesso negado: apenas o Administrador pode realizar esta operação.");
        }
    }
}
