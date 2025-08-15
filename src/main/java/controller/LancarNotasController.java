package controller;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import model.*;
import service.AlunoService;
import service.ProfessorService;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.UnaryOperator;

public class LancarNotasController {

    @FXML
    private StackPane rootPane;
    @FXML
    private BorderPane gridContainer;
    @FXML
    private FlowPane studentGrid;
    @FXML
    private VBox detailsContainer;
    @FXML
    private Label lblNomeAluno;
    @FXML
    private VBox avaliacoesContainer;
    @FXML
    private TableView<HistoricoAlteracao> tabelaHistorico;
    @FXML
    private TableColumn<HistoricoAlteracao, LocalDate> colunaData;
    @FXML
    private TableColumn<HistoricoAlteracao, String> colunaDisciplinaHist;
    @FXML
    private TableColumn<HistoricoAlteracao, Double> colunaNotaAntiga;
    @FXML
    private TableColumn<HistoricoAlteracao, Double> colunaNotaNova;
    @FXML
    private TableColumn<HistoricoAlteracao, String> colunaAutor;
    @FXML
    private Button btnVoltar;
    @FXML
    private Button btnLogout;

    private final AlunoService alunoService = AlunoService.getInstance();
    private final ProfessorService professorService = ProfessorService.getInstance();
    private Aluno alunoSelecionado;
    private Usuario usuarioLogado;
    private Professor professorLogado;
    private final List<String> MATERIAS_PADRAO = Arrays.asList("Redação", "Linguagens", "Ciências Humanas", "Ciências da Natureza", "Matemática");

    public void inicializarComDados(Usuario usuario) {
        this.usuarioLogado = usuario;
        if (usuario.getCargo() == Cargo.PROFESSOR) {
            this.professorLogado = professorService.getTodosProfessores().stream()
                    .filter(p -> p.getLogin() != null && p.getLogin().equals(usuario.getLogin()))
                    .findFirst().orElse(null);
        }
    }

    public void setNavegacaoExterna(boolean externa) {
        btnVoltar.setVisible(!externa);
        btnVoltar.setManaged(!externa);
    }

    @FXML
    public void initialize() {
        carregarGridAlunos();
        setupTabelaHistorico();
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

    @FXML
    void handleVoltar(ActionEvent event) {
        detailsContainer.setVisible(false);
        detailsContainer.setManaged(false);
        gridContainer.setVisible(true);
        gridContainer.setManaged(true);
    }

    private void carregarGridAlunos() {
        studentGrid.getChildren().clear();
        for (Aluno aluno : alunoService.getTodosAlunos()) {
            studentGrid.getChildren().add(criarCardAluno(aluno));
        }
    }

    private Node criarCardAluno(Aluno aluno) {
        VBox card = new VBox(5);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(10));
        card.setPrefSize(150, 180);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-cursor: hand;");
        card.setEffect(new DropShadow(8, Color.rgb(0, 0, 0, 0.15)));
        Label nameLabel = new Label(aluno.getNome());
        nameLabel.setFont(new Font("Segoe UI Bold", 14));
        Label courseLabel = new Label(aluno.getCurso());
        courseLabel.setFont(new Font("Segoe UI", 12));
        card.getChildren().addAll(createAlunoIcon(aluno.getCaminhoFoto()), nameLabel, courseLabel);
        card.setOnMouseClicked(event -> mostrarDetalhesAluno(aluno));
        return card;
    }

    private Node createAlunoIcon(String caminhoFoto) {
        StackPane iconPane = new StackPane();
        if (caminhoFoto != null && !caminhoFoto.isEmpty()) {
            try {
                ImageView foto = new ImageView(new Image("file:" + caminhoFoto, 80, 80, false, true));
                foto.setClip(new Circle(40, 40, 40));
                iconPane.getChildren().add(foto);
                return iconPane;
            } catch (Exception e) {}
        }
        Circle circle = new Circle(40, Color.LIGHTGRAY);
        SVGPath userIcon = new SVGPath();
        userIcon.setContent("M12,4A4,4 0 0,1 16,8A4,4 0 0,1 12,12A4,4 0 0,1 8,8A4,4 0 0,1 12,4M12,14C16.42,14 20,15.79 20,18V20H4V18C4,15.79 7.58,14 12,14Z");
        iconPane.getChildren().addAll(circle, userIcon);
        return iconPane;
    }

    private void mostrarDetalhesAluno(Aluno aluno) {
        alunoSelecionado = aluno;
        lblNomeAluno.setText("Boletim de: " + aluno.getNome());
        construirBlocosDeAvaliacao();
        refreshTabelaHistorico();
        gridContainer.setVisible(false);
        gridContainer.setManaged(false);
        detailsContainer.setVisible(true);
        detailsContainer.setManaged(true);
    }

