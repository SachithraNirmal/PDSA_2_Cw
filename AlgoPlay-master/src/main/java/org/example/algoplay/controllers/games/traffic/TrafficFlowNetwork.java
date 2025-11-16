package org.example.algoplay.controllers.games.traffic;

import java.util.*;

public class TrafficFlowNetwork {
    private int nodes;
    private int[][] capacity;
    private int[][] flow;
    private List<List<Integer>> graph;

    public TrafficFlowNetwork(int nodes) {
        this.nodes = nodes;
        this.capacity = new int[nodes][nodes];
        this.flow = new int[nodes][nodes];
        this.graph = new ArrayList<>();

        for (int i = 0; i < nodes; i++) {
            graph.add(new ArrayList<>());
        }
    }

    public void addRoad(int from, int to, int capacity) {
        this.capacity[from][to] = capacity;
        graph.get(from).add(to);
        graph.get(to).add(from); // For residual graph
    }

    // Edmonds-Karp Algorithm
    public int edmondsKarp(int source, int sink) {
        int maxFlow = 0;

        while (true) {
            int[] parent = new int[nodes];
            Arrays.fill(parent, -1);

            Queue<Integer> queue = new LinkedList<>();
            queue.add(source);
            parent[source] = source;

            // BFS to find augmenting path
            while (!queue.isEmpty() && parent[sink] == -1) {
                int current = queue.poll();

                for (int neighbor : graph.get(current)) {
                    if (parent[neighbor] == -1 &&
                            capacity[current][neighbor] > flow[current][neighbor]) {
                        parent[neighbor] = current;
                        queue.add(neighbor);
                    }
                }
            }

            if (parent[sink] == -1) break;

            // Find minimum residual capacity
            int pathFlow = Integer.MAX_VALUE;
            for (int v = sink; v != source; v = parent[v]) {
                int u = parent[v];
                pathFlow = Math.min(pathFlow, capacity[u][v] - flow[u][v]);
            }

            // Update flow
            for (int v = sink; v != source; v = parent[v]) {
                int u = parent[v];
                flow[u][v] += pathFlow;
                flow[v][u] -= pathFlow;
            }

            maxFlow += pathFlow;
        }

        return maxFlow;
    }

    // Push-Relabel Algorithm
    public int pushRelabel(int source, int sink) {
        int[] height = new int[nodes];
        int[] excess = new int[nodes];
        int[] current = new int[nodes];

        height[source] = nodes;
        excess[source] = Integer.MAX_VALUE;

        // Initialize preflow
        for (int v : graph.get(source)) {
            push(source, v, height, excess);
        }

        boolean active = true;
        while (active) {
            active = false;

            for (int u = 0; u < nodes; u++) {
                if (u == source || u == sink) continue;

                while (excess[u] > 0) {
                    if (current[u] < graph.get(u).size()) {
                        int v = graph.get(u).get(current[u]);

                        if (height[u] > height[v] && capacity[u][v] > flow[u][v]) {
                            push(u, v, height, excess);
                        } else {
                            current[u]++;
                        }
                    } else {
                        relabel(u, height);
                        current[u] = 0;
                    }

                    active = true;
                }
            }
        }

        return excess[sink];
    }

    private void push(int u, int v, int[] height, int[] excess) {
        int delta = Math.min(excess[u], capacity[u][v] - flow[u][v]);

        flow[u][v] += delta;
        flow[v][u] -= delta;

        excess[u] -= delta;
        excess[v] += delta;
    }

    private void relabel(int u, int[] height) {
        int minHeight = Integer.MAX_VALUE;

        for (int v : graph.get(u)) {
            if (capacity[u][v] > flow[u][v]) {
                minHeight = Math.min(minHeight, height[v]);
            }
        }

        if (minHeight != Integer.MAX_VALUE) {
            height[u] = minHeight + 1;
        }
    }

    public int[][] getFlow() {
        return flow;
    }

    public int[][] getCapacity() {
        return capacity;
    }

    public List<List<Integer>> getGraph() {
        return graph;
    }

    public void reset() {
        this.flow = new int[nodes][nodes];
    }
}