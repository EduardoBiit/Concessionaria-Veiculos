package com.example.autocrm.service;

import com.example.autocrm.repository.ArquivoRepository;
import com.example.autocrm.repository.ClienteRepository;
import java.io.File;
import java.util.Optional;

public class GerenciadorFoto {
    private static final long TAMANHO_MAXIMO = 2L * 1024 * 1024;
    private final ClienteRepository clientes = new ClienteRepository();
    private final ArquivoRepository arquivos = new ArquivoRepository();

    public void definirFoto(int clienteId, File arquivo) {
        Sessao.exigirLogin();
        if (arquivo == null || !arquivo.isFile()) throw new IllegalArgumentException("Erro: arquivo inválido!");
        String nome = arquivo.getName().toLowerCase();
        if (!(nome.endsWith(".jpg") || nome.endsWith(".jpeg") || nome.endsWith(".png"))) {
            throw new IllegalArgumentException("Erro: a foto deve ser JPG ou PNG!");
        }
        if (arquivo.length() > TAMANHO_MAXIMO) {
            throw new IllegalArgumentException("Erro: a foto deve ter no máximo 2 MB!");
        }
        if (clientes.buscarPorId(clienteId).isEmpty()) throw new IllegalArgumentException("Erro: cliente não encontrado!");

        String extensao = nome.substring(nome.lastIndexOf('.'));
        Optional<String> antiga = clientes.buscarFoto(clienteId);
        String caminho = arquivos.guardar(arquivo, "fotos", "cliente_" + clienteId + "_" + System.currentTimeMillis() + extensao);
        clientes.atualizarFoto(clienteId, caminho);
        antiga.ifPresent(arquivos::apagar);
        GerenciadorLog.registrar("Upload de foto do cliente #" + clienteId);
    }

    public Optional<String> obterFoto(int clienteId) {
        return clientes.buscarFoto(clienteId);
    }

    public void removerFoto(int clienteId) {
        Sessao.exigirLogin();
        Optional<String> atual = clientes.buscarFoto(clienteId);
        if (atual.isPresent()) {
            clientes.atualizarFoto(clienteId, null);
            arquivos.apagar(atual.get());
            GerenciadorLog.registrar("Remoção da foto do cliente #" + clienteId);
        }
    }
}
