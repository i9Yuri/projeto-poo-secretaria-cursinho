package controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Font;
import javafx.stage.FileChooser;
import model.Aluno;
import model.Cargo;
import model.Usuario;
import service.AlunoService;
import service.UsuarioService;

import java.io.File;
import java.io.IOException;

public class GerenciarAlunosController {

    @FXML
    private StackPane rootPane;
    @FXML
    private FlowPane studentGrid;
    @FXML
    private VBox gridContainer;
    @FXML
    private VBox formContainer;
    @FXML
    private VBox acessoContainer;
    @FXML
    private Label lblTituloFormulario;
    @FXML
    private TextField txtNome, txtEndereco, txtCurso, txtLoginAluno, txtCaminhoFoto;
    @FXML
    private PasswordField txtSenhaAluno;
    @FXML
    private DatePicker dpDataNascimento;
    @FXML
    private Label lblMensagem;

    private final AlunoService alunoService = AlunoService.getInstance();
    private final UsuarioService usuarioService = UsuarioService.getInstance();
    private Aluno alunoSelecionado = null;
    private Usuario usuarioLogado;

    public void setUsuarioLogado(Usuario usuario) {
        this.usuarioLogado = usuario;
    }

    @FXML
    public void initialize() {
        carregarGridAlunos();
    }

    private void carregarGridAlunos() {
        studentGrid.getChildren().clear();
        for (Aluno aluno : alunoService.getTodosAlunos()) {
            studentGrid.getChildren().add(criarCardAluno(aluno));
        }
    }

    private Node criarCardAluno(Aluno aluno) {
        VBox cardRoot = new VBox(5);
        cardRoot.setPrefSize(150, 230);
        cardRoot.setAlignment(Pos.TOP_CENTER);
        cardRoot.setStyle("-fx-background-color: white; -fx-background-radius: 10;");
        cardRoot.setPadding(new Insets(15));

        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.rgb(0, 0, 0, 0.15));
        shadow.setRadius(8);
        cardRoot.setEffect(shadow);

        StackPane photoPane = new StackPane();
        String caminhoFoto = aluno.getCaminhoFoto();
        if (caminhoFoto != null && !caminhoFoto.isEmpty()) {
            try {
                ImageView fotoAluno = new ImageView(new Image("file:" + caminhoFoto, 80, 80, false, true));
                fotoAluno.setClip(new Circle(40, 40, 40));
                photoPane.getChildren().add(fotoAluno);
            } catch (Exception e) {
                photoPane.getChildren().add(createDefaultPhoto());
            }
        } else {
            photoPane.getChildren().add(createDefaultPhoto());
        }

        Label nameLabel = new Label(aluno.getNome());
        nameLabel.setFont(new Font("Segoe UI Bold", 14));
        Label courseLabel = new Label(aluno.getCurso());
        courseLabel.setFont(new Font("Segoe UI", 12));

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button btnEditar = new Button("Editar Aluno");
        btnEditar.setStyle("-fx-background-color: #e0e0e0; -fx-background-radius: 8;");
        btnEditar.setPrefWidth(120);
        btnEditar.setOnAction(e -> handleShowFormularioEditar(aluno));

        Button btnExcluir = new Button("Excluir Aluno");
        btnExcluir.setStyle("-fx-background-color: #e0e0e0; -fx-background-radius: 8;");
        btnExcluir.setPrefWidth(120);
        btnExcluir.setOnAction(e -> handleExcluirAluno(aluno));

        VBox buttonsBox = new VBox(5, btnEditar, btnExcluir);
        buttonsBox.setAlignment(Pos.CENTER);

        cardRoot.getChildren().addAll(photoPane, nameLabel, courseLabel, spacer, buttonsBox);

