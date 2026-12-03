package com.example.autocrm.service;

import com.example.autocrm.model.Cliente;
import com.example.autocrm.repository.ClienteRepository;
import java.util.List;
import java.util.Optional;

public class GerenciadorCliente {
    private final ClienteRepository repositorio = new ClienteRepository();

    // CREATE (Com validação de dados obrigatórios - Requisito TDE)
    public void cadastrar(Cliente cliente) {
        if (cliente.getNome() == null || cliente.getNome().trim().isEmpty()) {
            throw new IllegalArgumentException("Erro: Nome do cliente é obrigatório!");
        }
        if (cliente.getTelefone() == null || cliente.getTelefone().trim().isEmpty()) {
            throw new IllegalArgumentException("Erro: Telefone do cliente é obrigatório!");
        }
        if (cliente.getEmail() == null || !cliente.getEmail().contains("@")) {
            throw new IllegalArgumentException("Erro: E-mail em formato inválido!");
        }
        if (cliente.getClassificao() == null || cliente.getClassificao().trim().isEmpty()) {
            throw new IllegalArgumentException("Erro: Classificação é obrigatória!");
        }
        Sessao.exigirLogin();
        repositorio.inserir(cliente);
        GerenciadorLog.registrar("Cadastro do cliente '" + cliente.getNome() + "'");
    }

    // READ (Listar Todos)
    public List<Cliente> listarTodos() {
        return repositorio.listarTodos();
    }

    public Optional<Cliente> buscarPorId(int id) {
        return repositorio.buscarPorId(id);
    }

    // UPDATE
    public boolean atualizar(int id, String novoNome, String novoTelefone, String novoEmail, String novaClassificacao) {
        Sessao.exigirLogin();
        Optional<Cliente> opt = repositorio.buscarPorId(id);
        if (opt.isEmpty()) return false;
        Cliente c = opt.get();
        if (novoNome != null && !novoNome.trim().isEmpty()) c.setNome(novoNome);
        if (novoTelefone != null && !novoTelefone.trim().isEmpty()) c.setTelefone(novoTelefone);
        if (novoEmail != null && !novoEmail.trim().isEmpty()) {
            if (!novoEmail.contains("@")) throw new IllegalArgumentException("Erro: E-mail em formato inválido!");
            c.setEmail(novoEmail);
        }
        if (novaClassificacao != null && !novaClassificacao.trim().isEmpty()) c.setClassificacao(novaClassificacao);
        boolean ok = repositorio.atualizar(c);
        if (ok) GerenciadorLog.registrar("Alteração do cliente #" + id);
        return ok;
    }

    // DELETE
    public boolean remover(int id) {
        Sessao.exigirAdministrador();
        boolean ok = repositorio.remover(id);
        if (ok) GerenciadorLog.registrar("Remoção do cliente #" + id);
        return ok;
    }
}
