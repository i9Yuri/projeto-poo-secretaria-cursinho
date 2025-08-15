package controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;
import javafx.stage.FileChooser;
import model.Professor;
import service.ProfessorService;
import service.UsuarioService;

import java.io.File;
import java.io.IOException;

public class GerenciarProfessoresController {

    @FXML
    private StackPane rootPane;
    @FXML
    private FlowPane professorGrid;
    @FXML
    private VBox gridContainer;
    @FXML
    private VBox formContainer;
    @FXML
    private Label lblTituloFormulario;
    @FXML
    private TextField txtNome, txtEspecialidade, txtHorarios, txtContato, txtCaminhoFoto, txtLogin;
    @FXML
    private PasswordField txtSenha;
    @FXML
    private Label lblMensagem;
    @FXML
    private VBox acessoContainer;

    private final ProfessorService professorService = ProfessorService.getInstance();
    private final UsuarioService usuarioService = UsuarioService.getInstance();
    private Professor professorSelecionado = null;

    @FXML
    public void initialize() {
        carregarGridProfessores();
    }

    private void carregarGridProfessores() {
        professorGrid.getChildren().clear();
        for (Professor professor : professorService.getTodosProfessores()) {
            professorGrid.getChildren().add(criarCardProfessor(professor));
        }
    }

    private Node criarCardProfessor(Professor professor) {
        VBox cardRoot = new VBox(5);
        cardRoot.setPrefSize(150, 230);
        cardRoot.setAlignment(Pos.TOP_CENTER);
        cardRoot.setStyle("-fx-background-color: white; -fx-background-radius: 10;");
        cardRoot.setPadding(new Insets(15));

        DropShadow shadow = new DropShadow(8, Color.rgb(0, 0, 0, 0.15));
        cardRoot.setEffect(shadow);

        Node professorIcon = createProfessorIcon(professor);
        Label nameLabel = new Label(professor.getNome());
        Label especialidadeLabel = new Label(professor.getEspecialidade());

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button btnEditar = new Button("Editar Professor");
        btnEditar.setStyle("-fx-background-color: #e0e0e0; -fx-background-radius: 8;");
        btnEditar.setPrefWidth(120);
        btnEditar.setOnAction(e -> handleShowFormularioEditar(professor));

        Button btnExcluir = new Button("Excluir Professor");
        btnExcluir.setStyle("-fx-background-color: #e0e0e0; -fx-background-radius: 8;");
        btnExcluir.setPrefWidth(120);
        btnExcluir.setOnAction(e -> handleExcluirProfessor(professor));

        VBox buttonsBox = new VBox(5, btnEditar, btnExcluir);
        buttonsBox.setAlignment(Pos.CENTER);

        cardRoot.getChildren().addAll(professorIcon, nameLabel, especialidadeLabel, spacer, buttonsBox);

        return cardRoot;
    }

    private Node createProfessorIcon(Professor professor) {
        String caminhoFoto = professor.getCaminhoFoto();
        if (caminhoFoto != null && !caminhoFoto.isEmpty()) {
            try {
                ImageView foto = new ImageView(new Image("file:" + caminhoFoto, 80, 80, false, true));
                foto.setClip(new Circle(40, 40, 40));
                return foto;
            } catch (Exception e) {
            }
        }

        Circle circle = new Circle(40, Color.LIGHTGRAY);
        SVGPath icon = new SVGPath();
        icon.setContent("M12,3L1,9L12,15L23,9L12,3M5,10.2L12,14.4L19,10.2L12,6L5,10.2M5,13.45V17.55L12,21.75L19,17.55V13.45L12,17.65L5,13.45Z");
        icon.setFill(Color.WHITE);
        return new StackPane(circle, icon);
    }

    @FXML
    private void handleSelecionarFoto(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Selecionar Foto do Professor");
        FileChooser.ExtensionFilter imageFilter = new FileChooser.ExtensionFilter("Arquivos de Imagem", "*.jpg", "*.jpeg", "*.png", "*.gif");
        fileChooser.getExtensionFilters().add(imageFilter);
        File selectedFile = fileChooser.showOpenDialog(rootPane.getScene().getWindow());
        if (selectedFile != null) {
            txtCaminhoFoto.setText(selectedFile.getAbsolutePath());
        }
    }

    @FXML
    void handleShowFormularioNovo() {
        professorSelecionado = null;
        limparCamposFormulario();
        lblTituloFormulario.setText("Registrar Novo Professor");
        txtLogin.setDisable(false);
        txtSenha.setPromptText("Senha (obrigatório)");
        formContainer.setVisible(true);
        gridContainer.setEffect(new javafx.scene.effect.GaussianBlur(10));
        setBotaoVoltarVisivel(false);
    }

