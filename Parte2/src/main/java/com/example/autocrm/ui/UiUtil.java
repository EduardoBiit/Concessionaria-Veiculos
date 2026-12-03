package com.example.autocrm.ui;

import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public final class UiUtil {

    private UiUtil() {
    }

    public static void erro(String titulo, String texto) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle(titulo);
        alerta.setHeaderText(titulo);
        alerta.setContentText(texto);
        alerta.showAndWait();
    }

    public static boolean confirmar(String texto) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, texto, ButtonType.YES, ButtonType.NO);
        alerta.setHeaderText(null);
        return alerta.showAndWait().filter(botao -> botao == ButtonType.YES).isPresent();
    }

    public static void sucesso(Label rotulo, String texto) {
        rotulo.setText(texto);
        rotulo.setStyle("-fx-text-fill: #1b7a3a;");
    }

    public static void falha(Label rotulo, String texto) {
        rotulo.setText(texto);
        rotulo.setStyle("-fx-text-fill: #b3261e;");
    }

    public static int lerInteiro(String texto, String nomeDoCampo) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Erro: " + nomeDoCampo + " deve ser um número inteiro!");
        }
    }

    public static VBox campo(String rotulo, Node componente) {
        return new VBox(4, new Label(rotulo), componente);
    }
}
