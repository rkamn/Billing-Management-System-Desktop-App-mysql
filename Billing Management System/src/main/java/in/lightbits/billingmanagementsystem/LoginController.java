package in.lightbits.billingmanagementsystem;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class LoginController {
    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private TextField visiblePasswordField;
    @FXML
    private CheckBox showPasswordCheckBox;
    @FXML
    private Button loginButton;
    @FXML
    private Button closeButton;
    @FXML
    private String basePath="/in/lightbits/billingmanagementsystem/";

    CustomUtility customUtility = new CustomUtility();


    public LoginController(){
       //initializeComponents();
       //setEventHandlers();
    }

    @FXML
    private void initialize() {
        passwordField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!visiblePasswordField.getText().equals(newValue)) {
                visiblePasswordField.setText(newValue);
            }
        });
        visiblePasswordField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!passwordField.getText().equals(newValue)) {
                passwordField.setText(newValue);
            }
        });
        visiblePasswordField.setVisible(false);
        visiblePasswordField.setManaged(false);
    }

    public void handlePasswordCheckBox(ActionEvent actionEvent) {
        boolean showPassword = showPasswordCheckBox.isSelected();
        passwordField.setVisible(!showPassword);
        passwordField.setManaged(!showPassword);
        visiblePasswordField.setVisible(showPassword);
        visiblePasswordField.setManaged(showPassword);
    }

    @FXML
    public String handleLogin() {
        DataBaseIntraction dataBaseIntraction = new DataBaseIntraction();
        String username = usernameField.getText();
        String password = passwordField.getText();

        usernameField.setText(username);
        SessionManager.getInstance().setUsername(username);  // store username for later use

        Boolean authUser = dataBaseIntraction.authenticateUser(username, password);
        passwordField.clear();
        visiblePasswordField.clear();
        if (authUser) {
            customUtility.showAlertActionStatus(Alert.AlertType.INFORMATION, "Login Successful", "Welcome Sir/Ma'am, Your Username : " + username);

            // Switch to another scene/window home-view
            customUtility.navigationToNewPage(loginButton,basePath+"home-view.fxml");

        } else {
            customUtility.showAlertActionStatus(Alert.AlertType.ERROR, "Login Failed", "Invalid username or password.");
        }
        return username;
    }

    public void handleClose(ActionEvent actionEvent) {
        customUtility.showAlertAskConfirmation();
    }


}