        return cardRoot;
    }

    private Node createDefaultPhoto() {
        Circle circle = new Circle(40, Color.LIGHTGRAY);
        SVGPath userIcon = new SVGPath();
        userIcon.setContent("M12,4A4,4 0 0,1 16,8A4,4 0 0,1 12,12A4,4 0 0,1 8,8A4,4 0 0,1 12,4M12,14C16.42,14 20,15.79 20,18V20H4V18C4,15.79 7.58,14 12,14Z");
        userIcon.setFill(Color.WHITE);
        return new StackPane(circle, userIcon);
    }

    @FXML
    void handleShowFormularioNovo() {
        setBotaoVoltarVisivel(false);
        alunoSelecionado = null;
        limparCamposFormulario();
        lblTituloFormulario.setText("Registrar Novo Aluno");
        acessoContainer.setVisible(true);
        acessoContainer.setManaged(true);
        txtLoginAluno.setDisable(false);
        txtSenhaAluno.setDisable(false);
        formContainer.setVisible(true);
        gridContainer.setEffect(new javafx.scene.effect.GaussianBlur(10));
    }

    void handleShowFormularioEditar(Aluno aluno) {
        setBotaoVoltarVisivel(false);
        alunoSelecionado = aluno;
        limparCamposFormulario();
        lblTituloFormulario.setText("Editar Aluno");
        txtNome.setText(aluno.getNome());
        txtEndereco.setText(aluno.getEndereco());
        txtCurso.setText(aluno.getCurso());
        dpDataNascimento.setValue(aluno.getDataNascimento());
        txtLoginAluno.setText(aluno.getLogin());
        txtCaminhoFoto.setText(aluno.getCaminhoFoto());

        boolean isDiretor = (usuarioLogado != null && usuarioLogado.getCargo() == Cargo.DIRETOR);
        acessoContainer.setVisible(isDiretor);
        acessoContainer.setManaged(isDiretor);
        if (isDiretor) {
            txtLoginAluno.setDisable(true);
            txtSenhaAluno.setDisable(false);
            txtSenhaAluno.setPromptText("Deixe em branco para não alterar");
        }

        formContainer.setVisible(true);
        gridContainer.setEffect(new javafx.scene.effect.GaussianBlur(10));
    }

    @FXML
    void handleCancelarFormulario(ActionEvent event) {
        setBotaoVoltarVisivel(true);
        formContainer.setVisible(false);
        gridContainer.setEffect(null);
        limparCamposFormulario();
    }

    @FXML
    private void handleSelecionarFoto(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Selecionar Foto do Aluno");
        FileChooser.ExtensionFilter imageFilter = new FileChooser.ExtensionFilter("Arquivos de Imagem", "*.jpg", "*.jpeg", "*.png", "*.gif");
        fileChooser.getExtensionFilters().add(imageFilter);
        File selectedFile = fileChooser.showOpenDialog(rootPane.getScene().getWindow());
        if (selectedFile != null) {
            txtCaminhoFoto.setText(selectedFile.getAbsolutePath());
        }
    }

    void handleExcluirAluno(Aluno aluno) {
        setBotaoVoltarVisivel(false);
        try {
            Pane background = new Pane();
            background.setStyle("-fx-background-color: rgba(0, 0, 0, 0.4);");

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/DialogoConfirmacao.fxml"));
            VBox dialogPane = loader.load();
            StackPane.setAlignment(dialogPane, Pos.CENTER);

            Label lblTitulo = (Label) dialogPane.lookup("#lblTitulo");
            Label lblMensagem = (Label) dialogPane.lookup("#lblMensagem");
            Button btnConfirmar = (Button) dialogPane.lookup("#btnConfirmar");
            Button btnCancelar = (Button) dialogPane.lookup("#btnCancelar");

            lblTitulo.setText("Excluir Aluno");
            lblMensagem.setText("Tem certeza que deseja excluir o aluno " + aluno.getNome() + "?");

            Runnable closeDialog = () -> {
                gridContainer.setEffect(null);
                rootPane.getChildren().removeAll(background, dialogPane);
                setBotaoVoltarVisivel(true);
            };

            btnConfirmar.setOnAction(e -> {
                alunoService.removerAluno(aluno);
                carregarGridAlunos();
                closeDialog.run();
            });
            btnCancelar.setOnAction(e -> closeDialog.run());

            gridContainer.setEffect(new javafx.scene.effect.GaussianBlur(10));
            rootPane.getChildren().addAll(background, dialogPane);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void handleSalvarAluno(ActionEvent event) {
        String nome = txtNome.getText();
        String curso = txtCurso.getText();
        if (nome.isEmpty() || curso.isEmpty()) {
            lblMensagem.setText("Nome e Curso são obrigatórios.");
            return;
        }

        if (alunoSelecionado == null) {
            String login = txtLoginAluno.getText();
            String senha = txtSenhaAluno.getText();
            if (login.isEmpty() || senha.isEmpty()) {
                lblMensagem.setText("Login e Senha são obrigatórios.");
                return;
            }
            Aluno novoAluno = new Aluno(login, nome, dpDataNascimento.getValue(), txtEndereco.getText(), curso);
            novoAluno.setCaminhoFoto(txtCaminhoFoto.getText());
            boolean sucesso = alunoService.registarAluno(novoAluno, senha);
            if (!sucesso) {
                lblMensagem.setText("Erro: O login '" + login + "' já está em uso.");
                return;
            }
        } else {
            alunoSelecionado.setNome(nome);
            alunoSelecionado.setEndereco(txtEndereco.getText());
            alunoSelecionado.setCurso(curso);
            alunoSelecionado.setDataNascimento(dpDataNascimento.getValue());
            alunoSelecionado.setCaminhoFoto(txtCaminhoFoto.getText());
            alunoService.atualizarAluno(alunoSelecionado);

            String novaSenha = txtSenhaAluno.getText();
            if (novaSenha != null && !novaSenha.isEmpty()) {
                usuarioService.atualizarSenha(alunoSelecionado.getLogin(), novaSenha);
            }
        }

        carregarGridAlunos();
        handleCancelarFormulario(null);
    }



    private void limparCamposFormulario() {
        txtNome.clear();
        txtEndereco.clear();
        txtCurso.clear();
        dpDataNascimento.setValue(null);
        txtLoginAluno.clear();
        txtSenhaAluno.clear();
        txtCaminhoFoto.clear();
        lblMensagem.setText("");
    }

    private void setBotaoVoltarVisivel(boolean visivel) {
        if (rootPane.getScene() == null) return;
        Node sceneRoot = rootPane.getScene().getRoot();
        if (sceneRoot instanceof javafx.scene.layout.BorderPane) {
            Node topNode = ((javafx.scene.layout.BorderPane) sceneRoot).getTop();
            if (topNode != null) {
                Button btnVoltar = (Button) topNode.lookup("#btnVoltar");
                if (btnVoltar != null) {
                    btnVoltar.setVisible(visivel);
                }
            }
        }
    }
}