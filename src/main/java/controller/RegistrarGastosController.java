package controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import model.Gasto;
import service.FinanceiroService;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;

public class RegistrarGastosController {

    @FXML
    private TextField txtDescricao;
    @FXML
    private ComboBox<String> comboCategoria;
    @FXML
    private TextField txtValor;
    @FXML
    private DatePicker dpDataGasto;
    @FXML
    private Button btnSalvarGasto, btnExcluir, btnLimpar;
    @FXML
    private Label lblMensagem, lblTituloFormulario;
    @FXML
    private ListView<Gasto> listaGastos;

    private final FinanceiroService financeiroService = FinanceiroService.getInstance();
    private Gasto gastoSelecionado = null;

    @FXML
    public void initialize() {
        setupListView();
        carregarDados();

        comboCategoria.setItems(FXCollections.observableArrayList(
                "Salários", "Contas Fixas", "Material de Escritório",
                "Marketing", "Manutenção", "Outros"
        ));
    }

    private void carregarDados() {
        ObservableList<Gasto> gastos = FXCollections.observableArrayList(financeiroService.getTodosGastos());
        listaGastos.setItems(gastos);
    }

    private void setupListView() {
        listaGastos.setCellFactory(param -> new GastoListCell());
        listaGastos.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> preencherFormulario(newValue)
        );
    }

    private void preencherFormulario(Gasto gasto) {
        gastoSelecionado = gasto;
        if (gasto != null) {
            lblTituloFormulario.setText("Editar Gasto");
            btnSalvarGasto.setText("Atualizar Gasto");
            txtDescricao.setText(gasto.getDescricao());
            comboCategoria.setValue(gasto.getCategoria());
            txtValor.setText(gasto.getValor().toPlainString());
            dpDataGasto.setValue(gasto.getData());
        } else {
            limparCampos();
        }
    }

    @FXML
    void handleSalvarGasto(ActionEvent event) {
        String descricao = txtDescricao.getText();
        String categoria = comboCategoria.getValue();
        String valorTexto = txtValor.getText();
        LocalDate data = dpDataGasto.getValue();

        if (descricao.isEmpty() || valorTexto.isEmpty() || data == null || categoria == null) {
            exibirMensagem("Todos os campos são obrigatórios.", true);
            return;
        }

        try {
            BigDecimal valor = new BigDecimal(valorTexto.replace(",", "."));
            if (valor.compareTo(BigDecimal.ZERO) < 0) {
                exibirMensagem("O valor do gasto não pode ser negativo.", true);
                return;
            }

            if (gastoSelecionado == null) {
                Gasto novoGasto = new Gasto(descricao, categoria, valor, data);
                financeiroService.registrarGasto(novoGasto);
                exibirMensagem("Gasto registrado com sucesso!", false);
            } else {
                gastoSelecionado.setDescricao(descricao);
                gastoSelecionado.setCategoria(categoria);
                gastoSelecionado.setValor(valor);
                gastoSelecionado.setData(data);
                financeiroService.atualizarGasto(gastoSelecionado);
                exibirMensagem("Gasto atualizado com sucesso!", false);
            }
            carregarDados();
            limparCampos();

        } catch (NumberFormatException e) {
            exibirMensagem("O valor deve ser um número válido.", true);
        }
    }

    @FXML
    void handleExcluirGasto(ActionEvent event) {
        if (gastoSelecionado != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirmação de Exclusão");
            alert.setHeaderText("Excluir Gasto");
            alert.setContentText("Tem certeza que deseja excluir o gasto '" + gastoSelecionado.getDescricao() + "'?");

            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                financeiroService.removerGasto(gastoSelecionado);
                carregarDados();
                limparCampos();
                exibirMensagem("Gasto excluído com sucesso!", false);
            }
        } else {
            exibirMensagem("Selecione um gasto na lista para excluir.", true);
        }
    }

    @FXML
    void handleLimparCampos(ActionEvent event) {
        listaGastos.getSelectionModel().clearSelection();
        limparCampos();
    }

    private void limparCampos() {
        gastoSelecionado = null;
        lblTituloFormulario.setText("Registrar Novo Gasto");
        btnSalvarGasto.setText("Salvar Gasto");
        txtDescricao.clear();
        comboCategoria.setValue(null);
        txtValor.clear();
        dpDataGasto.setValue(null);
        lblMensagem.setText("");
    }

    private void exibirMensagem(String mensagem, boolean isError) {
        lblMensagem.setText(mensagem);
        lblMensagem.setTextFill(isError ? Color.RED : Color.GREEN);
    }

    // --- Célula Customizada para a Lista de Gastos ---
    private static class GastoListCell extends ListCell<Gasto> {
        private final HBox hbox = new HBox(15);
        private final Label lblDescricao = new Label();
        private final Label lblCategoria = new Label();
        private final Label lblValor = new Label();
        private final Label lblData = new Label();
        private final Region region = new Region();

        public GastoListCell() {
            super();

            VBox GastoInfo = new VBox(5, lblDescricao, lblCategoria);
            HBox.setHgrow(region, Priority.ALWAYS);
            VBox valorDataBox = new VBox(5, lblValor, lblData);
            valorDataBox.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);

            hbox.getChildren().addAll(GastoInfo, region, valorDataBox);
            hbox.setPadding(new Insets(10));
            hbox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        }

        @Override
        protected void updateItem(Gasto gasto, boolean empty) {
            super.updateItem(gasto, empty);
            if (empty || gasto == null) {
                setGraphic(null);
            } else {
                lblDescricao.setText(gasto.getDescricao());
                lblDescricao.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));

                lblCategoria.setText(gasto.getCategoria());
                lblCategoria.setTextFill(Color.GRAY);

                NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
                lblValor.setText(currencyFormat.format(gasto.getValor()));
                lblValor.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
                lblValor.setTextFill(Color.web("#d32f2f"));

                DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                lblData.setText(gasto.getData().format(dtf));
                lblData.setTextFill(Color.GRAY);

                setGraphic(hbox);
            }
        }
    }
}