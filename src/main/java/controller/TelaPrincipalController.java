package controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import model.Aluno;
import model.Cargo;
import model.Detalhavel;
import model.Usuario;
import service.AlunoService;
import service.ProfessorService;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

public class TelaPrincipalController {

    private Usuario usuarioLogado;
    private Aluno alunoLogado;
    private final Stack<Node> historicoDeTelas = new Stack<>();

    @FXML
    private BorderPane mainBorderPane;
    @FXML
    private StackPane contentPane;
    @FXML
    private VBox menuContainer;
    @FXML
    private Label lblTituloCargo;
    @FXML
    private Button btnVoltar;

    @FXML
    private Button btnFinanceiro;
    @FXML
    private Button btnGerenciarAlunos;
    @FXML
    private Button btnGerenciarProfessores;
    @FXML
    private Button btnMeuDesempenho;
    @FXML
    private Button btnLogout;
    @FXML
    private Button btnLancarNotas;
    @FXML
    private Button btnRelatorioFinanceiro;

    @FXML
    public void initialize() {
        btnVoltar.setVisible(false);
    }

    public void inicializarComDados(Usuario usuario) {
        this.usuarioLogado = usuario;
        List<Button> botoesParaRemover = new ArrayList<>();
        String cargo = "";

        switch (usuario.getCargo()) {
            case DIRETOR:
                cargo = "Diretor";
                botoesParaRemover.add(btnMeuDesempenho);

                Button btnRelatorioConsole = new Button("Relatório de Pessoas");
                btnRelatorioConsole.setAlignment(javafx.geometry.Pos.BASELINE_LEFT);
                btnRelatorioConsole.setGraphicTextGap(15.0);
                btnRelatorioConsole.setMaxWidth(Double.MAX_VALUE);
                btnRelatorioConsole.setStyle("-fx-background-color: #ffffff; -fx-border-color: #e0e0e0; -fx-background-radius: 8; -fx-border-radius: 8;");
                btnRelatorioConsole.setFont(new Font("Segoe UI Semibold", 14.0));

                SVGPath icon = new SVGPath();
                icon.setContent("M21,17H3V5H21M21,3H3A2,2 0 0,0 1,5V17A2,2 0 0,0 3,19H21A2,2 0 0,0 23,17V5A2,2 0 0,0 21,3M5,15H19V13H5M5,11H19V9H5M5,7H19V5H5");
                btnRelatorioConsole.setGraphic(icon);

                btnRelatorioConsole.setOnAction(e -> handleGerarRelatorioPessoas());
                menuContainer.getChildren().add(btnRelatorioConsole);
                break;
            case SECRETARIA:
                cargo = "Secretaria";
                botoesParaRemover.add(btnMeuDesempenho);
                botoesParaRemover.add(btnLancarNotas);
                break;
            case PROFESSOR:
                abrirTelaLancarNotas();
                return;
            case ALUNO:
                this.alunoLogado = AlunoService.getInstance().buscarAlunoPorLogin(usuario.getLogin());
                abrirTelaDesempenhoAluno();
                return;
        }

        lblTituloCargo.setText(cargo);
        menuContainer.getChildren().removeAll(botoesParaRemover);
    }

    private void abrirTelaLancarNotas() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/LancarNotas.fxml"));
            Parent view = loader.load();
            LancarNotasController controller = loader.getController();
            controller.inicializarComDados(usuarioLogado);
            mainBorderPane.setCenter(view);
            mainBorderPane.setTop(null);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void abrirTelaDesempenhoAluno() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/DashboardAluno.fxml"));
            Parent view = loader.load();
            DashboardAlunoController controller = loader.getController();
            controller.inicializarComDados(alunoLogado, this);
            mainBorderPane.setCenter(view);
            mainBorderPane.setTop(null);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void navigateTo(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent view = loader.load();

            Object controller = loader.getController();
            if (controller instanceof GerenciarAlunosController) {
                ((GerenciarAlunosController) controller).setUsuarioLogado(this.usuarioLogado);
            }
            if (controller instanceof LancarNotasController) {
                LancarNotasController lancarNotasController = (LancarNotasController) controller;
                lancarNotasController.inicializarComDados(this.usuarioLogado);
                lancarNotasController.setNavegacaoExterna(true);
            }
            if (controller instanceof MinhasNotasController) {
                ((MinhasNotasController) controller).inicializarComDados(this.alunoLogado, this);
            }

            historicoDeTelas.push(contentPane.getChildren().get(0));
            contentPane.getChildren().setAll(view);
            btnVoltar.setVisible(true);
        } catch (IOException e) {
            System.out.println("Erro ao carregar a view: " + fxmlPath);
            e.printStackTrace();
        }
    }

    @FXML
    void handleVoltar(ActionEvent event) {
        if (!historicoDeTelas.isEmpty()) {
            Node telaAnterior = historicoDeTelas.pop();
            contentPane.getChildren().setAll(telaAnterior);
            btnVoltar.setVisible(!historicoDeTelas.isEmpty());
        }
    }

    private void handleGerarRelatorioPessoas() {
        List<Detalhavel> listaDePessoas = new ArrayList<>();
        listaDePessoas.addAll(AlunoService.getInstance().getTodosAlunos());
        listaDePessoas.addAll(ProfessorService.getInstance().getTodosProfessores());

        System.out.println("--- Relatório de Pessoas Registradas ---");
        for (Detalhavel item : listaDePessoas) {
            System.out.println(item.getDetalhes());
        }
        System.out.println("----------------------------------------");
    }

    @FXML
    void handleLancarNotas(ActionEvent event) {
        navigateTo("/view/LancarNotas.fxml");
    }

    @FXML
    void handleMeuDesempenho(ActionEvent event) {
        navigateTo("/view/DashboardAluno.fxml");
    }

    @FXML
    void handleGerenciarProfessores(ActionEvent event) {
        navigateTo("/view/GerenciarProfessores.fxml");
    }

    @FXML
    void handleGerenciarAlunos(ActionEvent event) {
        navigateTo("/view/GerenciarAlunos.fxml");
    }

    @FXML
    void handleFinanceiro(ActionEvent event) {
        navigateTo("/view/Financeiro.fxml");
    }



    @FXML
    void handleRelatorioFinanceiro(ActionEvent event) {
        navigateTo("/view/RelatorioFinanceiro.fxml");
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
}