    void handleShowFormularioEditar(Professor professor) {
        professorSelecionado = professor;
        lblTituloFormulario.setText("Editar Professor");
        txtNome.setText(professor.getNome());
        txtEspecialidade.setText(professor.getEspecialidade());
        txtHorarios.setText(professor.getHorariosAula());
        txtContato.setText(professor.getContato());
        txtCaminhoFoto.setText(professor.getCaminhoFoto());
        txtLogin.setText(professor.getLogin());
        txtLogin.setDisable(true);
        txtSenha.setPromptText("Deixe em branco para não alterar");
        formContainer.setVisible(true);
        gridContainer.setEffect(new javafx.scene.effect.GaussianBlur(10));
        setBotaoVoltarVisivel(false);
    }

    @FXML
    void handleCancelarFormulario(ActionEvent event) {
        formContainer.setVisible(false);
        gridContainer.setEffect(null);
        limparCamposFormulario();
        setBotaoVoltarVisivel(true);
    }

    void handleExcluirProfessor(Professor professor) {
        try {
            setBotaoVoltarVisivel(false);
            Pane background = new Pane();
            background.setStyle("-fx-background-color: rgba(0, 0, 0, 0.4);");
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/DialogoConfirmacao.fxml"));
            VBox dialogPane = (VBox) loader.load();
            StackPane.setAlignment(dialogPane, Pos.CENTER);
            ((Label) dialogPane.lookup("#lblTitulo")).setText("Excluir Professor");
            ((Label) dialogPane.lookup("#lblMensagem")).setText("Tem certeza que deseja excluir o professor " + professor.getNome() + "?");
            Runnable closeDialog = () -> {
                gridContainer.setEffect(null);
                rootPane.getChildren().removeAll(background, dialogPane);
                setBotaoVoltarVisivel(true);
            };
            ((Button) dialogPane.lookup("#btnConfirmar")).setOnAction(e -> {
                professorService.removerProfessor(professor);
                carregarGridProfessores();
                closeDialog.run();
            });
            ((Button) dialogPane.lookup("#btnCancelar")).setOnAction(e -> closeDialog.run());
            gridContainer.setEffect(new javafx.scene.effect.GaussianBlur(10));
            rootPane.getChildren().addAll(background, dialogPane);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void handleSalvarProfessor(ActionEvent event) {
        String nome = txtNome.getText();
        String especialidade = txtEspecialidade.getText();
        if (nome.isEmpty() || especialidade.isEmpty()) {
            lblMensagem.setText("Nome e Especialidade são obrigatórios.");
            return;
        }
        if (professorSelecionado == null) {
            String login = txtLogin.getText();
            String senha = txtSenha.getText();
            if (login == null || login.isEmpty() || senha == null || senha.isEmpty()) {
                lblMensagem.setText("Login e Senha são obrigatórios para novos professores.");
                return;
            }
            Professor novoProfessor = new Professor(nome, especialidade, txtHorarios.getText(), txtContato.getText());
            novoProfessor.setLogin(login);
            novoProfessor.setCaminhoFoto(txtCaminhoFoto.getText());
            boolean sucesso = professorService.registrarProfessor(novoProfessor, senha);
            if(!sucesso) {
                lblMensagem.setText("Erro: O login '" + login + "' já está em uso.");
                return;
            }
        } else {
            professorSelecionado.setNome(nome);
            professorSelecionado.setEspecialidade(especialidade);
            professorSelecionado.setHorariosAula(txtHorarios.getText());
            professorSelecionado.setContato(txtContato.getText());
            professorSelecionado.setCaminhoFoto(txtCaminhoFoto.getText());
            professorService.atualizarProfessor(professorSelecionado);
            String novaSenha = txtSenha.getText();
            String loginDoProfessor = professorSelecionado.getLogin();
            if (novaSenha != null && !novaSenha.isEmpty()) {
                if (loginDoProfessor != null && !loginDoProfessor.isEmpty()) {
                    usuarioService.atualizarSenha(loginDoProfessor, novaSenha);
                } else {
                    lblMensagem.setText("Não é possível alterar a senha. Professor sem login associado.");
                    return;
                }
            }
        }
        carregarGridProfessores();
        handleCancelarFormulario(null);
    }

    private void limparCamposFormulario() {
        txtNome.clear();
        txtEspecialidade.clear();
        txtHorarios.clear();
        txtContato.clear();
        txtCaminhoFoto.clear();
        txtLogin.clear();
        txtSenha.clear();
        lblMensagem.setText("");
        professorSelecionado = null;
    }

    private void setBotaoVoltarVisivel(boolean visivel) {
        if(rootPane.getScene() == null) return;
        Node sceneRoot = rootPane.getScene().getRoot();
        if(sceneRoot instanceof BorderPane) {
            Node topNode = ((BorderPane) sceneRoot).getTop();
            if (topNode != null) {
                Button btnVoltar = (Button) topNode.lookup("#btnVoltar");
                if (btnVoltar != null) {
                    btnVoltar.setVisible(visivel);
                }
            }
        }
    }
}