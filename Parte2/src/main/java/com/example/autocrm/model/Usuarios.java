package com.example.autocrm.model;
public abstract class Usuarios {
    /*Classe abstrata para servir de herança para as classes Administrador e Vendedor */
    private int id;
    private String name;
    private String login;

    public Usuarios(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public Usuarios(int id, String name, String login) {
        this(id, name);
        this.login = login;
    }

    public String getLogin() {
        return login;
    }

    public abstract String getPerfil();
    /* Classe criada com intenção de polimorfismo nas classes que tem como herança a classe Usuarios. */
    public abstract void VisualizarOportunidade();

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    /* Setter (adicionado para permitir o UPDATE do CRUD) */
    public void setName(String name) {
        this.name = name;
    }
}
