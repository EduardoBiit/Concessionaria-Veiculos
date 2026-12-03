package com.example.autocrm.ui;

import com.example.autocrm.model.Cliente;
import com.example.autocrm.model.Oportunidade;
import com.example.autocrm.model.StatusOportunidade;
import com.example.autocrm.model.veiculo;
import com.example.autocrm.service.GerenciadorCliente;
import com.example.autocrm.service.GerenciadorOportunidade;
import com.example.autocrm.service.GerenciadorVeiculo;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.util.List;

public class OportunidadesView extends VBox {

    private final GerenciadorOportunidade servico;
    private final GerenciadorCliente clientes;
    private final GerenciadorVeiculo veiculos;

    private final ComboBox<Cliente> campoCliente = new ComboBox<>();
    private final ComboBox<veiculo> campoVeiculo = new ComboBox<>();
    private final ComboBox<String> campoTipo = new ComboBox<>();
    private final TextField campoValor = new TextField();
    private final DatePicker campoData = new DatePicker();
    private final HBox quadro = new HBox(12);
    private final Label mensagem = new Label();

    private int proximoId = 1;

    public OportunidadesView(GerenciadorOportunidade servico, GerenciadorCliente clientes, GerenciadorVeiculo veiculos) {
        this.servico = servico;
        this.clientes = clientes;
        this.veiculos = veiculos;
        setPadding(new Insets(15));
        setSpacing(12);

        campoCliente.setConverter(new StringConverter<Cliente>() {
            @Override
            public String toString(Cliente c) {
                return c == null ? "" : c.getId() + " - " + c.getNome();
            }

            @Override
            public Cliente fromString(String texto) {
                return null;
            }
        });
        campoVeiculo.setConverter(new StringConverter<veiculo>() {
            @Override
            public String toString(veiculo v) {
                return v == null ? "" : v.getId() + " - " + v.getMarca() + " " + v.getModelo();
            }

            @Override
            public veiculo fromString(String texto) {
                return null;
            }
        });
        campoTipo.setItems(FXCollections.observableArrayList("Venda", "Test-drive"));
        campoTipo.setValue("Venda");
        campoCliente.setPrefWidth(200);
        campoVeiculo.setPrefWidth(200);
        campoValor.setPrefWidth(110);

        Button botaoCadastrar = new Button("Cadastrar oportunidade");
        botaoCadastrar.setOnAction(e -> cadastrar());

        HBox formulario = new HBox(10,
                UiUtil.campo("Cliente", campoCliente),
                UiUtil.campo("Veículo", campoVeiculo),
                UiUtil.campo("Tipo", campoTipo),
                UiUtil.campo("Valor estimado (R$)", campoValor),
                UiUtil.campo("Data prevista", campoData),
                botaoCadastrar);
        formulario.setAlignment(Pos.BOTTOM_LEFT);

        quadro.setPadding(new Insets(4));
        ScrollPane rolagem = new ScrollPane(quadro);
        rolagem.setFitToHeight(true);
        VBox.setVgrow(rolagem, Priority.ALWAYS);

        getChildren().addAll(new Label("Funil de Vendas"), formulario, mensagem, rolagem);
        atualizar();
    }

    public void atualizar() {
        campoCliente.setItems(FXCollections.observableArrayList(clientes.listarTodos()));
        campoVeiculo.setItems(FXCollections.observableArrayList(veiculos.listarTodos()));
        atualizarQuadro();
    }

    private void cadastrar() {
        try {
            Cliente cliente = campoCliente.getValue();
            veiculo carro = campoVeiculo.getValue();
            int clienteId = (cliente == null) ? 0 : cliente.getId();
            String nomeVeiculo = (carro == null) ? "" : carro.getMarca() + " " + carro.getModelo();
            int valor = UiUtil.lerInteiro(campoValor.getText(), "Valor estimado");
            String data = (campoData.getValue() == null) ? "" : campoData.getValue().toString();

            Oportunidade nova = new Oportunidade(proximoId, clienteId, nomeVeiculo, campoTipo.getValue(), valor, data);
            servico.cadastrar(nova);
            proximoId++;
            campoValor.clear();
            campoData.setValue(null);
            atualizarQuadro();
            UiUtil.sucesso(mensagem, "Oportunidade cadastrada em NOVO LEAD.");
        } catch (RuntimeException e) {
            UiUtil.falha(mensagem, e.getMessage());
            UiUtil.erro("Não foi possível cadastrar", e.getMessage());
        }
    }

    private void atualizarQuadro() {
        quadro.getChildren().clear();
        for (StatusOportunidade.Status status : StatusOportunidade.Status.values()) {
            List<Oportunidade> daEtapa = servico.listarTodos().stream()
                    .filter(o -> o.getStatus() == status)
                    .toList();

            VBox coluna = new VBox(8);
            coluna.setPadding(new Insets(8));
            coluna.setPrefWidth(240);
            coluna.setMinWidth(240);
            coluna.setStyle("-fx-background-color: #eef1f5; -fx-background-radius: 6;");

            Label titulo = new Label(status.name().replace('_', ' ') + " (" + daEtapa.size() + ")");
            titulo.setStyle("-fx-font-weight: bold;");
            coluna.getChildren().add(titulo);

            for (Oportunidade o : daEtapa) {
                coluna.getChildren().add(criarCartao(o));
            }
            quadro.getChildren().add(coluna);
        }
    }

