package com.example.autocrm.model;
public class Vendedor extends Usuarios{
    public Vendedor(int id, String name) {
        super(id, name);
    }

    public Vendedor(int id, String name, String login) {
        super(id, name, login);
    }

    @Override
    public String getPerfil() {
        return "VENDEDOR";
    }

    @Override
    public void VisualizarOportunidade() {
        System.out.println("Vendedor está visualizando suas oportunidades.");
    }
    /*  Funcionalidade prevista para a parte 2, pois não é um requisito obrigatório para a primeira parte, vamos
     * vamos implementar novas funções para usuarios que são Vendedores */
}
