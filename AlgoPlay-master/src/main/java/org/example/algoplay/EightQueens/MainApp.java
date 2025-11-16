package org.example.algoplay.EightQueens;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import org.example.algoplay.controllers.games.EightQueens.GameController;
import org.example.algoplay.database.DatabaseController;
import org.example.algoplay.database.DatabaseUtil;
import org.example.algoplay.database.CommonSolutionInserter;
import org.example.algoplay.games.EightQueens.User;
import org.example.algoplay.view.EightQueens.ChessBoardView;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;

public class MainApp extends Application {

    private Stage primaryStage; // Store the primary stage
    private VBox mainMenu; // Main menu layout

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        primaryStage.setTitle("Eight Queens Puzzle");

        // Create the main menu
        createMainMenu();

        // Set up the scene for the main menu
        Scene scene = new Scene(mainMenu, 300, 420);
        primaryStage.setScene(scene);
        primaryStage.show();

        printMessages();
    }

    private void createMainMenu() {

        mainMenu = new VBox(30);
        mainMenu.setAlignment(Pos.CENTER);
        mainMenu.setPadding(new Insets(30));

        // Background color dark/navy
        BackgroundFill backgroundFill = new BackgroundFill(Color.web("#0f1c2e"), CornerRadii.EMPTY, Insets.EMPTY);
        mainMenu.setBackground(new Background(backgroundFill));

        // Title label
        Label titleLabel = new Label("Let's play");
        titleLabel.setFont(new Font("Monospace Bold", 28));
        titleLabel.setStyle("-fx-text-fill: white;");

        // Create buttons
        Button startButton = new Button("Start Game");
        Button exitButton = new Button("Exit");

        // Apply themed button style
        styleButton(startButton);
        styleButton(exitButton);

        // Set button actions
        startButton.setOnAction(event -> startGame());
        exitButton.setOnAction(event -> primaryStage.close());

        // Add to main menu
        mainMenu.getChildren().addAll(titleLabel, startButton, exitButton);
    }

    private void styleButton(Button button) {
        String baseStyle = "-fx-background-color: #1b2a4d; " + // dark navy
                "-fx-text-fill: white; " +
                "-fx-font-size: 18px; " +
                "-fx-font-weight: bold; " +
                "-fx-background-radius: 8px; " +
                "-fx-padding: 10 20; " +
                "-fx-border-color: #a8c6fa; " + // light blue border
                "-fx-border-radius: 8px; " +
                "-fx-border-width: 2px;";

        String hoverStyle = "-fx-background-color: #2d4a8f; -fx-text-fill: white; -fx-font-size: 18px; " +
                "-fx-font-weight: bold; -fx-background-radius: 8px; -fx-padding: 10 20; " +
                "-fx-border-color: #a8c6fa; -fx-border-radius: 8px; -fx-border-width: 2px;";

        button.setStyle(baseStyle);
        button.setOnMouseEntered(e -> button.setStyle(hoverStyle));
        button.setOnMouseExited(e -> button.setStyle(baseStyle));
    }

    private void startGame() {

        // ChessBoard
        ChessBoardView chessBoard = new ChessBoardView();
        chessBoard.setStyle("-fx-background-color: #1f2d4d; -fx-border-radius: 5px;");

        // Game Title
        Label titleLabel = new Label("Eight Queens Puzzle");
        titleLabel.setFont(new Font("Monospace Bold", 28));
        titleLabel.setStyle("-fx-text-fill: white;");
        titleLabel.setAlignment(Pos.CENTER);

        // Player name input
        TextField nameField = new TextField();
        nameField.setPromptText("Enter your name");
        nameField.setStyle("-fx-background-color: #1b2a4d; -fx-text-fill: white; -fx-prompt-text-fill: #a8c6fa; -fx-font-size: 14px; -fx-background-radius: 5px; -fx-padding: 5 10;");

        // Game controller
        GameController gameController = new GameController();
        gameController.setChessBoard(chessBoard);

        Text resultText = new Text();
        gameController.setResultText(resultText);

        // Buttons
        Button submitButton = new Button("Submit Solution");
        Button resetButton = new Button("Reset");

        styleButton(submitButton);
        styleButton(resetButton);

        submitButton.setOnAction(e -> handleSubmitButtonAction(nameField, chessBoard, gameController));
        resetButton.setOnAction(e -> {
            chessBoard.clearBoard();
            chessBoard.showMessage("");
        });

        // Controls HBox
        HBox controlsBox = new HBox(10);
        controlsBox.setPadding(new Insets(10));
        controlsBox.setAlignment(Pos.CENTER_LEFT);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        controlsBox.getChildren().addAll(resetButton, spacer, nameField, submitButton);

        // Root layout
        VBox root = new VBox(20);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.TOP_CENTER);
        root.setStyle("-fx-background-color: #0f1c2e;");
        root.getChildren().addAll(titleLabel, chessBoard, controlsBox);

        // Scene setup
        Scene scene = new Scene(root, 600, 720);
        primaryStage.setScene(scene);
        primaryStage.show();

        printMessages();
    }

    private void handleSubmitButtonAction(TextField nameField, ChessBoardView chessBoard, GameController gameController) {
        try {
            String playerName = nameField.getText().trim();
            if (playerName.isEmpty()) {
                chessBoard.showAlert("Please enter your name.");
                return;
            } else if (playerName.length() > 30) {
                chessBoard.showAlert("Name cannot be longer than 30 characters.");
                return;
            }
            if (chessBoard.countQueens() != 8) {
                chessBoard.showAlert("You must place exactly 8 queens on the board.");
                return;
            }

            if (chessBoard.isCurrentSolutionCorrect()) {
                int[] currentSolution = chessBoard.getCurrentPlayerSolution();
                String solutionString = java.util.Arrays.toString(currentSolution).replaceAll("[\\[\\] ]", "");
                solutionString = "[" + solutionString + "]";

                int solutionId = DatabaseController.saveSolution(solutionString);
                if (solutionId == -1) {
                    chessBoard.showAlert("Solution already recognized. Please find another answer.");
                    return;
                }

                User user = new User(playerName, currentSolution);
                user.setSolutionId(solutionId);
                DatabaseController.saveUserSolution(user);

                if (DatabaseUtil.isCorrectAnswer(solutionString)) {
                    chessBoard.showSuccessAlert("✅ Your Solution is correct");
                } else {
                    chessBoard.showError("❌ Incorrect solution. Please try again.");
                }
            } else {
                chessBoard.showError("Invalid submission: Solution is incorrect.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            chessBoard.showAlert("An error occurred while processing your submission.");
        }
    }

    private void printMessages() {
        Platform.runLater(() -> {
            System.out.println("Application started successfully!");
            System.out.flush();
        });
    }

    public static void main(String[] args) {
        DatabaseController.testConnection();

        CommonSolutionInserter.insertCommonSolutions();
        System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out)));

        launch(args);
    }
}
