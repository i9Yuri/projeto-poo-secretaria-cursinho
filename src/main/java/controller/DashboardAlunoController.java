package controller;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextField;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;
import model.Aluno;
import model.Avaliacao;
import model.Nota;
import model.PagamentoAluno;
import service.FinanceiroService;

import java.io.IOException;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.OptionalDouble;

public class DashboardAlunoController {

    @FXML
    private Label lblBoasVindas;
    @FXML
    private Label lblPercentual;
    @FXML
    private Label lblDiagnostico;
    @FXML
    private Button btnVerDetalhes;
    @FXML
    private ProgressBar progressBarPerformance;
    @FXML
    private GridPane gridMaterias;
    @FXML
    private Label lblSaldoDevedor;
    @FXML
    private ListView<PagamentoAluno> listaHistoricoPagamentos;
    @FXML
    private TextField txtValorPagamento;
    @FXML
    private DatePicker dpDataPagamento;
    @FXML
    private Button btnPagar;
    @FXML
    private Label lblMensagemPagamento;
    @FXML
    private HBox columnContainer;
    @FXML
    private VBox performanceColumn;
    @FXML
    private VBox financeiroColumn;
    @FXML
    private VBox ultimoSimuladoCard;
    @FXML
    private Label lblUltimoSimuladoTitulo;
    @FXML
    private Label lblNotaRedacaoUltimo;
    @FXML
    private Label lblNotaLinguagensUltimo;
    @FXML
    private Label lblNotaHumanasUltimo;
    @FXML
    private Label lblNotaNaturezaUltimo;
    @FXML
    private Label lblNotaMatematicaUltimo;
    @FXML
    private Label lblIndiceUltimoSimulado;
    @FXML
    private Button btnLogout;


    private Aluno aluno;
    private TelaPrincipalController telaPrincipalController;
    private final FinanceiroService financeiroService = FinanceiroService.getInstance();

    private final List<String> MATERIAS_PADRAO = Arrays.asList(
            "Redação", "Linguagens", "Ciências Humanas", "Ciências da Natureza", "Matemática"
    );

    @FXML
    public void initialize() {
        performanceColumn.prefWidthProperty().bind(columnContainer.widthProperty().subtract(columnContainer.getSpacing()).divide(2));
        financeiroColumn.prefWidthProperty().bind(columnContainer.widthProperty().subtract(columnContainer.getSpacing()).divide(2));
    }

    public void inicializarComDados(Aluno aluno, TelaPrincipalController telaPrincipalController) {
        this.aluno = aluno;
        this.telaPrincipalController = telaPrincipalController;
        dpDataPagamento.setValue(LocalDate.now());

        if (lblBoasVindas != null) {
            lblBoasVindas.setText("Bem-vindo, " + aluno.getNome() + "!");
        }

        popularCardPrincipal();
        popularCardsDeMaterias();
        popularDadosFinanceiros();
        popularUltimaAvaliacao();
    }

