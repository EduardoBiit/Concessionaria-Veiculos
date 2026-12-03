package com.example.autocrm.ui;

import com.example.autocrm.model.Usuarios;
import com.example.autocrm.service.GerenciadorCliente;
import com.example.autocrm.service.GerenciadorOportunidade;
import com.example.autocrm.service.GerenciadorUsuarios;
import com.example.autocrm.service.GerenciadorVeiculo;
import com.example.autocrm.service.Sessao;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class AutoCrmApp extends Application {

    private final GerenciadorUsuarios usuarios = new GerenciadorUsuarios();
    private final GerenciadorCliente clientes = new GerenciadorCliente();
    private final GerenciadorVeiculo veiculos = new GerenciadorVeiculo();
    private final GerenciadorOportunidade oportunidades = new GerenciadorOportunidade();

    @Override
    public void start(Stage palco) {

        Thread.setDefaultUncaughtExceptionHandler((thread, erro) ->
                Platform.runLater(() -> UiUtil.erro("Não foi possível concluir", String.valueOf(erro.getMessage()))));
        palco.setTitle("AutoCRM - Concessionária de Veículos");
        mostrarLogin(palco);
        palco.show();
    }

    private void mostrarLogin(Stage palco) {
        StackPane centro = new StackPane(new LoginView(usuarios, () -> mostrarPrincipal(palco)));
        palco.setScene(new Scene(centro, 520, 420));
    }

    private void mostrarPrincipal(Stage palco) {
        ClientesView telaClientes = new ClientesView(clientes);
        VeiculosView telaVeiculos = new VeiculosView(veiculos);
        OportunidadesView telaFunil = new OportunidadesView(oportunidades, clientes, veiculos);

        TabPane abas = new TabPane(
                criarAba("Clientes", telaClientes),
                criarAba("Veículos", telaVeiculos),
                criarAba("Funil de Vendas", telaFunil));

        if (Sessao.isAdministrador()) {
            abas.getTabs().add(criarAba("Usuários", new UsuariosView(usuarios)));
        }
        abas.getSelectionModel().selectedItemProperty().addListener((obs, antiga, nova) -> telaFunil.atualizar());

        Usuarios logado = Sessao.getUsuarioLogado();
        Label quem = new Label("Usuário: " + logado.getName() + " (" + logado.getPerfil() + ")");
        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);
        Button sair = new Button("Sair");
        sair.setOnAction(e -> {
            usuarios.logout();
            mostrarLogin(palco);
        });
        HBox barra = new HBox(10, quem, espaco, sair);
        barra.setAlignment(Pos.CENTER_LEFT);
        barra.setPadding(new Insets(8, 12, 8, 12));

        BorderPane raiz = new BorderPane();
        raiz.setTop(barra);
        raiz.setCenter(abas);
        palco.setScene(new Scene(raiz, 1150, 700));
    }

    private Tab criarAba(String titulo, Node conteudo) {
        Tab aba = new Tab(titulo, conteudo);
        aba.setClosable(false);
        return aba;
    }
}
