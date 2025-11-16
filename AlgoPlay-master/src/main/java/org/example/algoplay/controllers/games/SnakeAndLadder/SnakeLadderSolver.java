package org.example.algoplay.controllers.games.SnakeAndLadder;

import java.util.*;

public class SnakeLadderSolver {

    /**
     * Finds the shortest number of moves to win from any position using BFS
     */
    public static int findShortestPath(int startPosition,
                                       Map<Integer, Integer> snakes,
                                       Map<Integer, Integer> ladders,
                                       int boardSize) {
        int TOTAL_CELLS = boardSize * boardSize;
        if (startPosition == TOTAL_CELLS) return 0;

        Queue<int[]> queue = new LinkedList<>(); // [position, moves]
        boolean[] visited = new boolean[TOTAL_CELLS + 1];
        queue.offer(new int[]{startPosition, 0});
        visited[startPosition] = true;

        while (!queue.isEmpty()) {
            int[] current = queue.poll();
            int pos = current[0];
            int moves = current[1];

            // Try all possible dice rolls (1-6)
            for (int dice = 1; dice <= 6; dice++) {
                int nextPos = pos + dice;

                // Check if we reached or passed the goal
                if (nextPos >= TOTAL_CELLS) {
                    return moves + 1;
                }

                // Apply snake or ladder if present
                if (snakes.containsKey(nextPos)) {
                    nextPos = snakes.get(nextPos);
                } else if (ladders.containsKey(nextPos)) {
                    nextPos = ladders.get(nextPos);
                }

                // Ensure we don't go out of bounds after snake/ladder
                if (nextPos > TOTAL_CELLS) {
                    nextPos = TOTAL_CELLS;
                }

                if (!visited[nextPos]) {
                    visited[nextPos] = true;
                    queue.offer(new int[]{nextPos, moves + 1});

                    // If we reached the end, return immediately
                    if (nextPos == TOTAL_CELLS) {
                        return moves + 1;
                    }
                }
            }
        }
        return -1; // No path found (theoretically impossible in valid board)
    }

    /**
     * Finds the optimal dice roll from current position
     */
    public static int suggestBestMove(int currentPosition,
                                      Map<Integer, Integer> snakes,
                                      Map<Integer, Integer> ladders,
                                      int boardSize) {
        int bestMove = 1;
        int minDistance = Integer.MAX_VALUE;

        for (int dice = 1; dice <= 6; dice++) {
            int newPos = currentPosition + dice;
            if (newPos > boardSize * boardSize) continue;

            // Apply snake/ladder
            if (snakes.containsKey(newPos)) {
                newPos = snakes.get(newPos);
            } else if (ladders.containsKey(newPos)) {
                newPos = ladders.get(newPos);
            }

            int distance = findShortestPath(newPos, snakes, ladders, boardSize);
            if (distance < minDistance) {
                minDistance = distance;
                bestMove = dice;
            }
        }
        return bestMove;
    }

    /**
     * Gets detailed analysis of all possible moves from current position
     */
    public static List<MoveAnalysis> analyzeAllMoves(int currentPosition,
                                                     Map<Integer, Integer> snakes,
                                                     Map<Integer, Integer> ladders,
                                                     int boardSize) {
        List<MoveAnalysis> analysis = new ArrayList<>();

        for (int dice = 1; dice <= 6; dice++) {
            int landPos = currentPosition + dice;
            String special = "";

            if (landPos > boardSize * boardSize) {
                analysis.add(new MoveAnalysis(dice, landPos, landPos, "Overshoot", -1));
                continue;
            }

            int finalPos = landPos;
            if (snakes.containsKey(landPos)) {
                finalPos = snakes.get(landPos);
                special = "Snake to " + finalPos;
            } else if (ladders.containsKey(landPos)) {
                finalPos = ladders.get(landPos);
                special = "Ladder to " + finalPos;
            } else {
                special = "Normal move";
            }

            int distance = findShortestPath(finalPos, snakes, ladders, boardSize);
            analysis.add(new MoveAnalysis(dice, landPos, finalPos, special, distance));
        }

        return analysis;
    }

    /**
     * Analyzes board difficulty
     */
    public static BoardAnalysis analyzeBoard(Map<Integer, Integer> snakes,
                                             Map<Integer, Integer> ladders,
                                             int boardSize) {
        int shortestPath = findShortestPath(1, snakes, ladders, boardSize);

        // Calculate average shortest path from multiple starting positions
        double avgPathLength = 0;
        int samplePoints = Math.min(20, boardSize * boardSize);
        for (int i = 1; i <= samplePoints; i++) {
            avgPathLength += findShortestPath(i, snakes, ladders, boardSize);
        }
        avgPathLength /= samplePoints;

        String difficulty;
        if (shortestPath <= 7) difficulty = "Easy";
        else if (shortestPath <= 10) difficulty = "Medium";
        else difficulty = "Hard";

        return new BoardAnalysis(shortestPath, avgPathLength, difficulty);
    }

    /**
     * Data class for move analysis
     */
    public static class MoveAnalysis {
        public final int diceRoll;
        public final int landingPosition;
        public final int finalPosition;
        public final String specialAction;
        public final int movesToWin;

        public MoveAnalysis(int diceRoll, int landingPosition, int finalPosition,
                            String specialAction, int movesToWin) {
            this.diceRoll = diceRoll;
            this.landingPosition = landingPosition;
            this.finalPosition = finalPosition;
            this.specialAction = specialAction;
            this.movesToWin = movesToWin;
        }

        @Override
        public String toString() {
            return String.format("Roll %d: Land on %d → %s (Win in %d moves)",
                    diceRoll, landingPosition, specialAction, movesToWin);
        }
    }

    /**
     * Data class for board analysis
     */
    public static class BoardAnalysis {
        public final int shortestPath;
        public final double averagePathLength;
        public final String difficulty;

        public BoardAnalysis(int shortestPath, double averagePathLength, String difficulty) {
            this.shortestPath = shortestPath;
            this.averagePathLength = averagePathLength;
            this.difficulty = difficulty;
        }

        @Override
        public String toString() {
            return String.format("Optimal: %d moves | Average: %.1f moves | Difficulty: %s",
                    shortestPath, averagePathLength, difficulty);
        }
    }
}