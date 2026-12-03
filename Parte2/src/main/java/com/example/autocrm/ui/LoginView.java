package com.example.autocrm.ui;

import com.example.autocrm.service.GerenciadorUsuarios;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class LoginView extends VBox {
    private final GerenciadorUsuarios servico;
    private final Runnable aoEntrar;

    private final TextField campoNome = new TextField();
    private final TextField campoLogin = new TextField();
    private final PasswordField campoSenha = new PasswordField();
    private final Label mensagem = new Label();

    public LoginView(GerenciadorUsuarios servico, Runnable aoEntrar) {
        this.servico = servico;
        this.aoEntrar = aoEntrar;
        setSpacing(10);
        setPadding(new Insets(30));
        setAlignment(Pos.CENTER);
        setMaxWidth(340);

        boolean primeiroAcesso = !servico.existeUsuario();
        Label titulo = new Label(primeiroAcesso ? "Primeiro acesso: crie o administrador" : "AutoCRM - Entrar");
        titulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Button botao = new Button(primeiroAcesso ? "Criar administrador e entrar" : "Entrar");
        botao.setDefaultButton(true);
        botao.setOnAction(e -> acionar(primeiroAcesso));

        getChildren().add(titulo);
        if (primeiroAcesso) getChildren().add(UiUtil.campo("Nome", campoNome));
        getChildren().addAll(UiUtil.campo("Login", campoLogin), UiUtil.campo("Senha", campoSenha), botao, mensagem);
    }

    private void acionar(boolean primeiroAcesso) {
        try {
            if (primeiroAcesso) {
                servico.cadastrarPrimeiroAdministrador(campoNome.getText(), campoLogin.getText(), campoSenha.getText());
            }
            servico.autenticar(campoLogin.getText(), campoSenha.getText());
            aoEntrar.run();
        } catch (RuntimeException e) {
            UiUtil.falha(mensagem, e.getMessage());
        }
    }
}
