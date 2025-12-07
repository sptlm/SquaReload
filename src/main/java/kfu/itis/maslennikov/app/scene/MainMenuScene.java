package kfu.itis.maslennikov.app.scene;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import kfu.itis.maslennikov.app.SceneManager;

public class MainMenuScene {
    private Scene scene;
    private SceneManager sceneManager;
    
    public MainMenuScene(SceneManager sceneManager) {
        this.sceneManager = sceneManager;
        createScene();
    }
    
    private void createScene() {
        Label titleLabel = new Label("PLATFORMER SHOOTER");
        titleLabel.setStyle("-fx-font-size: 28px; -fx-font-weight: bold;");
        
        Button hostButton = new Button("Host Game (Start Server)");
        hostButton.setPrefWidth(220);
        hostButton.setOnAction(e -> sceneManager.showServerSetup());
        
        Button joinButton = new Button("Join Game (Connect)");
        joinButton.setPrefWidth(220);
        joinButton.setOnAction(e -> sceneManager.showClientSetup());
        
        Button exitButton = new Button("Exit");
        exitButton.setPrefWidth(220);
        exitButton.setOnAction(e -> sceneManager.getPrimaryStage().close());
        
        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(50));
        layout.getChildren().addAll(titleLabel, hostButton, joinButton, exitButton);
        
        scene = new Scene(layout, 450, 350);
    }
    
    public Scene getScene() {
        return scene;
    }
}
