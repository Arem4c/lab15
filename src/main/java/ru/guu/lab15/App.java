package ru.guu.lab15;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * ЛЗ15: квадрат-игрок, препятствия, счёт партии, статистика столкновений
 * и кнопка «Начать заново».
 *
 * Запуск: mvn clean javafx:run
 */
public class App extends Application {

    private final Label scoreLabel = new Label();
    private final Label collisionsLabel = new Label();
    private Game game;
    private Pane gamePane;

    @Override
    public void start(Stage stage) {
        gamePane = new Pane();
        gamePane.setPrefSize(Game.WIDTH, Game.HEIGHT);
        gamePane.setMinSize(Game.WIDTH, Game.HEIGHT);
        gamePane.setMaxSize(Game.WIDTH, Game.HEIGHT);
        gamePane.setStyle("-fx-background-color: #0b1220; -fx-border-color: #1e3a5f; -fx-border-width: 2;");

        game = new Game(gamePane);

        Label rules = new Label("Стрелки — движение. +1 очко за шаг без столкновения.");
        rules.setStyle("-fx-text-fill: #cbd5e1;");
        scoreLabel.setStyle("-fx-text-fill: #fbbf24; -fx-font-size: 15px; -fx-font-weight: bold;");
        collisionsLabel.setStyle("-fx-text-fill: #f87171; -fx-font-size: 15px; -fx-font-weight: bold;");

        Button restartButton = new Button("Начать заново");
        restartButton.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;");
        restartButton.setOnAction(event -> {
            game.restart();
            updateLabels();
            // Возвращаем фокус игровому полю, иначе стрелки могут уйти кнопке.
            gamePane.requestFocus();
        });

        HBox stats = new HBox(20, scoreLabel, collisionsLabel, restartButton);
        stats.setAlignment(Pos.CENTER_LEFT);

        VBox top = new VBox(8, stats, rules);
        top.setPadding(new Insets(10, 14, 10, 14));

        BorderPane root = new BorderPane();
        root.setTop(top);
        root.setCenter(gamePane);

        Scene scene = new Scene(root);
        scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (game.handleKeyPress(event.getCode())) {
                updateLabels();
                event.consume();
            }
        });

        stage.setTitle("ЛЗ15 — игра с препятствиями");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();

        gamePane.setFocusTraversable(true);
        gamePane.requestFocus();
        updateLabels();
    }

    private void updateLabels() {
        scoreLabel.setText("Счёт партии: " + game.getScore());
        collisionsLabel.setText("Столкновений за сеанс: " + game.getCollisions());
    }

    public static void main(String[] args) {
        launch(args);
    }
}
