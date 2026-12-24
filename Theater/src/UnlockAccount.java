import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class UnlockAccount {
    private User currentUser;
    private Stage stage;

    public UnlockAccount(Stage primaryStage, User user) {
        this.stage = primaryStage;
        this.currentUser = user;
    }

    public void show() {
        // only the manager can unlock accounts
        if (!AuthorizationService.isManager(currentUser)) {
            showAlert("Error", "Only the manager can unlock accounts");
            return;
        }

        // Title
        Label title = new Label("Unlock Account");
        title.setFont(new Font("Times New Roman",24));

        // username
        Button usernameBtn = new Button("Username");
        usernameBtn.setPrefWidth(200);
        usernameBtn.setDisable(true);
        TextField usernameTx = new TextField();
        usernameTx.setPromptText("Locked Username");
        usernameTx.setPrefWidth(300);
        HBox usernameH = new HBox(10, usernameBtn, usernameTx);

        // reason
        Button reasonBtn = new Button("Reason");
        reasonBtn.setPrefWidth(200);
        reasonBtn.setDisable(true);
        TextField reasonTx = new TextField();
        reasonTx.setPromptText("Why is it being unlocked");
        reasonTx.setPrefWidth(300);
        HBox reasonH = new HBox(10, reasonBtn, reasonTx);

        Button unlockBtn = new Button("Unlock");
        unlockBtn.setPrefWidth(200);

        Button backBtn = new Button("Back");
        backBtn.setPrefWidth(200);

        HBox buttonsH = new HBox(10, unlockBtn, backBtn);

        // Actions *****
        unlockBtn.setOnAction(e -> {
            String username = usernameTx.getText().trim();
            String reason = reasonTx.getText().trim();

            if (username.isEmpty()) {
                showAlert("Error", "Username field is empty");
                return;
            }

            // the reason is saved in the actions table, so it can't be too long
            if (reason.length() < 5 || reason.length() > 150) {
                showAlert("Error", "Reason must be between 5 and 150 characters");
                return;
            }

            if (!AuthorizationService.isAccountLocked(username)) {
                showAlert("Error", "There's no locked account with this username");
                return;
            }

            AuthorizationService.resetFailedAttempts(username);

            // check again to make sure the account was actually unlocked
            if (AuthorizationService.isAccountLocked(username)) {
                showAlert("Error", "Account was not unlocked");
                return;
            }

            ActionsRecord.recordAction(currentUser.getUsername(), "Account Unlocked: " + username + ", Reason: " + reason);
            showSuccess("Success", "Account Unlocked successfully");
            usernameTx.clear();
            reasonTx.clear();
        });

        // back --> return to ManagerView
        backBtn.setOnAction(e -> {
            ManagerView managerView = new ManagerView(stage,currentUser);
            managerView.initializeComponents();
        });

        // Layout
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(10));
        layout.getChildren().addAll(title, usernameH, reasonH, buttonsH);

        // Scene then stage
        Scene scene = new Scene(layout, 600, 600);
        stage.setTitle("Movie Theatre Management System");
        stage.setScene(scene);
        stage.show();
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void showSuccess(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

}
