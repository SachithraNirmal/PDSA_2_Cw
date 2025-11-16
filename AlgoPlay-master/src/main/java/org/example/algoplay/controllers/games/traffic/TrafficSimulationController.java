package org.example.algoplay.controllers.games.traffic;

import javafx.animation.AnimationTimer;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import org.example.algoplay.controllers.MainMenuController;
import org.example.algoplay.controllers.games.traffic.TrafficFlowNetwork;
import org.example.algoplay.models.User;

import java.io.IOException;

public class TrafficSimulationController {

    @FXML private Canvas trafficCanvas;
    @FXML private ComboBox<String> algorithmSelector;
    @FXML private Button simulateButton;
    @FXML private Button resetButton;
    @FXML private Label flowLabel;
    @FXML private Label timeLabel;
    @FXML private VBox controlPanel;

    private TrafficFlowNetwork network;
    private GraphicsContext gc;
    private TrafficAnimation animation;
    private User currentUser;

    // Network configuration
    private static final int NODES = 6;
    private static final int SOURCE = 0;
    private static final int SINK = 5;

    private static final int[][] ROADS = {
            {0, 1, 16}, {0, 2, 13}, {1, 2, 10}, {1, 3, 12},
            {2, 1, 4}, {2, 4, 14}, {3, 2, 9}, {3, 5, 20},
            {4, 3, 7}, {4, 5, 4}
    };

    public void initialize() {
        gc = trafficCanvas.getGraphicsContext2D();

        // Setup algorithm selector
        algorithmSelector.getItems().addAll("Edmonds-Karp", "Push-Relabel");
        algorithmSelector.setValue("Edmonds-Karp");

        setupNetwork();
        drawNetwork();

        simulateButton.setOnAction(e -> runSimulation());
        resetButton.setOnAction(e -> resetSimulation());
    }

    private void setupNetwork() {
        network = new TrafficFlowNetwork(NODES);
        for (int[] road : ROADS) {
            network.addRoad(road[0], road[1], road[2]);
        }
    }

    private void drawNetwork() {
        gc.clearRect(0, 0, trafficCanvas.getWidth(), trafficCanvas.getHeight());
        gc.setFill(Color.web("#1e2a38"));
        gc.fillRect(0, 0, trafficCanvas.getWidth(), trafficCanvas.getHeight());

        // Draw nodes
        double[][] nodePositions = {
                {100, 200}, // Source
                {200, 100}, {200, 300},
                {300, 100}, {300, 300},
                {400, 200}  // Sink
        };

        // Draw roads/edges
        gc.setStroke(Color.GRAY);
        gc.setLineWidth(2);

        for (int[] road : ROADS) {
            int from = road[0];
            int to = road[1];
            int capacity = road[2];

            double x1 = nodePositions[from][0];
            double y1 = nodePositions[from][1];
            double x2 = nodePositions[to][0];
            double y2 = nodePositions[to][1];

            // Draw road
            gc.strokeLine(x1, y1, x2, y2);

            // Draw capacity label
            double midX = (x1 + x2) / 2;
            double midY = (y1 + y2) / 2;

            gc.setFill(Color.WHITE);
            gc.fillText("Cap: " + capacity, midX, midY);
        }

        // Draw nodes
        for (int i = 0; i < NODES; i++) {
            double x = nodePositions[i][0];
            double y = nodePositions[i][1];

            // Different colors for source and sink
            if (i == SOURCE) {
                gc.setFill(Color.GREEN);
            } else if (i == SINK) {
                gc.setFill(Color.RED);
            } else {
                gc.setFill(Color.BLUE);
            }

            gc.fillOval(x - 20, y - 20, 40, 40);
            gc.setStroke(Color.BLACK);
            gc.strokeOval(x - 20, y - 20, 40, 40);

            // Node label
            gc.setFill(Color.WHITE);
            gc.fillText("Node " + i, x - 15, y + 5);
        }
    }

    private void runSimulation() {
        String algorithm = algorithmSelector.getValue();
        long startTime = System.nanoTime();

        int maxFlow;
        if ("Push-Relabel".equals(algorithm)) {
            maxFlow = network.pushRelabel(SOURCE, SINK);
        } else {
            maxFlow = network.edmondsKarp(SOURCE, SINK);
        }

        long endTime = System.nanoTime();
        long duration = (endTime - startTime) / 1000000; // milliseconds

        flowLabel.setText("Max Flow: " + maxFlow);
        timeLabel.setText("Time: " + duration + "ms");

        // Start animation
        if (animation != null) {
            animation.stop();
        }
        animation = new TrafficAnimation();
        animation.start();
    }

    private void resetSimulation() {
        if (animation != null) {
            animation.stop();
        }
        setupNetwork();
        drawNetwork();
        flowLabel.setText("Max Flow: -");
        timeLabel.setText("Time: -");
    }

    @FXML
    private void handleBackToMenu() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/MainMenu.fxml"));
            Parent root = loader.load();

            MainMenuController controller = loader.getController();
            if (currentUser != null) {
                controller.setCurrentUser(currentUser);
            }

            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/css/Style.css").toExternalForm());

            Stage stage = (Stage) trafficCanvas.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("AlgoPlay - Main Menu");

        } catch (IOException e) {
            System.err.println("Error returning to main menu: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    // Animation class for visualizing flow
    private class TrafficAnimation extends AnimationTimer {
        private long startTime = -1;
        private final long DURATION = 5000000000L; // 5 seconds

        @Override
        public void handle(long now) {
            if (startTime < 0) {
                startTime = now;
            }

            double progress = (double)(now - startTime) / DURATION;
            if (progress >= 1.0) {
                stop();
                return;
            }

            drawFlow(progress);
        }

        private void drawFlow(double progress) {
            drawNetwork(); // Redraw base network

            int[][] currentFlow = network.getFlow();
            double[][] nodePositions = {
                    {100, 200}, {200, 100}, {200, 300},
                    {300, 100}, {300, 300}, {400, 200}
            };

            // Draw flow
            gc.setStroke(Color.ORANGE);
            gc.setLineWidth(3);

            for (int[] road : ROADS) {
                int from = road[0];
                int to = road[1];
                int flowValue = currentFlow[from][to];

                if (flowValue > 0) {
                    double x1 = nodePositions[from][0];
                    double y1 = nodePositions[from][1];
                    double x2 = nodePositions[to][0];
                    double y2 = nodePositions[to][1];

                    // Animated flow visualization
                    double animatedX = x1 + (x2 - x1) * progress;
                    double animatedY = y1 + (y2 - y1) * progress;

                    gc.strokeLine(x1, y1, animatedX, animatedY);

                    // Flow value
                    double midX = (x1 + x2) / 2;
                    double midY = (y1 + y2) / 2;

                    gc.setFill(Color.ORANGE);
                    gc.fillText("Flow: " + flowValue, midX, midY - 15);
                }
            }
        }
    }
}