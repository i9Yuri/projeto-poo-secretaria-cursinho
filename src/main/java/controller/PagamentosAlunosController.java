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
import model.Aluno;
import model.PagamentoAluno;
import service.AlunoService;
import service.FinanceiroService;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;

public class PagamentosAlunosController {

    @FXML
    private ListView<Aluno> listaAlunos;
    @FXML
    private VBox painelDetalhes;
    @FXML
    private Label lblAlunoSelecionado;
    @FXML
    private TextField txtValorPagamento;
    @FXML
    private DatePicker dpDataPagamento;
    @FXML
    private Button btnRegistrarPagamento;
    @FXML
    private Label lblMensagem;
    @FXML
    private ListView<PagamentoAluno> listaHistorico;

    private final AlunoService alunoService = AlunoService.getInstance();
    private final FinanceiroService financeiroService = FinanceiroService.getInstance();
    private Aluno alunoSelecionado = null;

    @FXML
    public void initialize() {
        setupListViews();
        carregarAlunos();

        listaAlunos.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> selecionarAluno(newValue)
        );
    }

    private void setupListViews() {
        listaAlunos.setCellFactory(param -> new AlunoFinanceiroListCell());
        listaHistorico.setCellFactory(param -> new PagamentoListCell(this::handleExcluirPagamento));
    }

    private void carregarAlunos() {
        ObservableList<Aluno> alunos = FXCollections.observableArrayList(alunoService.getTodosAlunos());
        listaAlunos.setItems(alunos);
    }

    private void selecionarAluno(Aluno aluno) {
        alunoSelecionado = aluno;
        if (aluno != null) {
            painelDetalhes.setDisable(false);
            lblAlunoSelecionado.setText("Detalhes de: " + aluno.getNome());
            exibirMensagem("", false);
            atualizarHistorico();
        } else {
            painelDetalhes.setDisable(true);
            lblAlunoSelecionado.setText("Nenhum aluno selecionado");
            listaHistorico.getItems().clear();
        }
    }

    private void atualizarHistorico() {
        if (alunoSelecionado != null) {
            ObservableList<PagamentoAluno> historico = FXCollections.observableArrayList(financeiroService.getHistoricoPagamentos(alunoSelecionado));
            listaHistorico.setItems(historico);
        }
    }

    @FXML
    void handleRegistrarPagamento(ActionEvent event) {
        String valorTexto = txtValorPagamento.getText();
        LocalDate data = dpDataPagamento.getValue();

        if (valorTexto.isEmpty() || data == null) {
            exibirMensagem("Valor e Data são obrigatórios.", true);
            return;
        }

        try {
            BigDecimal valorPago = new BigDecimal(valorTexto.replace(",", "."));
            financeiroService.registrarPagamentoAluno(alunoSelecionado, valorPago, data);

            int selectedIndex = listaAlunos.getSelectionModel().getSelectedIndex();
            carregarAlunos();
            listaAlunos.getSelectionModel().select(selectedIndex);

            atualizarHistorico();
            limparCamposPagamento();
            exibirMensagem("Pagamento registrado!", false);

        } catch (NumberFormatException e) {
            exibirMensagem("O valor deve ser um número.", true);
        }
    }

    private void handleExcluirPagamento(PagamentoAluno pagamento) {
        if (pagamento != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirmação de Exclusão");
            alert.setHeaderText("Excluir Pagamento");
            alert.setContentText("Tem certeza que deseja excluir este pagamento? O valor será estornado ao saldo devedor do aluno.");

            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                financeiroService.excluirPagamento(pagamento);

                int selectedIndex = listaAlunos.getSelectionModel().getSelectedIndex();
                carregarAlunos();
                listaAlunos.getSelectionModel().select(selectedIndex);

                atualizarHistorico();
                exibirMensagem("Pagamento excluído.", false);
            }
        }
    }

    private void limparCamposPagamento() {
        txtValorPagamento.clear();
        dpDataPagamento.setValue(null);
    }

    private void exibirMensagem(String mensagem, boolean isError) {
        lblMensagem.setText(mensagem);
        lblMensagem.setTextFill(isError ? Color.RED : Color.GREEN);
    }

    private static class AlunoFinanceiroListCell extends ListCell<Aluno> {
        private final HBox hbox = new HBox(15);
        private final ImageView fotoView = new ImageView();
        private final Label lblNome = new Label();
        private final Label lblSaldo = new Label();
        private final Region region = new Region();
        private final StackPane imagePlaceholder = new StackPane();

        public AlunoFinanceiroListCell() {
            super();
            lblNome.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
            lblSaldo.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));

            VBox nomeBox = new VBox(lblNome);
            HBox.setHgrow(region, Priority.ALWAYS);
            hbox.getChildren().addAll(imagePlaceholder, nomeBox, region, lblSaldo);
            hbox.setAlignment(Pos.CENTER_LEFT);
            hbox.setPadding(new Insets(5, 10, 5, 10));
        }

        @Override
        protected void updateItem(Aluno aluno, boolean empty) {
            super.updateItem(aluno, empty);
            if (empty || aluno == null) {
                setGraphic(null);
            } else {
                lblNome.setText(aluno.getNome());

                NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
                lblSaldo.setText(currencyFormat.format(aluno.getSaldoDevedor()));
                lblSaldo.setTextFill(aluno.getSaldoDevedor().compareTo(BigDecimal.ZERO) > 0 ? Color.web("#d32f2f") : Color.web("#43a047"));

                imagePlaceholder.getChildren().clear();
                Node icon = createIcon(aluno.getCaminhoFoto());
                if (icon != null) {
                    imagePlaceholder.getChildren().add(icon);
                }

                setGraphic(hbox);
            }
        }

        private Node createIcon(String caminhoFoto) {
            if (caminhoFoto != null && !caminhoFoto.isEmpty()) {
                try {
                    ImageView foto = new ImageView(new Image("file:" + caminhoFoto, 40, 40, false, true));
                    foto.setClip(new Circle(20, 20, 20));
                    return foto;
                } catch (Exception e) {
                    Circle circle = new Circle(20, Color.LIGHTGRAY);
                    SVGPath userIcon = new SVGPath();
                    userIcon.setContent("M12,4A4,4 0 0,1 16,8A4,4 0 0,1 12,12A4,4 0 0,1 8,8A4,4 0 0,1 12,4M12,14C16.42,14 20,15.79 20,18V20H4V18C4,15.79 7.58,14 12,14Z");
                    return new StackPane(circle, userIcon);
                }
            } else {
                Circle circle = new Circle(20, Color.LIGHTGRAY);
                SVGPath userIcon = new SVGPath();
                userIcon.setContent("M12,4A4,4 0 0,1 16,8A4,4 0 0,1 12,12A4,4 0 0,1 8,8A4,4 0 0,1 12,4M12,14C16.42,14 20,15.79 20,18V20H4V18C4,15.79 7.58,14 12,14Z");
                return new StackPane(circle, userIcon);
            }
        }
    }

    private static class PagamentoListCell extends ListCell<PagamentoAluno> {
        private final HBox hbox = new HBox(10);
        private final Label lblData = new Label();
        private final Label lblValor = new Label();
        private final Button btnExcluir = new Button("X");
        private PagamentoAluno pagamentoAtual;

        public PagamentoListCell(java.util.function.Consumer<PagamentoAluno> deleteCallback) {
            super();
            lblData.setFont(Font.font(14));
            lblValor.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));

            Region region = new Region();
            HBox.setHgrow(region, Priority.ALWAYS);

            btnExcluir.setStyle("-fx-background-color: #ffcdd2; -fx-text-fill: #c62828; -fx-font-weight: bold;");
            btnExcluir.setOnAction(e -> {
                if (pagamentoAtual != null) {
                    deleteCallback.accept(pagamentoAtual);
                }
            });

            hbox.getChildren().addAll(lblData, region, lblValor, btnExcluir);
            hbox.setAlignment(Pos.CENTER_LEFT);
        }

        @Override
        protected void updateItem(PagamentoAluno pagamento, boolean empty) {
            super.updateItem(pagamento, empty);
            pagamentoAtual = pagamento;
            if (empty || pagamento == null) {
                setGraphic(null);
            } else {
                DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                lblData.setText(pagamento.getDataPagamento().format(dtf));

                NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
                lblValor.setText(currencyFormat.format(pagamento.getValorPago()));

                setGraphic(hbox);
            }
        }
    }
}