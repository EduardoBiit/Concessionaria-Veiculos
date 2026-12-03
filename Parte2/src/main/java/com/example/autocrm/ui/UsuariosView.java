package com.example.autocrm.ui;

import com.example.autocrm.model.Usuarios;
import com.example.autocrm.service.GerenciadorUsuarios;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.function.Function;

public class UsuariosView extends VBox {
    private final GerenciadorUsuarios servico;
    private final TableView<Usuarios> tabela = new TableView<>();
    private final TextField campoNome = new TextField();
    private final TextField campoLogin = new TextField();
    private final PasswordField campoSenha = new PasswordField();
    private final ComboBox<String> campoPerfil = new ComboBox<>(FXCollections.observableArrayList("VENDEDOR", "ADMINISTRADOR"));
    private final Label mensagem = new Label();

    public UsuariosView(GerenciadorUsuarios servico) {
        this.servico = servico;
        setPadding(new Insets(15));
        setSpacing(12);
        campoPerfil.setValue("VENDEDOR");

        Button cadastrar = new Button("Cadastrar usuário");
        cadastrar.setOnAction(e -> cadastrar());
        Button remover = new Button("Remover selecionado");
        remover.setOnAction(e -> remover());

        HBox formulario = new HBox(10, UiUtil.campo("Nome", campoNome), UiUtil.campo("Login", campoLogin),
                UiUtil.campo("Senha (mín. 6)", campoSenha), UiUtil.campo("Perfil", campoPerfil));
        formulario.setAlignment(Pos.BOTTOM_LEFT);

        tabela.getColumns().add(coluna("ID", 60, u -> String.valueOf(u.getId())));
        tabela.getColumns().add(coluna("Nome", 220, Usuarios::getName));
        tabela.getColumns().add(coluna("Login", 160, Usuarios::getLogin));
        tabela.getColumns().add(coluna("Perfil", 140, Usuarios::getPerfil));

        getChildren().addAll(new Label("Usuários do sistema"), formulario, new HBox(10, cadastrar, remover), mensagem, tabela);
        VBox.setVgrow(tabela, Priority.ALWAYS);
        atualizar();
    }

    private TableColumn<Usuarios, String> coluna(String titulo, double largura, Function<Usuarios, String> valor) {
        TableColumn<Usuarios, String> c = new TableColumn<>(titulo);
        c.setPrefWidth(largura);
        c.setCellValueFactory(d -> new SimpleStringProperty(valor.apply(d.getValue())));
        return c;
    }

    private void cadastrar() {
        try {
            servico.cadastrar(campoNome.getText(), campoLogin.getText(), campoSenha.getText(), campoPerfil.getValue());
            campoNome.clear(); campoLogin.clear(); campoSenha.clear();
            atualizar();
            UiUtil.sucesso(mensagem, "Usuário cadastrado.");
        } catch (RuntimeException e) {
            UiUtil.falha(mensagem, e.getMessage());
        }
    }

    private void remover() {
        Usuarios escolhido = tabela.getSelectionModel().getSelectedItem();
        if (escolhido == null) {
            UiUtil.falha(mensagem, "Selecione um usuário.");
            return;
        }
        try {
            if (UiUtil.confirmar("Remover o usuário " + escolhido.getLogin() + "?")) {
                servico.remover(escolhido.getId());
                atualizar();
                UiUtil.sucesso(mensagem, "Usuário removido.");
            }
        } catch (RuntimeException e) {
            UiUtil.falha(mensagem, e.getMessage());
        }
    }

    private void atualizar() {
        tabela.setItems(FXCollections.observableArrayList(servico.listarTodos()));
    }
}
