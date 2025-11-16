package org.example.algoplay.controllers.games.SnakeAndLadder;

import javafx.animation.TranslateTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.example.algoplay.models.User;

import java.io.IOException;
import java.net.URL;
import java.util.*;

public class SnakeAndLadderController implements Initializable {

    @FXML private GridPane gameBoard;
    @FXML private Button rollDiceButton;
    @FXML private Button resetButton;
    @FXML private Button backButton;
    @FXML private Button analyzeButton;
    @FXML private Button hintButton;
    @FXML private Label diceResultLabel;
    @FXML private Label statusLabel;
    @FXML private Label playerLabel;
    @FXML private Label scoreLabel;
    @FXML private Label moveHistory;
    @FXML private Label analysisLabel;
    @FXML private StackPane boardContainer;

    private static final int BOARD_SIZE = 10;
    private static final int TOTAL_CELLS = BOARD_SIZE * BOARD_SIZE;
    private static final int CELL_SIZE = 50;

    private int currentPlayerPosition;
    private Random random;
    private boolean gameActive;
    private User currentUser;
    private int totalMoves;
    private int score;

    // Snakes: head -> tail
    private final Map<Integer, Integer> snakes = new HashMap<>();
    // Ladders: bottom -> top
    private final Map<Integer, Integer> ladders = new HashMap<>();

    // Player token
    private Circle playerToken;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        random = new Random();
        initializeSnakesAndLadders();
        createBoard();
        resetGame();

        setupEventHandlers();

        // Print board layout for debugging
        printBoardLayout();

