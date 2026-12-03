package com.example.autocrm.service;

import com.example.autocrm.model.veiculo;
import com.example.autocrm.repository.VeiculoRepository;
import java.util.List;
import java.util.Optional;

public class GerenciadorVeiculo {
    private final VeiculoRepository repositorio = new VeiculoRepository();

    public void cadastrar(veiculo v) {
        if (v.getModelo() == null || v.getModelo().trim().isEmpty()) {
            throw new IllegalArgumentException("Erro: Modelo do veículo é obrigatório!");
        }
        if (v.getMarca() == null || v.getMarca().trim().isEmpty()) {
            throw new IllegalArgumentException("Erro: Marca do veículo é obrigatória!");
        }
        if (v.getAno() < 1900 || v.getAno() > 2100) {
            throw new IllegalArgumentException("Erro: Ano do veículo é inválido!");
        }
        if (v.getPreco() <= 0) {
            throw new IllegalArgumentException("Erro: Preço do veículo deve ser maior que zero!");
        }
        Sessao.exigirLogin();
        repositorio.inserir(v);
        GerenciadorLog.registrar("Cadastro do veículo '" + v.getModelo() + "'");
    }

    public List<veiculo> listarTodos() {
        return repositorio.listarTodos();
    }

    public Optional<veiculo> buscarPorId(int id) {
        return repositorio.buscarPorId(id);
    }

    public boolean atualizar(int id, String novoModelo, Integer novoAno, String novaMarca, String novaCor, Integer novoPreco) {
        Sessao.exigirLogin();
        Optional<veiculo> opt = repositorio.buscarPorId(id);
        if (opt.isEmpty()) return false;
        veiculo v = opt.get();
        if (novoModelo != null && !novoModelo.trim().isEmpty()) v.setModelo(novoModelo);
        if (novoAno != null && novoAno >= 1900 && novoAno <= 2100) v.setAno(novoAno);
        if (novaMarca != null && !novaMarca.trim().isEmpty()) v.setMarca(novaMarca);
        if (novaCor != null && !novaCor.trim().isEmpty()) v.setCor(novaCor);
        if (novoPreco != null && novoPreco > 0) v.setPreco(novoPreco);
        boolean ok = repositorio.atualizar(v);
        if (ok) GerenciadorLog.registrar("Alteração do veículo #" + id);
        return ok;
    }

    public boolean remover(int id) {
        Sessao.exigirAdministrador();
        boolean ok = repositorio.remover(id);
        if (ok) GerenciadorLog.registrar("Remoção do veículo #" + id);
        return ok;
    }
}
