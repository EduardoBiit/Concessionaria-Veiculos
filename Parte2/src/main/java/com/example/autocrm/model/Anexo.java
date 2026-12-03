package com.example.autocrm.model;

public class Anexo {
    private final int id;
    private final String nomeOriginal;
    private final String caminho;
    private final long tamanhoBytes;
    private final String dataUpload;
    private final Integer clienteId;
    private final Integer oportunidadeId;

    public Anexo(int id, String nomeOriginal, String caminho, long tamanhoBytes, String dataUpload,
                 Integer clienteId, Integer oportunidadeId) {
        this.id = id;
        this.nomeOriginal = nomeOriginal;
        this.caminho = caminho;
        this.tamanhoBytes = tamanhoBytes;
        this.dataUpload = dataUpload;
        this.clienteId = clienteId;
        this.oportunidadeId = oportunidadeId;
    }

    public int getId() { return id; }
    public String getNomeOriginal() { return nomeOriginal; }
    public String getCaminho() { return caminho; }
    public long getTamanhoBytes() { return tamanhoBytes; }
    public String getDataUpload() { return dataUpload; }
    public Integer getClienteId() { return clienteId; }
    public Integer getOportunidadeId() { return oportunidadeId; }
}