    @FXML
    void handleLogout(ActionEvent event) {
        try {
            Node node = (Node) event.getSource();
            Stage stageAtual = (Stage) node.getScene().getWindow();
            stageAtual.close();

            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/view/TelaLogin.fxml"));
            Parent root = fxmlLoader.load();
            Stage stage = new Stage();
            stage.setTitle("Login");
            stage.setScene(new Scene(root));
            stage.setMaximized(true);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void popularUltimaAvaliacao() {
        if (aluno.getAvaliacoes() == null || aluno.getAvaliacoes().isEmpty()) {
            ultimoSimuladoCard.setVisible(false);
            ultimoSimuladoCard.setManaged(false);
            return;
        }

        Optional<Avaliacao> ultimaAvaliacaoOpt = aluno.getAvaliacoes().stream()
                .max(Comparator.comparing(Avaliacao::getData));

        if (ultimaAvaliacaoOpt.isPresent()) {
            Avaliacao ultimaAvaliacao = ultimaAvaliacaoOpt.get();
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            String nomeAvaliacao = ultimaAvaliacao.getNome().replaceAll("\\s*-\\s*\\d{1,2}/\\d{1,2}\\s*$", "");
            lblUltimoSimuladoTitulo.setText("Última Avaliação: " + nomeAvaliacao + " (" + ultimaAvaliacao.getData().format(dtf) + ")");

            double mediaGeral = 0;
            int count = 0;

            List<Label> labelsDeNota = Arrays.asList(
                    lblNotaRedacaoUltimo, lblNotaLinguagensUltimo, lblNotaHumanasUltimo,
                    lblNotaNaturezaUltimo, lblNotaMatematicaUltimo
            );

            for (Label label : labelsDeNota) {
                label.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-weight: bold; -fx-font-size: 12px; -fx-alignment: CENTER_RIGHT;");
                label.setText("-");
            }

            for(Nota nota : ultimaAvaliacao.getNotasDaAvaliacao()) {
                mediaGeral += nota.getValor();
                count++;
                String notaFormatada = String.format("%.1f", nota.getValor());
                switch (nota.getMateria().toLowerCase()) {
                    case "redação": lblNotaRedacaoUltimo.setText(notaFormatada); break;
                    case "linguagens": lblNotaLinguagensUltimo.setText(notaFormatada); break;
                    case "ciências humanas": lblNotaHumanasUltimo.setText(notaFormatada); break;
                    case "ciências da natureza": lblNotaNaturezaUltimo.setText(notaFormatada); break;
                    case "matemática": lblNotaMatematicaUltimo.setText(notaFormatada); break;
                }
            }

            double performance = (count > 0) ? (mediaGeral / count) / 1000.0 : 0.0;
            definirIndicePerformance(lblIndiceUltimoSimulado, performance);

            ultimoSimuladoCard.setVisible(true);
            ultimoSimuladoCard.setManaged(true);
        } else {
            ultimoSimuladoCard.setVisible(false);
            ultimoSimuladoCard.setManaged(false);
        }
    }

    @FXML
    void handlePagar(ActionEvent event) {
        String valorTexto = txtValorPagamento.getText();
        LocalDate data = dpDataPagamento.getValue();

        if (valorTexto.isEmpty() || data == null) {
            exibirMensagemPagamento("Valor e Data são obrigatórios.", true);
            return;
        }

        try {
            BigDecimal valorPago = new BigDecimal(valorTexto.replace(",", "."));
            if (valorPago.compareTo(BigDecimal.ZERO) <= 0) {
                exibirMensagemPagamento("O valor deve ser positivo.", true);
                return;
            }

            financeiroService.registrarPagamentoAluno(aluno, valorPago, data);

            exibirMensagemPagamento("Pagamento registrado com sucesso!", false);
            txtValorPagamento.clear();
            dpDataPagamento.setValue(LocalDate.now());
            popularDadosFinanceiros();

        } catch (NumberFormatException e) {
            exibirMensagemPagamento("O valor deve ser um número válido.", true);
        }
    }

    private void exibirMensagemPagamento(String mensagem, boolean isError) {
        lblMensagemPagamento.setText(mensagem);
        lblMensagemPagamento.setTextFill(isError ? Color.RED : Color.GREEN);
    }

    private void popularDadosFinanceiros() {
        BigDecimal saldo = aluno.getSaldoDevedor();
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
        lblSaldoDevedor.setText(currencyFormat.format(saldo));

        if (saldo.compareTo(BigDecimal.ZERO) > 0) {
            lblSaldoDevedor.setTextFill(Color.web("#c62828"));
        } else {
            lblSaldoDevedor.setTextFill(Color.web("#2e7d32"));
        }

        List<PagamentoAluno> pagamentos = financeiroService.getHistoricoPagamentos(aluno);
        Collections.reverse(pagamentos);
        listaHistoricoPagamentos.setItems(FXCollections.observableArrayList(pagamentos));
        listaHistoricoPagamentos.setCellFactory(param -> new PagamentoListCell());
    }


    private void popularCardPrincipal() {
        if (aluno == null || aluno.getAvaliacoes() == null || aluno.getAvaliacoes().isEmpty()) {
            lblPercentual.setText("0%");
            lblDiagnostico.setText("Sem dados");
            progressBarPerformance.setProgress(0);
            return;
        }

        double mediaGeral = aluno.getAvaliacoes().stream()
                .flatMap(avaliacao -> avaliacao.getNotasDaAvaliacao().stream())
                .mapToDouble(Nota::getValor)
                .average()
                .orElse(0.0);

        double performanceGeral = mediaGeral / 1000.0;
        definirIndicePerformance(lblDiagnostico, performanceGeral);

        double percentual = performanceGeral * 100;
        lblPercentual.setText(String.format("%.1f%%", percentual).replace("%%", "%"));

        Timeline timeline = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(progressBarPerformance.progressProperty(), 0)),
                new KeyFrame(Duration.seconds(1), new KeyValue(progressBarPerformance.progressProperty(), performanceGeral))
        );
        timeline.play();
    }

