package com.example.autocrm.ui;

import com.example.autocrm.model.Cliente;
import com.example.autocrm.service.GerenciadorFoto;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.util.Optional;

public class ClienteArquivosDialog extends Stage {
    private final GerenciadorFoto fotos = new GerenciadorFoto();
    private final Cliente cliente;
    private final ImageView imagem = new ImageView();
    private final Label mensagem = new Label();

    public ClienteArquivosDialog(Cliente cliente) {
        this.cliente = cliente;
        setTitle("Foto e anexos - " + cliente.getNome());

        imagem.setFitWidth(160);
        imagem.setFitHeight(160);
        imagem.setPreserveRatio(true);

        Button enviar = new Button("Escolher foto...");
        enviar.setOnAction(e -> escolherFoto());
        Button remover = new Button("Remover foto");
        remover.setOnAction(e -> removerFoto());

        VBox secaoFoto = new VBox(8, new Label("Foto (JPG ou PNG, até 2 MB)"), imagem, new HBox(8, enviar, remover), mensagem);
        secaoFoto.setPadding(new Insets(10));

        HBox raiz = new HBox(10, secaoFoto, new AnexosPane(cliente.getId(), null));
        setScene(new Scene(raiz, 780, 400));
        mostrarFoto();
    }

    private void mostrarFoto() {
        Optional<String> caminho = fotos.obterFoto(cliente.getId());
        File arquivo = caminho.map(File::new).orElse(null);
        imagem.setImage(arquivo != null && arquivo.isFile() ? new Image(arquivo.toURI().toString()) : null);
    }

    private void escolherFoto() {
        FileChooser escolha = new FileChooser();
        escolha.getExtensionFilters().add(new FileChooser.ExtensionFilter("Imagens", "*.jpg", "*.jpeg", "*.png"));
        File arquivo = escolha.showOpenDialog(this);
        if (arquivo == null) return;
        try {
            fotos.definirFoto(cliente.getId(), arquivo);
            mostrarFoto();
            UiUtil.sucesso(mensagem, "Foto atualizada.");
        } catch (RuntimeException e) {
            UiUtil.falha(mensagem, e.getMessage());
        }
    }

    private void removerFoto() {
        try {
            fotos.removerFoto(cliente.getId());
            mostrarFoto();
            UiUtil.sucesso(mensagem, "Foto removida.");
        } catch (RuntimeException e) {
            UiUtil.falha(mensagem, e.getMessage());
        }
    }
}
