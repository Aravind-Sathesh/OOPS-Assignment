package com.simulator.controller;

import com.simulator.model.Circuit;
import com.simulator.model.Component;
import com.simulator.model.Node;
import com.simulator.model.NodeType;

import java.util.*;

public class Simulator {
    private Circuit circuit;

    public Simulator(Circuit circuit) {
        this.circuit = circuit;
    }

    public void simulate() {
        if (detectCycle()) {
            System.err.println("Cycle detected in circuit. Simulation aborted.");
            return;
        }

        List<Component> sorted = topologicalSort();
        if (sorted == null) return;

        // Before evaluating, apply default values for unconnected nodes:
        // - Open INPUT node  → VCC (true)  per spec
        // - Open OUTPUT node → stays false until evaluated
        for (Component c : circuit.getComponents()) {
            for (Node n : c.getInputNodes()) {
                if (n.getNodeNumber() == -1) {
                    n.setValue(true); // open input = VCC
                }
            }
        }

        // Evaluate in topological order, then propagate along nets
        for (Component c : sorted) {
            c.evaluate();

            // Push each output node's value to all INPUT nodes sharing its net number
            for (Node outNode : c.getOutputNodes()) {
                int net = outNode.getNodeNumber();
                if (net == -1) continue;

                for (Node n : circuit.getNodesByNumber(net)) {
                    if (n.getType() == NodeType.INPUT && n != outNode) {
                        n.setValue(outNode.getValue());
                    }
                }
            }
        }
    }

    public List<Component> topologicalSort() {
        Map<Component, Integer> inDegree = new HashMap<>();
        Map<Component, List<Component>> adjList = new HashMap<>();

        for (Component c : circuit.getComponents()) {
            inDegree.put(c, 0);
            adjList.put(c, new ArrayList<>());
        }

        for (Component src : circuit.getComponents()) {
            for (Node outNode : src.getOutputNodes()) {
                int net = outNode.getNodeNumber();
                if (net == -1) continue;

                for (Node tgt : circuit.getNodesByNumber(net)) {
                    if (tgt.getType() == NodeType.INPUT) {
                        Component tgtComp = tgt.getOwner();
                        if (tgtComp != null && tgtComp != src) {
                            adjList.get(src).add(tgtComp);
                            inDegree.put(tgtComp, inDegree.get(tgtComp) + 1);
                        }
                    }
                }
            }
        }

        Queue<Component> queue = new LinkedList<>();
        for (Component c : circuit.getComponents()) {
            if (inDegree.get(c) == 0) queue.add(c);
        }

        List<Component> sorted = new ArrayList<>();
        while (!queue.isEmpty()) {
            Component u = queue.poll();
            sorted.add(u);
            for (Component v : adjList.get(u)) {
                inDegree.put(v, inDegree.get(v) - 1);
                if (inDegree.get(v) == 0) queue.add(v);
            }
        }

        if (sorted.size() != circuit.getComponents().size()) {
            return null; // cycle present
        }

        return sorted;
    }

    public boolean detectCycle() {
        return topologicalSort() == null;
    }
}
