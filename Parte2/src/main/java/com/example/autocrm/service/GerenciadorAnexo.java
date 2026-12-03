package com.example.autocrm.service;

import com.example.autocrm.model.Anexo;
import com.example.autocrm.repository.AnexoRepository;
import com.example.autocrm.repository.ArquivoRepository;
import java.io.File;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class GerenciadorAnexo {
    private static final long TAMANHO_MAXIMO = 10L * 1024 * 1024;
    private static final Set<String> EXTENSOES = Set.of("pdf", "doc", "docx", "xls", "xlsx", "txt", "jpg", "jpeg", "png");

    private final AnexoRepository repositorio = new AnexoRepository();
    private final ArquivoRepository arquivos = new ArquivoRepository();

    public void anexar(File arquivo, Integer clienteId, Integer oportunidadeId) {
        Sessao.exigirLogin();
        if ((clienteId == null) == (oportunidadeId == null)) {
            throw new IllegalArgumentException("Erro: o anexo deve pertencer a um cliente ou a uma oportunidade!");
        }
        if (arquivo == null || !arquivo.isFile()) throw new IllegalArgumentException("Erro: arquivo inválido!");
        String nome = arquivo.getName();
        int ponto = nome.lastIndexOf('.');
        String extensao = ponto < 0 ? "" : nome.substring(ponto + 1).toLowerCase();
        if (!EXTENSOES.contains(extensao)) {
            throw new IllegalArgumentException("Erro: tipo não permitido! Use: " + String.join(", ", EXTENSOES) + ".");
        }
        if (arquivo.length() > TAMANHO_MAXIMO) {
            throw new IllegalArgumentException("Erro: o arquivo deve ter no máximo 10 MB!");
        }
        String nomeGuardado = System.currentTimeMillis() + "_" + nome.replaceAll("[^A-Za-z0-9._-]", "_");
        String caminho = arquivos.guardar(arquivo, "anexos", nomeGuardado);
        repositorio.inserir(nome, caminho, arquivo.length(), clienteId, oportunidadeId);
        GerenciadorLog.registrar("Upload de anexo '" + nome + "' em "
                + (clienteId != null ? "cliente #" + clienteId : "oportunidade #" + oportunidadeId));
    }

    public List<Anexo> listarPorCliente(int clienteId) {
        return repositorio.listarPorCliente(clienteId);
    }

    public List<Anexo> listarPorOportunidade(int oportunidadeId) {
        return repositorio.listarPorOportunidade(oportunidadeId);
    }

    public void baixar(int anexoId, File destino) {
        Sessao.exigirLogin();
        Anexo a = repositorio.buscarPorId(anexoId).orElseThrow(() -> new IllegalArgumentException("Erro: anexo não encontrado!"));
        arquivos.exportar(a.getCaminho(), destino);
        GerenciadorLog.registrar("Download do anexo '" + a.getNomeOriginal() + "'");
    }

    public void remover(int anexoId) {
        Sessao.exigirLogin();
        Optional<Anexo> opt = repositorio.buscarPorId(anexoId);
        if (opt.isEmpty()) return;
        repositorio.remover(anexoId);
        arquivos.apagar(opt.get().getCaminho());
        GerenciadorLog.registrar("Remoção do anexo '" + opt.get().getNomeOriginal() + "'");
    }
}
