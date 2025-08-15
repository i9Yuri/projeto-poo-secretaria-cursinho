package controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.Usuario;
import service.UsuarioService;

import java.io.IOException;

public class LoginController {

    @FXML
    private Button btnEntrar;
    @FXML
    private Label lblErro;
    @FXML
    private TextField txtLogin;
    @FXML
    private PasswordField txtSenha;

    private final UsuarioService usuarioService = UsuarioService.getInstance();

    @FXML
    void handleLogin(ActionEvent event) {
        String login = txtLogin.getText();
        String senha = txtSenha.getText();

        Usuario usuarioAutenticado = usuarioService.autenticar(login, senha);

        if (usuarioAutenticado != null) {
            lblErro.setText("");
            abrirTelaPrincipal(usuarioAutenticado);
        } else {
            lblErro.setText("Usuário ou senha inválidos!");
        }
    }

    private void abrirTelaPrincipal(Usuario usuario) {
        try {
            Stage stageAtual = (Stage) btnEntrar.getScene().getWindow();
            stageAtual.close();

            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/view/TelaPrincipal.fxml"));
            Parent root = fxmlLoader.load();

            TelaPrincipalController controller = fxmlLoader.getController();
            controller.inicializarComDados(usuario);

            Stage stage = new Stage();
            stage.setTitle("Secretaria de Cursinho");
            stage.setScene(new Scene(root));
            stage.setMaximized(true);
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            lblErro.setText("Erro ao carregar a tela principal.");
        }
    }
}