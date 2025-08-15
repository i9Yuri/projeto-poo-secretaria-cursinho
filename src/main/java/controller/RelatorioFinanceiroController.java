package controller;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import model.Gasto;
import model.PagamentoAluno;
import model.PagamentoFuncionario;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import service.FinanceiroService;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class RelatorioFinanceiroController {

    @FXML
    private StackPane rootPane;
    @FXML
    private TableView<PagamentoAluno> tabelaReceitas;
    @FXML
    private TableColumn<PagamentoAluno, LocalDate> colunaDataReceita;
    @FXML
    private TableColumn<PagamentoAluno, String> colunaAlunoReceita;
    @FXML
    private TableColumn<PagamentoAluno, BigDecimal> colunaValorReceita;

    @FXML
    private TableView<Gasto> tabelaDespesas;
    @FXML
    private TableColumn<Gasto, LocalDate> colunaDataDespesa;
    @FXML
    private TableColumn<Gasto, String> colunaDescricaoDespesa;
    @FXML
    private TableColumn<Gasto, BigDecimal> colunaValorDespesa;

    @FXML
    private Label lblTotalReceitas;
    @FXML
    private Label lblTotalDespesas;
    @FXML
    private Label lblSaldoFinal;
    @FXML
    private Button btnExportar;

    private final FinanceiroService financeiroService = FinanceiroService.getInstance();

    @FXML
    public void initialize() {
        configurarTabelas();
        carregarDados();
    }

    private void configurarTabelas() {
        colunaDataReceita.setCellValueFactory(new PropertyValueFactory<>("dataPagamento"));
        colunaAlunoReceita.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getAluno().getNome()));
        colunaValorReceita.setCellValueFactory(new PropertyValueFactory<>("valorPago"));

        colunaDataDespesa.setCellValueFactory(new PropertyValueFactory<>("data"));
        colunaDescricaoDespesa.setCellValueFactory(new PropertyValueFactory<>("descricao"));
        colunaValorDespesa.setCellValueFactory(new PropertyValueFactory<>("valor"));
    }

    private void carregarDados() {
        List<PagamentoAluno> receitas = financeiroService.getTodosPagamentosAlunos();
        tabelaReceitas.setItems(FXCollections.observableArrayList(receitas));

        List<Gasto> despesasGerais = financeiroService.getTodosGastos();
        List<PagamentoFuncionario> salarios = financeiroService.getTodosPagamentosFuncionarios();

        List<Gasto> todasAsDespesas = new ArrayList<>(despesasGerais);
        for (PagamentoFuncionario salario : salarios) {
            todasAsDespesas.add(new Gasto("Salário: " + salario.getFuncionario().getNome(), "Salários", salario.getPagamentoTotal(), salario.getDataPagamento()));
        }
        tabelaDespesas.setItems(FXCollections.observableArrayList(todasAsDespesas));

        calcularTotais(receitas, todasAsDespesas);
    }

    private void calcularTotais(List<PagamentoAluno> receitas, List<Gasto> despesas) {
        BigDecimal totalReceitas = receitas.stream()
                .map(PagamentoAluno::getValorPago)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalDespesas = despesas.stream()
                .map(Gasto::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal saldoFinal = totalReceitas.subtract(totalDespesas);

        lblTotalReceitas.setText(String.format("R$ %.2f", totalReceitas));
        lblTotalDespesas.setText(String.format("R$ %.2f", totalDespesas));
        lblSaldoFinal.setText(String.format("R$ %.2f", saldoFinal));

        if (saldoFinal.compareTo(BigDecimal.ZERO) >= 0) {
            lblSaldoFinal.setTextFill(Color.web("#2e7d32"));
        } else {
            lblSaldoFinal.setTextFill(Color.web("#c62828"));
        }
    }

    @FXML
    void handleExportarExcel(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Arquivo Excel (*.xlsx)", "*.xlsx"));
        fileChooser.setInitialFileName("Relatorio_Financeiro_" + LocalDate.now() + ".xlsx");
        File file = fileChooser.showSaveDialog(btnExportar.getScene().getWindow());

        if (file == null) {
            return;
        }

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            XSSFSheet sheet = workbook.createSheet("Financeiro");
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy");

            int rowNum = 0;
            Row headerReceitas = sheet.createRow(rowNum++);
            headerReceitas.createCell(0).setCellValue("RECEITAS");
            Row headerColsReceitas = sheet.createRow(rowNum++);
            headerColsReceitas.createCell(0).setCellValue("Data");
            headerColsReceitas.createCell(1).setCellValue("Aluno");
            headerColsReceitas.createCell(2).setCellValue("Valor (R$)");

            for (PagamentoAluno receita : tabelaReceitas.getItems()) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(receita.getDataPagamento().format(dtf));
                row.createCell(1).setCellValue(receita.getAluno().getNome());
                row.createCell(2).setCellValue(receita.getValorPago().doubleValue());
            }

            rowNum++;
            Row headerDespesas = sheet.createRow(rowNum++);
            headerDespesas.createCell(0).setCellValue("DESPESAS");
            Row headerColsDespesas = sheet.createRow(rowNum++);
            headerColsDespesas.createCell(0).setCellValue("Data");
            headerColsDespesas.createCell(1).setCellValue("Descrição");
            headerColsDespesas.createCell(2).setCellValue("Valor (R$)");

            for (Gasto despesa : tabelaDespesas.getItems()) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(despesa.getData().format(dtf));
                row.createCell(1).setCellValue(despesa.getDescricao());
                row.createCell(2).setCellValue(despesa.getValor().doubleValue());
            }

            rowNum += 2;
            Row rowTotalReceitas = sheet.createRow(rowNum++);
            rowTotalReceitas.createCell(1).setCellValue("Total Receitas:");
            rowTotalReceitas.createCell(2).setCellValue(lblTotalReceitas.getText());
            Row rowTotalDespesas = sheet.createRow(rowNum++);
            rowTotalDespesas.createCell(1).setCellValue("Total Despesas:");
            rowTotalDespesas.createCell(2).setCellValue(lblTotalDespesas.getText());
            Row rowSaldoFinal = sheet.createRow(rowNum++);
            rowSaldoFinal.createCell(1).setCellValue("Saldo Final:");
            rowSaldoFinal.createCell(2).setCellValue(lblSaldoFinal.getText());

            try (FileOutputStream outputStream = new FileOutputStream(file)) {
                workbook.write(outputStream);
            }

            mostrarDialogoCustomizado("Sucesso", "Relatório exportado com sucesso para:\n" + file.getAbsolutePath());

        } catch (IOException e) {
            e.printStackTrace();
            mostrarDialogoCustomizado("Erro", "Ocorreu um erro ao salvar o arquivo Excel.");
        }
    }

    private void mostrarDialogoCustomizado(String titulo, String mensagem) {
        try {
            Pane background = new Pane();
            background.setStyle("-fx-background-color: rgba(0, 0, 0, 0.4);");
            rootPane.getChildren().get(0).setEffect(new javafx.scene.effect.GaussianBlur(10));

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/DialogoConfirmacao.fxml"));
            VBox dialogPane = loader.load();

            Label lblTitulo = (Label) dialogPane.lookup("#lblTitulo");
            Label lblMensagem = (Label) dialogPane.lookup("#lblMensagem");
            Button btnConfirmar = (Button) dialogPane.lookup("#btnConfirmar");
            Button btnCancelar = (Button) dialogPane.lookup("#btnCancelar");

            lblTitulo.setText(titulo);
            lblMensagem.setText(mensagem);
            btnCancelar.setVisible(false);
            btnCancelar.setManaged(false);

            Runnable closeDialog = () -> {
                rootPane.getChildren().get(0).setEffect(null);
                rootPane.getChildren().removeAll(background, dialogPane);
            };
            btnConfirmar.setOnAction(e -> closeDialog.run());

            rootPane.getChildren().addAll(background, dialogPane);
            StackPane.setAlignment(dialogPane, Pos.CENTER);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}