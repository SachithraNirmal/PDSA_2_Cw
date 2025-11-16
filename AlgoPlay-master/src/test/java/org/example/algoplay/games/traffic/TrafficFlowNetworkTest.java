package org.example.algoplay.games.traffic;

import org.example.algoplay.controllers.games.traffic.TrafficFlowNetwork;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import static org.junit.jupiter.api.Assertions.*;

public class TrafficFlowNetworkTest {

    private TrafficFlowNetwork network;

    @BeforeEach
    void setUp() {
        network = new TrafficFlowNetwork(6);
        // Standard test network
        network.addRoad(0, 1, 16);
        network.addRoad(0, 2, 13);
        network.addRoad(1, 2, 10);
        network.addRoad(1, 3, 12);
        network.addRoad(2, 1, 4);
        network.addRoad(2, 4, 14);
        network.addRoad(3, 2, 9);
        network.addRoad(3, 5, 20);
        network.addRoad(4, 3, 7);
        network.addRoad(4, 5, 4);
    }

    @Test
    void testEdmondsKarp() {
        int maxFlow = network.edmondsKarp(0, 5);
        assertEquals(23, maxFlow);
    }

    @Test
    void testPushRelabel() {
        int maxFlow = network.pushRelabel(0, 5);
        assertEquals(23, maxFlow);
    }

    @Test
    void testBothAlgorithmsSameResult() {
        int edmondsKarpFlow = network.edmondsKarp(0, 5);
        network.reset();
        int pushRelabelFlow = network.pushRelabel(0, 5);

        assertEquals(edmondsKarpFlow, pushRelabelFlow);
    }

    @Test
    void testNetworkReset() {
        network.edmondsKarp(0, 5);
        int[][] flow = network.getFlow();
        assertTrue(flow[0][1] > 0); // Verify flow was calculated

        network.reset();
        flow = network.getFlow();
        assertEquals(0, flow[0][1]); // Verify reset to zero
    }

    @Test
    void testDisconnectedNetwork() {
        TrafficFlowNetwork smallNetwork = new TrafficFlowNetwork(3);
        smallNetwork.addRoad(0, 1, 10);
        // No connection from 1 to 2

        int maxFlow = smallNetwork.edmondsKarp(0, 2);
        assertEquals(0, maxFlow);
    }
}