package com.example.autocrm.service;

import com.example.autocrm.model.Administrador;
import com.example.autocrm.model.Usuarios;
import com.example.autocrm.model.Vendedor;
import com.example.autocrm.repository.UsuarioRepository;
import com.example.autocrm.repository.UsuarioRepository.UsuarioComHash;
import java.util.List;
import java.util.Optional;

public class GerenciadorUsuarios {
    private final UsuarioRepository repositorio = new UsuarioRepository();

    public Usuarios autenticar(String login, String senha) {
        if (login == null || login.trim().isEmpty() || senha == null || senha.isEmpty()) {
            throw new IllegalArgumentException("Erro: informe login e senha!");
        }
        Optional<UsuarioComHash> opt = repositorio.buscarPorLogin(login.trim());
        if (opt.isEmpty() || !SenhaUtil.conferir(senha, opt.get().senhaHash())) {
            GerenciadorLog.registrarComo(login.trim(), "Tentativa de login recusada");
            throw new IllegalArgumentException("Erro: login ou senha incorretos!");
        }
        Usuarios u = opt.get().usuario();
        Sessao.iniciar(u);
        GerenciadorLog.registrar("Login");
        return u;
    }

    public void logout() {
        if (Sessao.getUsuarioLogado() != null) {
            GerenciadorLog.registrar("Logout");
        }
        Sessao.encerrar();
    }

    public boolean existeUsuario() {
        return repositorio.contar() > 0;
    }

    public void cadastrarPrimeiroAdministrador(String nome, String login, String senha) {
        if (existeUsuario()) {
            throw new AcessoNegadoException("Acesso negado: já existe um administrador cadastrado.");
        }
        gravar(nome, login, senha, "ADMINISTRADOR");
        GerenciadorLog.registrarComo(login.trim(), "Cadastro do primeiro administrador");
    }

    public void cadastrar(String nome, String login, String senha, String perfil) {
        Sessao.exigirAdministrador();
        gravar(nome, login, senha, perfil);
        GerenciadorLog.registrar("Cadastro de usuário " + login.trim() + " (" + perfil + ")");
    }

    private void gravar(String nome, String login, String senha, String perfil) {
        if (nome == null || nome.trim().isEmpty()) throw new IllegalArgumentException("Erro: Nome do usuário é obrigatório!");
        if (login == null || login.trim().length() < 3) throw new IllegalArgumentException("Erro: login deve ter ao menos 3 caracteres!");
        if (senha == null || senha.length() < 6) throw new IllegalArgumentException("Erro: a senha deve ter ao menos 6 caracteres!");
        if (!"ADMINISTRADOR".equals(perfil) && !"VENDEDOR".equals(perfil)) throw new IllegalArgumentException("Erro: perfil inválido!");
        repositorio.inserir(nome.trim(), login.trim(), SenhaUtil.gerarHash(senha), perfil);
    }

    public List<Usuarios> listarTodos() {
        Sessao.exigirAdministrador();
        return repositorio.listarTodos();
    }

    public boolean remover(int id) {
        Sessao.exigirAdministrador();
        if (Sessao.getUsuarioLogado().getId() == id) {
            throw new IllegalArgumentException("Erro: você não pode remover o próprio usuário!");
        }
        boolean removido = repositorio.remover(id);
        if (removido) GerenciadorLog.registrar("Remoção do usuário #" + id);
        return removido;
    }
}
