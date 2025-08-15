package controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class DialogoInputController {

    @FXML
    public Label lblTitulo;

    @FXML
    public Label lblMensagem;

    @FXML
    public TextField txtInput;

    @FXML
    public Button btnConfirmar;

    @FXML
    public Button btnCancelar;

    public String getResult() {
        return txtInput.getText();
    }

    public void setPromptText(String text) {
        txtInput.setText(text);
    }
}