    private VBox criarCartao(Oportunidade o) {
        String nomeCliente = clientes.buscarPorId(o.getClienteId())
                .map(Cliente::getNome)
                .orElse("Cliente #" + o.getClienteId());

        Label titulo = new Label("#" + o.getId() + " " + nomeCliente);
        titulo.setStyle("-fx-font-weight: bold;");
        Label linhaVeiculo = new Label(o.getVeiculo() + " • " + o.getTipo());
        Label linhaValor = new Label("R$ " + o.getValorEstimado() + " • " + o.getDataPrevista());

        ComboBox<StatusOportunidade.Status> destino =
                new ComboBox<>(FXCollections.observableArrayList(StatusOportunidade.Status.values()));
        destino.setValue(o.getStatus());
        destino.setPrefWidth(140);
        Button botaoMover = new Button("Mover");
        botaoMover.setOnAction(e -> mover(o, destino.getValue()));

        Button botaoEditar = new Button("Editar");
        botaoEditar.setOnAction(e -> editar(o));
        Button botaoExcluir = new Button("Excluir");
        botaoExcluir.setOnAction(e -> excluir(o));
        Button botaoAnexos = new Button("Anexos");
        botaoAnexos.setOnAction(e -> AnexosPane.abrirJanela("Anexos da oportunidade #" + o.getId(), null, o.getId()));

        VBox cartao = new VBox(5, titulo, linhaVeiculo, linhaValor,
                new HBox(6, destino, botaoMover), new HBox(6, botaoEditar, botaoAnexos, botaoExcluir));
        cartao.setPadding(new Insets(8));
        cartao.setStyle("-fx-background-color: white; -fx-background-radius: 6; "
                + "-fx-border-color: #d0d5dd; -fx-border-radius: 6;");
        return cartao;
    }

    private void mover(Oportunidade o, StatusOportunidade.Status destino) {
        StatusOportunidade.Status antes = o.getStatus();
        if (destino == antes) {
            UiUtil.falha(mensagem, "A oportunidade #" + o.getId() + " já está em " + antes + ".");
            return;
        }
        servico.alterarStatus(o.getId(), destino);

        StatusOportunidade.Status depois = servico.buscarPorId(o.getId()).map(Oportunidade::getStatus).orElse(antes);
        if (depois == antes) {
            String motivo = "Não é possível mover de " + antes + " para " + destino + ".\n"
                    + "O funil só permite avançar uma etapa por vez (ou marcar como PERDIDO), e GANHO/PERDIDO são finais.";
            UiUtil.falha(mensagem, "Mudança de status não permitida (" + antes + " → " + destino + ").");
            UiUtil.erro("Mudança de status não permitida", motivo);
        } else {
            UiUtil.sucesso(mensagem, "Oportunidade #" + o.getId() + " movida para " + depois + ".");
        }
        atualizarQuadro();
    }

    private void editar(Oportunidade o) {
        Dialog<ButtonType> janela = new Dialog<>();
        janela.setTitle("Editar oportunidade #" + o.getId());

        ComboBox<String> tipo = new ComboBox<>(FXCollections.observableArrayList("Venda", "Test-drive"));
        tipo.setValue(o.getTipo());
        TextField valor = new TextField(String.valueOf(o.getValorEstimado()));
        TextField data = new TextField(o.getDataPrevista());

        GridPane grade = new GridPane();
        grade.setHgap(10);
        grade.setVgap(10);
        grade.setPadding(new Insets(15));
        grade.addRow(0, new Label("Tipo"), tipo);
        grade.addRow(1, new Label("Valor estimado (R$)"), valor);
        grade.addRow(2, new Label("Data prevista"), data);

        janela.getDialogPane().setContent(grade);
        janela.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        janela.showAndWait().filter(botao -> botao == ButtonType.OK).ifPresent(botao -> {
            try {
                int novoValor = UiUtil.lerInteiro(valor.getText(), "Valor estimado");
                servico.atualizar(o.getId(), null, tipo.getValue(), novoValor, data.getText());
                atualizarQuadro();
                UiUtil.sucesso(mensagem, "Oportunidade #" + o.getId() + " atualizada.");
            } catch (RuntimeException e) {
                UiUtil.falha(mensagem, e.getMessage());
            }
        });
    }

    private void excluir(Oportunidade o) {
        if (UiUtil.confirmar("Excluir a oportunidade #" + o.getId() + "?")) {
            servico.remover(o.getId());
            atualizarQuadro();
            UiUtil.sucesso(mensagem, "Oportunidade excluída.");
        }
    }
}
