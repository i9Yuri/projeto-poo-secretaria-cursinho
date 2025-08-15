package controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import model.Aluno;
import model.Avaliacao;
import model.Nota;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class MinhasNotasController {

    @FXML
    private VBox avaliacoesContainer;
    @FXML
    private Label lblNomeAluno;
    @FXML
    private Button btnVoltar;

    private Aluno aluno;
    private TelaPrincipalController telaPrincipalController;
    private final List<String> MATERIAS_PADRAO = Arrays.asList("Redação", "Linguagens", "Ciências Humanas", "Ciências da Natureza", "Matemática");

    public void inicializarComDados(Aluno aluno, TelaPrincipalController telaPrincipalController) {
        this.aluno = aluno;
        this.telaPrincipalController = telaPrincipalController;

        if (aluno != null) {
            lblNomeAluno.setText("Boletim de: " + aluno.getNome());
            construirBlocosDeAvaliacao();
        }
    }

    private void construirBlocosDeAvaliacao() {
        avaliacoesContainer.getChildren().clear();
        if (aluno.getAvaliacoes() == null) return;

        aluno.getAvaliacoes().sort((a1, a2) -> a2.getData().compareTo(a1.getData()));

        for (Avaliacao avaliacao : aluno.getAvaliacoes()) {
            TitledPane bloco = criarBlocoAvaliacao(avaliacao);
            avaliacoesContainer.getChildren().add(bloco);
        }
    }

    private TitledPane criarBlocoAvaliacao(Avaliacao avaliacao) {
        TitledPane titledPane = new TitledPane();
        titledPane.setText(avaliacao.getNome());
        titledPane.setExpanded(true);
        titledPane.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 12 12 0 0;");

        GridPane grid = new GridPane();
        grid.setVgap(10);
        grid.setHgap(10);
        grid.setPadding(new Insets(20));
        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPrefWidth(150);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(col1, col2);

        for (int i = 0; i < MATERIAS_PADRAO.size(); i++) {
            String materia = MATERIAS_PADRAO.get(i);
            Label lblMateria = new Label(materia);
            lblMateria.setStyle("-fx-text-fill: black; -fx-font-weight: bold;");

            TextField txtNota = new TextField();
            txtNota.setStyle("-fx-background-radius: 8;");
            txtNota.setEditable(false);

            Optional<Nota> notaExistente = avaliacao.getNotasDaAvaliacao().stream()
                    .filter(n -> n.getMateria().equalsIgnoreCase(materia))
                    .findFirst();

            if (notaExistente.isPresent()) {
                txtNota.setText(String.valueOf(notaExistente.get().getValor()));
            } else {
                txtNota.setText(" - ");
            }

            grid.add(lblMateria, 0, i);
            grid.add(txtNota, 1, i);
        }

        VBox content = new VBox(20, grid);
        content.setAlignment(Pos.CENTER);
        content.setStyle("-fx-background-color: white; -fx-background-radius: 0 0 12 12;");

        titledPane.setContent(content);
        return titledPane;
    }

    @FXML
    void handleVoltar(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/DashboardAluno.fxml"));
            Parent view = loader.load();
            DashboardAlunoController controller = loader.getController();
            controller.inicializarComDados(this.aluno, this.telaPrincipalController);
            btnVoltar.getScene().setRoot(view);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}