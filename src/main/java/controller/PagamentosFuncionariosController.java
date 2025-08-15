package controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import model.PagamentoFuncionario;
import model.Professor;
import service.FinanceiroService;
import service.ProfessorService;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class PagamentosFuncionariosController {

    @FXML
    private ComboBox<Professor> comboFuncionarios;
    @FXML
    private TextField txtSalarioBase;
    @FXML
    private TextField txtBonus;
    @FXML
    private TextField txtDescontos;
    @FXML
    private DatePicker dpDataPagamento;
    @FXML
    private Button btnSalvarPagamento;
    @FXML
    private Label lblMensagem;
    @FXML
    private ListView<PagamentoFuncionario> listaPagamentos;

    private final FinanceiroService financeiroService = FinanceiroService.getInstance();
    private final ProfessorService professorService = ProfessorService.getInstance();

    @FXML
    public void initialize() {
        setupComboBox();
        setupListView();
        carregarPagamentos();
    }

    private void setupComboBox() {
        comboFuncionarios.setConverter(new ProfessorStringConverter());
        comboFuncionarios.setItems(FXCollections.observableArrayList(professorService.getTodosProfessores()));
    }

    private void setupListView() {
        listaPagamentos.setCellFactory(param -> new PagamentoFuncionarioListCell());
    }

    private void carregarPagamentos() {
        ObservableList<PagamentoFuncionario> pagamentos = FXCollections.observableArrayList(financeiroService.getTodosPagamentosFuncionarios());
        listaPagamentos.setItems(pagamentos);
    }

    @FXML
    void handleSalvarPagamento(ActionEvent event) {
        Professor funcionario = comboFuncionarios.getValue();
        String salarioBaseTexto = txtSalarioBase.getText();
        String bonusTexto = txtBonus.getText();
        String descontosTexto = txtDescontos.getText();
        LocalDate data = dpDataPagamento.getValue();

        if (funcionario == null || salarioBaseTexto.isEmpty() || data == null) {
            exibirMensagem("Funcionário, Salário Base e Data são obrigatórios.", true);
            return;
        }

        try {
            BigDecimal salarioBase = new BigDecimal(salarioBaseTexto.replace(",", "."));
            BigDecimal bonus = new BigDecimal(bonusTexto.replace(",", "."));
            BigDecimal descontos = new BigDecimal(descontosTexto.replace(",", "."));

            PagamentoFuncionario novoPagamento = new PagamentoFuncionario(funcionario, salarioBase, bonus, descontos, data);
            financeiroService.registrarPagamentoFuncionario(novoPagamento);

            carregarPagamentos();
            limparCampos();
            exibirMensagem("Pagamento registrado com sucesso!", false);

        } catch (NumberFormatException e) {
            exibirMensagem("Os valores devem ser números válidos.", true);
        }
    }

    private void limparCampos() {
        comboFuncionarios.setValue(null);
        txtSalarioBase.clear();
        txtBonus.setText("0");
        txtDescontos.setText("0");
        dpDataPagamento.setValue(null);
    }

    private void exibirMensagem(String mensagem, boolean isError) {
        lblMensagem.setText(mensagem);
        lblMensagem.setTextFill(isError ? Color.RED : Color.GREEN);
    }

    // --- Célula Customizada para a Lista de Pagamentos de Funcionários ---
    private static class PagamentoFuncionarioListCell extends ListCell<PagamentoFuncionario> {
        private final HBox hbox = new HBox(15);
        private final Label lblNome = new Label();
        private final Label lblValor = new Label();
        private final Label lblData = new Label();
        private final Region region = new Region();
        private final VBox containerInfo = new VBox(5);
        private final VBox containerValor = new VBox(5);

        public PagamentoFuncionarioListCell() {
            super();
            lblNome.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));

            lblValor.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
            lblValor.setTextFill(Color.web("#3f7bfa")); // Azul do projeto

            lblData.setTextFill(Color.GRAY);

            containerInfo.getChildren().addAll(lblNome);
            containerValor.getChildren().addAll(lblValor, lblData);
            containerValor.setAlignment(Pos.CENTER_RIGHT);

            HBox.setHgrow(region, Priority.ALWAYS);
            hbox.getChildren().addAll(createIcon(null), containerInfo, region, containerValor);
            hbox.setAlignment(Pos.CENTER_LEFT);
            hbox.setPadding(new Insets(10));
        }

        @Override
        protected void updateItem(PagamentoFuncionario pagamento, boolean empty) {
            super.updateItem(pagamento, empty);
            if (empty || pagamento == null) {
                setGraphic(null);
            } else {
                Professor professor = pagamento.getFuncionario();
                lblNome.setText(professor.getNome());

                NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
                lblValor.setText(currencyFormat.format(pagamento.getPagamentoTotal()));

                DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                lblData.setText(pagamento.getDataPagamento().format(dtf));

                ((StackPane) hbox.getChildren().get(0)).getChildren().set(0, createIcon(professor.getCaminhoFoto()));
                setGraphic(hbox);
            }
        }

        private Node createIcon(String caminhoFoto) {
            if (caminhoFoto != null && !caminhoFoto.isEmpty()) {
                try {
                    ImageView foto = new ImageView(new Image("file:" + caminhoFoto, 40, 40, false, true));
                    foto.setClip(new Circle(20, 20, 20));
                    return foto;
                } catch (Exception e) {}
            }
            Circle circle = new Circle(20, Color.LIGHTGRAY);
            SVGPath icon = new SVGPath();
            icon.setContent("M12,3L1,9L12,15L23,9L12,3M5,10.2L12,14.4L19,10.2L12,6L5,10.2M5,13.45V17.55L12,21.75L19,17.55V13.45L12,17.65L5,13.45Z");
            return new StackPane(circle, icon);
        }
    }
}