    private void definirIndicePerformance(Label label, double performance) {
        if (performance >= 0.8) {
            label.setText("Excelente!");
            label.setTextFill(Color.web("#2e7d32"));
        } else if (performance >= 0.6) {
            label.setText("Bom");
            label.setTextFill(Color.web("#3f7bfa"));
        } else {
            label.setText("Precisa Melhorar");
            label.setTextFill(Color.web("#c62828"));
        }
    }

    private void popularCardsDeMaterias() {
        gridMaterias.getChildren().clear();
        int column = 0;
        int row = 0;
        for (String materia : MATERIAS_PADRAO) {
            OptionalDouble mediaMateriaOpt = aluno.getAvaliacoes().stream()
                    .flatMap(a -> a.getNotasDaAvaliacao().stream())
                    .filter(n -> n.getMateria().equalsIgnoreCase(materia))
                    .mapToDouble(Nota::getValor)
                    .average();

            VBox card = criarCardMateria(materia, mediaMateriaOpt.orElse(0.0));
            gridMaterias.add(card, column, row);

            column++;
            if (column > 1) {
                column = 0;
                row++;
            }
        }
    }

    private VBox criarCardMateria(String nomeMateria, double media) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(15));
        card.setStyle("-fx-background-color: white; -fx-background-radius: 8;");
        card.setAlignment(javafx.geometry.Pos.CENTER);
        card.setPrefWidth(180);

        DropShadow shadow = new DropShadow(10, Color.rgb(0,0,0,0.05));
        shadow.setOffsetY(1.0);
        shadow.setRadius(5.0);
        card.setEffect(shadow);

        Label lblNomeMateria = new Label(nomeMateria);
        lblNomeMateria.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        lblNomeMateria.setWrapText(true);
        lblNomeMateria.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        Label lblMedia = new Label(String.format("%.1f", media));
        lblMedia.setFont(Font.font("Segoe UI Semibold", 24));
        lblMedia.setTextFill(Color.web("#3f7bfa"));

        card.getChildren().addAll(lblNomeMateria, lblMedia);
        return card;
    }

    @FXML
    void handleVerDetalhes(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/MinhasNotas.fxml"));
            Parent view = loader.load();
            MinhasNotasController controller = loader.getController();
            controller.inicializarComDados(this.aluno, this.telaPrincipalController);
            btnVerDetalhes.getScene().setRoot(view);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static class PagamentoListCell extends ListCell<PagamentoAluno> {
        private final HBox hbox = new HBox(10);
        private final Label lblData = new Label();
        private final Label lblValor = new Label();
        private final Region region = new Region();

        public PagamentoListCell() {
            super();
            lblData.setFont(Font.font("Segoe UI", 14));
            lblValor.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
            lblValor.setTextFill(Color.web("#2e7d32"));

            HBox.setHgrow(region, Priority.ALWAYS);
            hbox.getChildren().addAll(lblData, region, lblValor);
            hbox.setAlignment(Pos.CENTER_LEFT);
        }

        @Override
        protected void updateItem(PagamentoAluno pagamento, boolean empty) {
            super.updateItem(pagamento, empty);
            if (empty || pagamento == null) {
                setGraphic(null);
            } else {
                DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                lblData.setText("Pagamento em: " + pagamento.getDataPagamento().format(dtf));

                NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
                lblValor.setText(currencyFormat.format(pagamento.getValorPago()));

                setGraphic(hbox);
            }
        }
    }
}