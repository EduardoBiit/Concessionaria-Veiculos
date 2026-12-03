package com.example.autocrm.ui;

import com.example.autocrm.model.veiculo;
import com.example.autocrm.service.GerenciadorVeiculo;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.function.Function;

public class VeiculosView extends VBox {

    private final GerenciadorVeiculo servico;

    private final TableView<veiculo> tabela = new TableView<>();
    private final TextField campoModelo = new TextField();
    private final TextField campoMarca = new TextField();
    private final TextField campoAno = new TextField();
    private final TextField campoCor = new TextField();
    private final TextField campoPreco = new TextField();
    private final Label mensagem = new Label();

    private int proximoId = 1;

    public VeiculosView(GerenciadorVeiculo servico) {
        this.servico = servico;
        setPadding(new Insets(15));
        setSpacing(12);

        Button botaoCadastrar = new Button("Cadastrar");
        botaoCadastrar.setOnAction(e -> cadastrar());
        Button botaoAtualizar = new Button("Atualizar selecionado");
        botaoAtualizar.setOnAction(e -> atualizar());
        Button botaoRemover = new Button("Remover selecionado");
        botaoRemover.setOnAction(e -> remover());
        Button botaoLimpar = new Button("Limpar");
        botaoLimpar.setOnAction(e -> limparFormulario());

        HBox formulario = new HBox(10,
                UiUtil.campo("Modelo", campoModelo),
                UiUtil.campo("Marca", campoMarca),
                UiUtil.campo("Ano", campoAno),
                UiUtil.campo("Cor", campoCor),
                UiUtil.campo("Preço (R$)", campoPreco));
        formulario.setAlignment(Pos.BOTTOM_LEFT);

        HBox botoes = new HBox(10, botaoCadastrar, botaoAtualizar, botaoRemover, botaoLimpar);

        montarTabela();
        tabela.getSelectionModel().selectedItemProperty().addListener((obs, antigo, novo) -> {
            if (novo != null) {
                preencherFormulario(novo);
            }
        });

        getChildren().addAll(new Label("Veículos"), formulario, botoes, mensagem, tabela);
        VBox.setVgrow(tabela, Priority.ALWAYS);
        atualizarTabela();
    }

    private void montarTabela() {
        tabela.getColumns().add(coluna("ID", 60, v -> String.valueOf(v.getId())));
        tabela.getColumns().add(coluna("Modelo", 180, veiculo::getModelo));
        tabela.getColumns().add(coluna("Marca", 160, veiculo::getMarca));
        tabela.getColumns().add(coluna("Ano", 80, v -> String.valueOf(v.getAno())));
        tabela.getColumns().add(coluna("Cor", 120, veiculo::getCor));
        tabela.getColumns().add(coluna("Preço (R$)", 120, v -> String.valueOf(v.getPreco())));
    }

    private TableColumn<veiculo, String> coluna(String titulo, double largura, Function<veiculo, String> valor) {
        TableColumn<veiculo, String> coluna = new TableColumn<>(titulo);
        coluna.setPrefWidth(largura);
        coluna.setCellValueFactory(dado -> new SimpleStringProperty(valor.apply(dado.getValue())));
        return coluna;
    }

    private void cadastrar() {
        try {
            int ano = UiUtil.lerInteiro(campoAno.getText(), "Ano");
            int preco = UiUtil.lerInteiro(campoPreco.getText(), "Preço");
            veiculo novo = new veiculo(proximoId, campoModelo.getText(), ano,
                    campoMarca.getText(), campoCor.getText(), preco);
            servico.cadastrar(novo);
            proximoId++;
            limparFormulario();
            atualizarTabela();
            UiUtil.sucesso(mensagem, "Veículo cadastrado com sucesso.");
        } catch (RuntimeException e) {
            UiUtil.falha(mensagem, e.getMessage());
            UiUtil.erro("Não foi possível cadastrar", e.getMessage());
        }
    }

    private void atualizar() {
        veiculo selecionado = tabela.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            UiUtil.falha(mensagem, "Selecione um veículo na tabela para atualizar.");
            return;
        }
        try {
            int ano = UiUtil.lerInteiro(campoAno.getText(), "Ano");
            int preco = UiUtil.lerInteiro(campoPreco.getText(), "Preço");
            servico.atualizar(selecionado.getId(), campoModelo.getText(), ano,
                    campoMarca.getText(), campoCor.getText(), preco);
            atualizarTabela();
            UiUtil.sucesso(mensagem, "Veículo #" + selecionado.getId() + " atualizado.");
        } catch (RuntimeException e) {
            UiUtil.falha(mensagem, e.getMessage());
        }
    }

    private void remover() {
        veiculo selecionado = tabela.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            UiUtil.falha(mensagem, "Selecione um veículo na tabela para remover.");
            return;
        }
        if (UiUtil.confirmar("Remover o veículo " + selecionado.getModelo() + "?")) {
            servico.remover(selecionado.getId());
            limparFormulario();
            atualizarTabela();
            UiUtil.sucesso(mensagem, "Veículo removido.");
        }
    }

    private void atualizarTabela() {
        tabela.setItems(FXCollections.observableArrayList(servico.listarTodos()));
    }

    private void preencherFormulario(veiculo v) {
        campoModelo.setText(v.getModelo());
        campoMarca.setText(v.getMarca());
        campoAno.setText(String.valueOf(v.getAno()));
        campoCor.setText(v.getCor());
        campoPreco.setText(String.valueOf(v.getPreco()));
    }

    private void limparFormulario() {
        campoModelo.clear();
        campoMarca.clear();
        campoAno.clear();
        campoCor.clear();
        campoPreco.clear();
        tabela.getSelectionModel().clearSelection();
    }
}