        // Show initial board analysis
        showBoardAnalysis();
    }

    private void initializeRandomSnakesAndLadders(int numSnakes, int numLadders) {
        snakes.clear();
        ladders.clear();
        Random random = new Random();

        // Generate random snakes
        for (int i = 0; i < numSnakes; i++) {
            int head = random.nextInt(TOTAL_CELLS - 1) + 2;
            int tail = random.nextInt(head - 1) + 1;
            snakes.put(head, tail);
        }

        // Generate random ladders
        for (int i = 0; i < numLadders; i++) {
            int bottom = random.nextInt(TOTAL_CELLS - 10) + 1;
            int top = random.nextInt(TOTAL_CELLS - bottom) + bottom + 1;
            ladders.put(bottom, top);
        }
    }

    private void initializeSnakesAndLadders() {
        // Define snakes (head -> tail)
        snakes.put(16, 6);
        snakes.put(47, 26);
        snakes.put(49, 11);
        snakes.put(56, 53);
        snakes.put(62, 19);
        snakes.put(64, 60);
        snakes.put(87, 24);
        snakes.put(93, 73);
        snakes.put(95, 75);
        snakes.put(98, 78);

        // Define ladders (bottom -> top)
        ladders.put(1, 38);
        ladders.put(4, 14);
        ladders.put(9, 31);
        ladders.put(21, 42);
        ladders.put(28, 84);
        ladders.put(36, 44);
        ladders.put(51, 67);
        ladders.put(71, 91);
        ladders.put(80, 100);
    }

    private void createBoard() {
        gameBoard.getChildren().clear();
        gameBoard.getStyleClass().add("game-board-grid");

        // Set grid alignment and padding
        gameBoard.setAlignment(Pos.CENTER);
        gameBoard.setHgap(0);
        gameBoard.setVgap(0);

        // Create board cells
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                int cellNumber = getCellNumber(row, col);

                StackPane cell = createCell(cellNumber, row, col);
                gameBoard.add(cell, col, row);
            }
        }

        // Create player token
        playerToken = new Circle(15, Color.BLUE);
        playerToken.getStyleClass().add("player-token");
        boardContainer.getChildren().add(playerToken);

        // Force layout calculation
        boardContainer.layout();
        updatePlayerPosition();
    }

    private int getCellNumber(int row, int col) {
        int baseRow = BOARD_SIZE - row - 1;

        if (baseRow % 2 == 0) {
            return baseRow * BOARD_SIZE + col + 1;
        } else {
            return baseRow * BOARD_SIZE + (BOARD_SIZE - col);
        }
    }

    private StackPane createCell(int cellNumber, int row, int col) {
        StackPane cell = new StackPane();
        cell.getStyleClass().add("game-cell");
        cell.setAlignment(Pos.CENTER);

        // Set fixed size
        cell.setPrefSize(CELL_SIZE, CELL_SIZE);
        cell.setMinSize(CELL_SIZE, CELL_SIZE);

        // Determine cell color
        String colorClass = (row + col) % 2 == 0 ? "light-cell" : "dark-cell";
        cell.getStyleClass().add(colorClass);

        // Background rectangle
        Rectangle bg = new Rectangle(CELL_SIZE, CELL_SIZE);
        bg.getStyleClass().add("cell-background");
        cell.getChildren().add(bg);

        // Cell number label
        Label numberLabel = new Label(String.valueOf(cellNumber));
        numberLabel.getStyleClass().add("cell-number");
        numberLabel.setAlignment(Pos.CENTER);
        cell.getChildren().add(numberLabel);

        // Add special styling for start and end
        if (cellNumber == 1) {
            cell.getStyleClass().add("start-cell");
        } else if (cellNumber == TOTAL_CELLS) {
            cell.getStyleClass().add("end-cell");
        }

        // Add snake or ladder indicator
        if (snakes.containsKey(cellNumber)) {
            cell.getStyleClass().add("snake-cell");
            Label snakeIndicator = new Label("🐍");
            snakeIndicator.getStyleClass().add("snake-indicator");
            cell.getChildren().add(snakeIndicator);

            // Add tooltip for snake info
            int tail = snakes.get(cellNumber);
            Tooltip.install(cell, new Tooltip("Snake: " + cellNumber + " → " + tail));

        } else if (ladders.containsKey(cellNumber)) {
            cell.getStyleClass().add("ladder-cell");
            Label ladderIndicator = new Label("🪜");
            ladderIndicator.getStyleClass().add("ladder-indicator");
            cell.getChildren().add(ladderIndicator);

            // Add tooltip for ladder info
            int top = ladders.get(cellNumber);
            Tooltip.install(cell, new Tooltip("Ladder: " + cellNumber + " → " + top));
        }

        return cell;
    }

    private void setupEventHandlers() {
        rollDiceButton.setOnAction(event -> rollDice());
        resetButton.setOnAction(event -> resetGame());
        backButton.setOnAction(event -> navigateToMainMenu());
        analyzeButton.setOnAction(event -> analyzeCurrentPosition());
        hintButton.setOnAction(event -> showOptimalHint());
    }

    private void rollDice() {
        if (!gameActive) return;

        int diceRoll = random.nextInt(6) + 1;
        diceResultLabel.setText(String.valueOf(diceRoll));

        movePlayer(diceRoll);
        totalMoves++;
        updateScore();

        // Update analysis after move
        analyzeCurrentPosition();
    }

    private void movePlayer(int steps) {
        int newPosition = currentPlayerPosition + steps;

        if (newPosition > TOTAL_CELLS) {
            statusLabel.setText("Need exactly " + (TOTAL_CELLS - currentPlayerPosition) + " to win!");
            return;
        }

        String moveText = "Moved from " + currentPlayerPosition + " to " + newPosition;

        // Check for snake or ladder
        if (snakes.containsKey(newPosition)) {
            int tail = snakes.get(newPosition);
            moveText += " (Snake! Slid down to " + tail + ")";
            newPosition = tail;
        } else if (ladders.containsKey(newPosition)) {
            int top = ladders.get(newPosition);
            moveText += " (Ladder! Climbed up to " + top + ")";
            newPosition = top;
        }

        // Animate movement
        animateMovement(newPosition);
        currentPlayerPosition = newPosition;

        updateMoveHistory(moveText);
        checkGameStatus();
    }

    private void animateMovement(int newPosition) {
        int[] coordinates = getCellCoordinates(newPosition);

        // Calculate the center position of the target cell within the gameBoard
        double targetX = coordinates[1] * CELL_SIZE + (CELL_SIZE / 2);
        double targetY = coordinates[0] * CELL_SIZE + (CELL_SIZE / 2);

        // Calculate the offset to center the token in the cell
        double boardCenterX = (BOARD_SIZE * CELL_SIZE) / 2;
        double boardCenterY = (BOARD_SIZE * CELL_SIZE) / 2;

        // Position relative to the board container center
        double finalX = targetX - boardCenterX;
        double finalY = targetY - boardCenterY;

        TranslateTransition transition = new TranslateTransition(Duration.seconds(0.5), playerToken);
        transition.setToX(finalX);
        transition.setToY(finalY);
        transition.play();
    }

    private int[] getCellCoordinates(int cellNumber) {
        if (cellNumber < 1 || cellNumber > TOTAL_CELLS) {
            return new int[]{0, 0};
        }

        int row = BOARD_SIZE - ((cellNumber - 1) / BOARD_SIZE) - 1;
        int col;

        int rowFromBottom = BOARD_SIZE - row - 1;

        if (rowFromBottom % 2 == 0) {
            col = (cellNumber - 1) % BOARD_SIZE;
        } else {
            col = BOARD_SIZE - 1 - ((cellNumber - 1) % BOARD_SIZE);
        }

        return new int[]{row, col};
    }

    private void updatePlayerPosition() {
        int[] coordinates = getCellCoordinates(currentPlayerPosition);

        // Calculate the center position of the current cell within the gameBoard
        double x = coordinates[1] * CELL_SIZE + (CELL_SIZE / 2);
        double y = coordinates[0] * CELL_SIZE + (CELL_SIZE / 2);

        // Calculate the offset to center the token in the cell
        double boardCenterX = (BOARD_SIZE * CELL_SIZE) / 2;
        double boardCenterY = (BOARD_SIZE * CELL_SIZE) / 2;

        // Position relative to the board container center
        double finalX = x - boardCenterX;
        double finalY = y - boardCenterY;

        playerToken.setTranslateX(finalX);
        playerToken.setTranslateY(finalY);
    }

    private void checkGameStatus() {
        if (currentPlayerPosition == TOTAL_CELLS) {
            gameActive = false;
            statusLabel.setText("Congratulations! You won in " + totalMoves + " moves!");
            rollDiceButton.setDisable(true);
            analyzeButton.setDisable(true);
            hintButton.setDisable(true);

            if (currentUser != null) {
                updateHighScore();
            }
        }
    }

    private void updateScore() {
        score = (TOTAL_CELLS - currentPlayerPosition) * 10 + totalMoves;
        scoreLabel.setText("Score: " + score);
    }

    private void updateMoveHistory(String move) {
        String currentHistory = moveHistory.getText();
        if (currentHistory.length() > 200) {
            currentHistory = currentHistory.substring(0, 100) + "...";
        }
        moveHistory.setText(move + "\n" + currentHistory);
    }

    private void updateHighScore() {
        if (currentUser != null) {
            System.out.println("High score updated for user: " + currentUser.getUsername() + " - Score: " + score);
        }
    }

    // =============== BFS ANALYSIS METHODS ===============

    private void showBoardAnalysis() {
        SnakeLadderSolver.BoardAnalysis analysis =
                SnakeLadderSolver.analyzeBoard(snakes, ladders, BOARD_SIZE);

        String analysisText = "Board Analysis:\n" + analysis.toString();
        analysisLabel.setText(analysisText);
    }

    private void analyzeCurrentPosition() {
        if (!gameActive) return;

        List<SnakeLadderSolver.MoveAnalysis> moves =
                SnakeLadderSolver.analyzeAllMoves(currentPlayerPosition, snakes, ladders, BOARD_SIZE);

        StringBuilder analysis = new StringBuilder();
        analysis.append("Position Analysis (Cell ").append(currentPlayerPosition).append("):\n");

        for (SnakeLadderSolver.MoveAnalysis move : moves) {
            analysis.append("• ").append(move.toString()).append("\n");
        }

        // Find optimal move
        int bestMove = SnakeLadderSolver.suggestBestMove(currentPlayerPosition, snakes, ladders, BOARD_SIZE);
        analysis.append("\n Optimal move: Roll ").append(bestMove);

        analysisLabel.setText(analysis.toString());
    }

    private void showOptimalHint() {
        if (!gameActive) return;

        int bestMove = SnakeLadderSolver.suggestBestMove(currentPlayerPosition, snakes, ladders, BOARD_SIZE);
        int shortestPath = SnakeLadderSolver.findShortestPath(currentPlayerPosition, snakes, ladders, BOARD_SIZE);

        String hint = "Optimal Hint:\n" +
                "From position " + currentPlayerPosition +
                ", roll " + bestMove + " for fastest win!\n" +
                "Shortest path to win: " + shortestPath + " moves";

        statusLabel.setText(hint);

        // Flash the optimal move in analysis
        analyzeCurrentPosition();
    }

    private void resetGame() {
        currentPlayerPosition = 1;
        totalMoves = 0;
        score = 0;
        gameActive = true;

        diceResultLabel.setText("-");
        statusLabel.setText("Game started! Click 'Roll Dice' to play.");
        moveHistory.setText("");

        updatePlayerPosition();
        updateScore();
        rollDiceButton.setDisable(false);
        analyzeButton.setDisable(false);
        hintButton.setDisable(false);

        // Show initial analysis
        analyzeCurrentPosition();
    }

    private void navigateToMainMenu() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/MainMenu.fxml"));
            Parent root = loader.load();

            org.example.algoplay.controllers.MainMenuController controller = loader.getController();
            if (currentUser != null) {
                controller.setCurrentUser(currentUser);
            }

            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/css/Style.css").toExternalForm());

            Stage stage = (Stage) backButton.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("AlgoPlay - Main Menu");

        } catch (IOException e) {
            System.err.println("Error navigating to main menu: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
        if (user != null) {
            playerLabel.setText("Player: " + user.getUsername());
        } else {
            playerLabel.setText("Player: Guest");
        }
    }

    // Debug method to print board layout
    public void printBoardLayout() {
        System.out.println("=== Snake and Ladder Board Layout ===");
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                int cellNumber = getCellNumber(row, col);
                String cellInfo = String.format("%3d", cellNumber);

                if (snakes.containsKey(cellNumber)) {
                    cellInfo += "(S→" + snakes.get(cellNumber) + ")";
                } else if (ladders.containsKey(cellNumber)) {
                    cellInfo += "(L→" + ladders.get(cellNumber) + ")";
                }

                System.out.printf("%-12s", cellInfo);
            }
            System.out.println();
        }
        System.out.println("=====================================");

        // Also print BFS analysis
        SnakeLadderSolver.BoardAnalysis analysis =
                SnakeLadderSolver.analyzeBoard(snakes, ladders, BOARD_SIZE);
        System.out.println("BFS Analysis: " + analysis);
    }
}