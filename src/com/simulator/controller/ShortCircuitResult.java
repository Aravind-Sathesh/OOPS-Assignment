package com.simulator.controller;

import com.simulator.model.Node;
import java.util.Collections;
import java.util.List;

public class ShortCircuitResult {
    private boolean hasShortCircuit;
    private String description;
    private List<Node> conflictingNodes;

    public ShortCircuitResult(boolean hasShortCircuit, String description, List<Node> conflictingNodes) {
        this.hasShortCircuit = hasShortCircuit;
        this.description = description;
        this.conflictingNodes = conflictingNodes != null ? conflictingNodes : Collections.emptyList();
    }

    public boolean isValid() {
        return !hasShortCircuit;
    }

    public String getDescription() {
        return description;
    }

    public List<Node> getConflictingNodes() {
        return conflictingNodes;
    }
}