    private void construirBlocosDeAvaliacao() {
        avaliacoesContainer.getChildren().clear();
        alunoSelecionado.getAvaliacoes().sort((a1, a2) -> a2.getData().compareTo(a1.getData()));

        for (Avaliacao avaliacao : alunoSelecionado.getAvaliacoes()) {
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

        boolean isNew = avaliacao.getNotasDaAvaliacao().isEmpty();

        UnaryOperator<TextFormatter.Change> filter = change -> {
            String newText = change.getControlNewText();
            if (newText.isEmpty()) {
                return change;
            }
            try {
                double value = Double.parseDouble(newText);
                if (value >= 0 && value <= 1000) {
                    return change;
                }
            } catch (NumberFormatException e) {
                return null;
            }
            return null;
        };

        for (int i = 0; i < MATERIAS_PADRAO.size(); i++) {
            String materia = MATERIAS_PADRAO.get(i);
            Label lblMateria = new Label(materia);
            lblMateria.setStyle("-fx-text-fill: black; -fx-font-weight: bold;");

            TextField txtNota = new TextField();
            txtNota.setStyle("-fx-background-radius: 8;");
            txtNota.setTextFormatter(new TextFormatter<>(filter));

            Optional<Nota> notaExistente = avaliacao.getNotasDaAvaliacao().stream()
                    .filter(n -> n.getMateria().equalsIgnoreCase(materia))
                    .findFirst();
            notaExistente.ifPresent(nota -> txtNota.setText(String.valueOf(nota.getValor())));

            if (!isNew) {
                txtNota.setEditable(false);
            }

            if (usuarioLogado.getCargo() == Cargo.PROFESSOR && professorLogado != null) {
                if (!professorLogado.getEspecialidade().equalsIgnoreCase(materia) && !professorLogado.getEspecialidade().equalsIgnoreCase("Todas")) {
                    txtNota.setEditable(false);
                }
            }
            grid.add(lblMateria, 0, i);
            grid.add(txtNota, 1, i);
        }

        HBox buttonPane = new HBox(10);
        buttonPane.setAlignment(Pos.CENTER);

        Button btnSalvar = new Button("Salvar Alterações");
        btnSalvar.setStyle("-fx-background-color: #3f7bfa; -fx-text-fill: white; -fx-background-radius: 8;");
        btnSalvar.setOnAction(event -> {
            handleSalvarBloco(avaliacao, grid);
            construirBlocosDeAvaliacao();
        });

        Button btnCancelar = new Button("Cancelar");
        btnCancelar.setStyle("-fx-background-color: #e0e0e0; -fx-background-radius: 8;");

        if (isNew) {
            btnCancelar.setOnAction(event -> handleExcluirBloco(avaliacao, true));
            buttonPane.getChildren().addAll(btnSalvar, btnCancelar);
        } else {
            Button btnEditar = new Button("Editar");
            btnEditar.setStyle("-fx-background-color: #e0e0e0; -fx-background-radius: 8;");

            Button btnExcluir = new Button("Excluir Bloco");
            btnExcluir.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-background-radius: 8;");

            btnCancelar.setOnAction(event -> construirBlocosDeAvaliacao());

            btnEditar.setOnAction(event -> {
                for (Node node : grid.getChildren()) {
                    if (node instanceof TextField) {
                        TextField txtNota = (TextField) node;
                        int rowIndex = GridPane.getRowIndex(node);
                        String materia = MATERIAS_PADRAO.get(rowIndex);

                        boolean podeEditar = true;
                        if (usuarioLogado.getCargo() == Cargo.PROFESSOR && professorLogado != null) {
                            if (!professorLogado.getEspecialidade().equalsIgnoreCase(materia) && !professorLogado.getEspecialidade().equalsIgnoreCase("Todas")) {
                                podeEditar = false;
                            }
                        }
                        if (podeEditar) {
                            txtNota.setEditable(true);
                        }
                    }
                }
                buttonPane.getChildren().clear();
                buttonPane.getChildren().addAll(btnSalvar, btnCancelar);
            });

            btnExcluir.setOnAction(event -> handleExcluirBloco(avaliacao, false));
            buttonPane.getChildren().addAll(btnEditar, btnExcluir);
        }

        VBox content = new VBox(20, grid, buttonPane);
        content.setAlignment(Pos.CENTER);
        content.setStyle("-fx-background-color: white; -fx-background-radius: 0 0 12 12;");

        titledPane.setContent(content);
        return titledPane;
    }

    private void handleExcluirBloco(Avaliacao avaliacao, boolean silencioso) {
        if (silencioso) {
            alunoSelecionado.getAvaliacoes().remove(avaliacao);
            alunoService.atualizarAluno(alunoSelecionado);
            construirBlocosDeAvaliacao();
            return;
        }

        try {
            Pane background = new Pane();
            background.setStyle("-fx-background-color: rgba(0, 0, 0, 0.4);");
            detailsContainer.setEffect(new javafx.scene.effect.GaussianBlur(10));

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/DialogoConfirmacao.fxml"));
            VBox dialogPane = loader.load();
            StackPane.setAlignment(dialogPane, Pos.CENTER);

            ((Label) dialogPane.lookup("#lblTitulo")).setText("Excluir Avaliação");
            ((Label) dialogPane.lookup("#lblMensagem")).setText("Tem certeza que deseja excluir o bloco '" + avaliacao.getNome() + "'?\nTodas as notas associadas serão perdidas.");

            Runnable closeDialog = () -> {
                detailsContainer.setEffect(null);
                rootPane.getChildren().removeAll(background, dialogPane);
            };

            ((Button) dialogPane.lookup("#btnConfirmar")).setOnAction(e -> {
                alunoSelecionado.getAvaliacoes().remove(avaliacao);
                alunoService.atualizarAluno(alunoSelecionado);
                construirBlocosDeAvaliacao();
                closeDialog.run();
            });

            ((Button) dialogPane.lookup("#btnCancelar")).setOnAction(e -> closeDialog.run());

            rootPane.getChildren().addAll(background, dialogPane);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void handleSalvarBloco(Avaliacao avaliacao, GridPane grid) {
        AtomicBoolean mudancaFeita = new AtomicBoolean(false);
        for (Node node : grid.getChildren()) {
            if (node instanceof TextField) {
                int rowIndex = GridPane.getRowIndex(node);
                String materia = MATERIAS_PADRAO.get(rowIndex);
                TextField txtNota = (TextField) node;

                if (!txtNota.isEditable()) continue;

                double notaAntiga = avaliacao.getNotasDaAvaliacao().stream()
                        .filter(n -> n.getMateria().equalsIgnoreCase(materia))
                        .map(Nota::getValor).findFirst().orElse(0.0);

                double notaNova;
                try {
                    notaNova = txtNota.getText().isEmpty() ? 0.0 : Double.parseDouble(txtNota.getText());
                } catch (NumberFormatException e) {
                    showAlert("Erro", "Valor inválido para a matéria " + materia);
                    continue;
                }

                if (notaNova < 0 || notaNova > 1000) {
                    showAlert("Erro de Validação", "A nota para " + materia + " deve estar entre 0 e 1000.");
                    continue;
                }

                if (notaNova != notaAntiga) {
                    mudancaFeita.set(true);
                    HistoricoAlteracao hist = new HistoricoAlteracao(LocalDate.now(), materia, notaAntiga, notaNova, usuarioLogado.getLogin());
                    alunoSelecionado.getHistorico().add(hist);

                    Optional<Nota> notaExistenteOpt = avaliacao.getNotasDaAvaliacao().stream().filter(n -> n.getMateria().equalsIgnoreCase(materia)).findFirst();
                    if (notaExistenteOpt.isPresent()) {
                        notaExistenteOpt.get().setValor(notaNova);
                    } else {
                        avaliacao.getNotasDaAvaliacao().add(new Nota(null, materia, notaNova));
                    }
                }
            }
        }

        if (mudancaFeita.get()) {
            alunoService.atualizarAluno(alunoSelecionado);
            refreshTabelaHistorico();
        }
    }

    private void setupTabelaHistorico() {
        colunaData.setCellValueFactory(new PropertyValueFactory<>("dataAlteracao"));
        colunaDisciplinaHist.setCellValueFactory(new PropertyValueFactory<>("disciplina"));
        colunaNotaAntiga.setCellValueFactory(new PropertyValueFactory<>("notaAntiga"));
        colunaNotaNova.setCellValueFactory(new PropertyValueFactory<>("notaNova"));
        colunaAutor.setCellValueFactory(new PropertyValueFactory<>("autorAlteracao"));
    }

    private void refreshTabelaHistorico() {
        if (alunoSelecionado != null) {
            tabelaHistorico.setItems(FXCollections.observableArrayList(alunoSelecionado.getHistorico()));
        }
    }

    @FXML
    void handleAdicionarAvaliacao(ActionEvent event) {
        try {
            Pane background = new Pane();
            background.setStyle("-fx-background-color: rgba(0, 0, 0, 0.4);");
            detailsContainer.setEffect(new javafx.scene.effect.GaussianBlur(10));

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/DialogoInput.fxml"));
            VBox dialogPane = loader.load();
            DialogoInputController controller = loader.getController();

            controller.lblTitulo.setText("Nova Avaliação");
            controller.lblMensagem.setText("Digite um nome para o novo bloco de avaliação:");
            controller.setPromptText("Simulado - " + LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM")));

            Runnable closeDialog = () -> {
                detailsContainer.setEffect(null);
                rootPane.getChildren().removeAll(background, dialogPane);
            };

            controller.btnConfirmar.setOnAction(e -> {
                String nome = controller.getResult();
                if (nome != null && !nome.isEmpty()) {
                    Avaliacao novaAvaliacao = new Avaliacao(nome, LocalDate.now());
                    alunoSelecionado.getAvaliacoes().add(novaAvaliacao);
                    alunoService.atualizarAluno(alunoSelecionado);
                    construirBlocosDeAvaliacao();
                }
                closeDialog.run();
            });

            controller.btnCancelar.setOnAction(e -> closeDialog.run());

            rootPane.getChildren().addAll(background, dialogPane);
            StackPane.setAlignment(dialogPane, Pos.CENTER);

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erro", "Não foi possível abrir o diálogo de nova avaliação.");
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}