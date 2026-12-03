package com.example.autocrm.ui;

import com.example.autocrm.model.Cliente;
import com.example.autocrm.service.GerenciadorCliente;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.function.Function;

public class ClientesView extends VBox {

    private final GerenciadorCliente servico;

    private final TableView<Cliente> tabela = new TableView<>();
    private final TextField campoNome = new TextField();
    private final TextField campoTelefone = new TextField();
    private final TextField campoEmail = new TextField();
    private final ComboBox<String> campoClassificacao = new ComboBox<>();
    private final Label mensagem = new Label();

    private int proximoId = 1;

    public ClientesView(GerenciadorCliente servico) {
        this.servico = servico;
        setPadding(new Insets(15));
        setSpacing(12);

        campoClassificacao.setItems(FXCollections.observableArrayList("Frio", "Morno", "Quente"));
        campoClassificacao.setValue("Frio");

        Button botaoCadastrar = new Button("Cadastrar");
        botaoCadastrar.setOnAction(e -> cadastrar());
        Button botaoAtualizar = new Button("Atualizar selecionado");
        botaoAtualizar.setOnAction(e -> atualizar());
        Button botaoRemover = new Button("Remover selecionado");
        botaoRemover.setOnAction(e -> remover());
        Button botaoArquivos = new Button("Foto e anexos");
        botaoArquivos.setOnAction(e -> abrirArquivos());
        Button botaoLimpar = new Button("Limpar");
        botaoLimpar.setOnAction(e -> limparFormulario());

        HBox formulario = new HBox(10,
                UiUtil.campo("Nome", campoNome),
                UiUtil.campo("Telefone", campoTelefone),
                UiUtil.campo("E-mail", campoEmail),
                UiUtil.campo("Classificação do lead", campoClassificacao));
        formulario.setAlignment(Pos.BOTTOM_LEFT);

        HBox botoes = new HBox(10, botaoCadastrar, botaoAtualizar, botaoRemover, botaoArquivos, botaoLimpar);

        montarTabela();
        tabela.getSelectionModel().selectedItemProperty().addListener((obs, antigo, novo) -> {
            if (novo != null) {
                preencherFormulario(novo);
            }
        });

        getChildren().addAll(new Label("Clientes / Leads"), formulario, botoes, mensagem, tabela);
        VBox.setVgrow(tabela, Priority.ALWAYS);
        atualizarTabela();
    }

    private void montarTabela() {
        tabela.getColumns().add(coluna("ID", 60, c -> String.valueOf(c.getId())));
        tabela.getColumns().add(coluna("Nome", 220, Cliente::getNome));
        tabela.getColumns().add(coluna("Telefone", 150, Cliente::getTelefone));
        tabela.getColumns().add(coluna("E-mail", 230, Cliente::getEmail));
        tabela.getColumns().add(coluna("Classificação", 130, Cliente::getClassificao));
    }

    private TableColumn<Cliente, String> coluna(String titulo, double largura, Function<Cliente, String> valor) {
        TableColumn<Cliente, String> coluna = new TableColumn<>(titulo);
        coluna.setPrefWidth(largura);
        coluna.setCellValueFactory(dado -> new SimpleStringProperty(valor.apply(dado.getValue())));
        return coluna;
    }

    private void cadastrar() {
        try {
            Cliente cliente = new Cliente(proximoId, campoNome.getText(), campoTelefone.getText(),
                    campoEmail.getText(), campoClassificacao.getValue());
            servico.cadastrar(cliente);
            proximoId++;
            limparFormulario();
            atualizarTabela();
            UiUtil.sucesso(mensagem, "Cliente cadastrado com sucesso.");
        } catch (RuntimeException e) {
            UiUtil.falha(mensagem, e.getMessage());
            UiUtil.erro("Não foi possível cadastrar", e.getMessage());
        }
    }

    private void atualizar() {
        Cliente selecionado = tabela.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            UiUtil.falha(mensagem, "Selecione um cliente na tabela para atualizar.");
            return;
        }
        servico.atualizar(selecionado.getId(), campoNome.getText(), campoTelefone.getText(),
                campoEmail.getText(), campoClassificacao.getValue());
        atualizarTabela();
        UiUtil.sucesso(mensagem, "Cliente #" + selecionado.getId() + " atualizado.");
    }

    private void remover() {
        Cliente selecionado = tabela.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            UiUtil.falha(mensagem, "Selecione um cliente na tabela para remover.");
            return;
        }
        if (UiUtil.confirmar("Remover o cliente " + selecionado.getNome() + "?")) {
            servico.remover(selecionado.getId());
            limparFormulario();
            atualizarTabela();
            UiUtil.sucesso(mensagem, "Cliente removido.");
        }
    }

    private void atualizarTabela() {
        tabela.setItems(FXCollections.observableArrayList(servico.listarTodos()));
    }

    private void abrirArquivos() {
        Cliente selecionado = tabela.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            UiUtil.falha(mensagem, "Selecione um cliente na tabela para ver foto e anexos.");
            return;
        }
        new ClienteArquivosDialog(selecionado).show();
    }

    private void preencherFormulario(Cliente c) {
        campoNome.setText(c.getNome());
        campoTelefone.setText(c.getTelefone());
        campoEmail.setText(c.getEmail());
        campoClassificacao.setValue(c.getClassificao());
    }

    private void limparFormulario() {
        campoNome.clear();
        campoTelefone.clear();
        campoEmail.clear();
        campoClassificacao.setValue("Frio");
        tabela.getSelectionModel().clearSelection();
    }
}
