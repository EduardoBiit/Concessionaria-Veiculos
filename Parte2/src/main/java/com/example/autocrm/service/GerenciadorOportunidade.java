package com.example.autocrm.service;

import com.example.autocrm.model.Oportunidade;
import com.example.autocrm.model.StatusOportunidade;
import com.example.autocrm.repository.OportunidadeRepository;
import java.util.List;
import java.util.Optional;

public class GerenciadorOportunidade {
    private final OportunidadeRepository repositorio = new OportunidadeRepository();

    public void cadastrar(Oportunidade o) {
        if (o.getClienteId() <= 0) {
            throw new IllegalArgumentException("Erro: ID do cliente é obrigatório e deve ser válido!");
        }
        if (o.getVeiculo() == null || o.getVeiculo().trim().isEmpty()) {
            throw new IllegalArgumentException("Erro: Veículo da oportunidade é obrigatório!");
        }
        if (o.getTipo() == null || o.getTipo().trim().isEmpty()) {
            throw new IllegalArgumentException("Erro: Tipo da oportunidade é obrigatório!");
        }
        if (o.getValorEstimado() <= 0) {
            throw new IllegalArgumentException("Erro: Valor estimado deve ser maior que zero!");
        }
        if (o.getDataPrevista() == null || o.getDataPrevista().trim().isEmpty()) {
            throw new IllegalArgumentException("Erro: Data prevista é obrigatória!");
        }
        Sessao.exigirLogin();
        repositorio.inserir(o);
        GerenciadorLog.registrar("Cadastro de oportunidade do cliente #" + o.getClienteId());
    }

    public List<Oportunidade> listarTodos() {
        return repositorio.listarTodos();
    }

    public Optional<Oportunidade> buscarPorId(int id) {
        return repositorio.buscarPorId(id);
    }

    // UPDATE (dados da oportunidade, o status muda só via alterarStatus respeitando o funil)
    public boolean atualizar(int id, String novoVeiculo, String novoTipo, Integer novoValor, String novaData) {
        Sessao.exigirLogin();
        Optional<Oportunidade> opt = repositorio.buscarPorId(id);
        if (opt.isEmpty()) return false;
        Oportunidade o = opt.get();
        if (novoVeiculo != null && !novoVeiculo.trim().isEmpty()) o.setVeiculo(novoVeiculo);
        if (novoTipo != null && !novoTipo.trim().isEmpty()) o.setTipo(novoTipo);
        if (novoValor != null && novoValor > 0) o.setValorEstimado(novoValor);
        if (novaData != null && !novaData.trim().isEmpty()) o.setDataPrevista(novaData);
        boolean ok = repositorio.atualizar(o);
        if (ok) GerenciadorLog.registrar("Alteração da oportunidade #" + id);
        return ok;
    }

    // UPDATE específico para o status, respeitando a regra de transição já existente em Oportunidade
    public boolean alterarStatus(int id, StatusOportunidade.Status novoStatus) {
        Sessao.exigirLogin();
        Optional<Oportunidade> opt = repositorio.buscarPorId(id);
        if (opt.isEmpty()) return false;
        Oportunidade o = opt.get();
        StatusOportunidade.Status antes = o.getStatus();
        o.alterarStatus(novoStatus);
        if (o.getStatus() != antes) {
            repositorio.atualizarStatus(id, o.getStatus());
            GerenciadorLog.registrar("Oportunidade #" + id + ": status " + antes + " -> " + o.getStatus());
        }
        return true;
    }

    public boolean remover(int id) {
        Sessao.exigirAdministrador();
        boolean ok = repositorio.remover(id);
        if (ok) GerenciadorLog.registrar("Remoção da oportunidade #" + id);
        return ok;
    }
}
