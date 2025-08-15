package controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FinanceiroController {

    @FXML
    private StackPane contentPane;
    @FXML
    private Button btnGastos;
    @FXML
    private Button btnPagamentosAlunos;
    @FXML
    private Button btnPagamentosFuncionarios;

    private final Map<String, Node> views = new HashMap<>();
    private List<Button> navButtons;

    @FXML
    public void initialize() {
        try {
            views.put("gastos", FXMLLoader.load(getClass().getResource("/view/RegistrarGastos.fxml")));
            views.put("alunos", FXMLLoader.load(getClass().getResource("/view/PagamentosAlunos.fxml")));
            views.put("funcionarios", FXMLLoader.load(getClass().getResource("/view/PagamentosFuncionarios.fxml")));
        } catch (IOException e) {
            e.printStackTrace();
        }

        navButtons = List.of(btnGastos, btnPagamentosAlunos, btnPagamentosFuncionarios);

        contentPane.getChildren().setAll(views.get("gastos"));
        setActiveButton(btnGastos);
    }

    @FXML
    void showGastos(ActionEvent event) {
        contentPane.getChildren().setAll(views.get("gastos"));
        setActiveButton(btnGastos);
    }

    @FXML
    void showPagamentosAlunos(ActionEvent event) {
        contentPane.getChildren().setAll(views.get("alunos"));
        setActiveButton(btnPagamentosAlunos);
    }

    @FXML
    void showPagamentosFuncionarios(ActionEvent event) {
        contentPane.getChildren().setAll(views.get("funcionarios"));
        setActiveButton(btnPagamentosFuncionarios);
    }

    private void setActiveButton(Button selectedButton) {
        for (Button button : navButtons) {
            if (button.equals(selectedButton)) {
                button.setStyle("-fx-background-color: #3f7bfa; -fx-text-fill: white; -fx-background-radius: 8;");
            } else {
                button.setStyle("-fx-background-color: #e0e0e0; -fx-text-fill: black; -fx-background-radius: 8;");
            }
        }
    }
}