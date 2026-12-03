package com.example.autocrm.ui;

import com.example.autocrm.model.Anexo;
import com.example.autocrm.service.GerenciadorAnexo;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.util.List;

public class AnexosPane extends VBox {
    private final GerenciadorAnexo servico = new GerenciadorAnexo();
    private final Integer clienteId;
    private final Integer oportunidadeId;
    private final ListView<Anexo> lista = new ListView<>();
    private final Label mensagem = new Label();

    public AnexosPane(Integer clienteId, Integer oportunidadeId) {
        this.clienteId = clienteId;
        this.oportunidadeId = oportunidadeId;
        setSpacing(8);
        setPadding(new Insets(10));

        lista.setCellFactory(v -> new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(Anexo a, boolean vazio) {
                super.updateItem(a, vazio);
                setText(vazio || a == null ? null
                        : a.getNomeOriginal() + "  (" + (a.getTamanhoBytes() / 1024) + " KB, " + a.getDataUpload() + ")");
            }
        });

        Button enviar = new Button("Enviar arquivo...");
        enviar.setOnAction(e -> enviar());
        Button baixar = new Button("Baixar");
        baixar.setOnAction(e -> baixar());
        Button remover = new Button("Remover");
        remover.setOnAction(e -> remover());

        getChildren().addAll(new Label("Anexos"), lista, new HBox(8, enviar, baixar, remover), mensagem);
        recarregar();
    }

    private void recarregar() {
        List<Anexo> anexos = clienteId != null ? servico.listarPorCliente(clienteId) : servico.listarPorOportunidade(oportunidadeId);
        lista.setItems(FXCollections.observableArrayList(anexos));
    }

    private void enviar() {
        File arquivo = new FileChooser().showOpenDialog(getScene().getWindow());
        if (arquivo == null) return;
        try {
            servico.anexar(arquivo, clienteId, oportunidadeId);
            recarregar();
            UiUtil.sucesso(mensagem, "Arquivo enviado.");
        } catch (RuntimeException e) {
            UiUtil.falha(mensagem, e.getMessage());
        }
    }

    private void baixar() {
        Anexo escolhido = lista.getSelectionModel().getSelectedItem();
        if (escolhido == null) {
            UiUtil.falha(mensagem, "Selecione um anexo para baixar.");
            return;
        }
        FileChooser escolha = new FileChooser();
        escolha.setInitialFileName(escolhido.getNomeOriginal());
        File destino = escolha.showSaveDialog(getScene().getWindow());
        if (destino == null) return;
        try {
            servico.baixar(escolhido.getId(), destino);
            UiUtil.sucesso(mensagem, "Arquivo salvo em " + destino.getName() + ".");
        } catch (RuntimeException e) {
            UiUtil.falha(mensagem, e.getMessage());
        }
    }

    private void remover() {
        Anexo escolhido = lista.getSelectionModel().getSelectedItem();
        if (escolhido == null) {
            UiUtil.falha(mensagem, "Selecione um anexo para remover.");
            return;
        }
        if (UiUtil.confirmar("Remover o anexo " + escolhido.getNomeOriginal() + "?")) {
            try {
                servico.remover(escolhido.getId());
                recarregar();
                UiUtil.sucesso(mensagem, "Anexo removido.");
            } catch (RuntimeException e) {
                UiUtil.falha(mensagem, e.getMessage());
            }
        }
    }

    public static void abrirJanela(String titulo, Integer clienteId, Integer oportunidadeId) {
        Stage janela = new Stage();
        janela.setTitle(titulo);
        janela.setScene(new Scene(new AnexosPane(clienteId, oportunidadeId), 520, 380));
        janela.show();
    }
}
