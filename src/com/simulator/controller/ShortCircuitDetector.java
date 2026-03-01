package com.simulator.controller;

import com.simulator.model.Circuit;
import com.simulator.model.Node;

import java.util.ArrayList;
import java.util.List;

public class ShortCircuitDetector {
    private Circuit circuit;

    public ShortCircuitDetector(Circuit circuit) {
        this.circuit = circuit;
    }

    /**
     * Checks if assigning the given nodeNumber to the targetNode will cause a short circuit.
     * Short Circuit Rule 1: An INPUT cannot be driven by more than one OUTPUT.
     * Short Circuit Rule 2: Multiple OUTPUT nodes cannot share the same node number.
     * (We generalize the check here structurally based on the Netlist schema).
     */
    public ShortCircuitResult checkAssignment(Node targetNode, int potentialNodeNumber) {
        if (potentialNodeNumber == -1) {
            return new ShortCircuitResult(false, "Disconnecting node is safe.", new ArrayList<>());
        }
        
        List<Node> existingNetNodes = circuit.getNodesByNumber(potentialNodeNumber);
        
        // Count how many OUTPUT nodes are currently on this net
        int outputDrivers = 0;
        for (Node n : existingNetNodes) {
            if (n.getType() == com.simulator.model.NodeType.OUTPUT) {
                outputDrivers++;
            }
        }
        
        if (targetNode.getType() == com.simulator.model.NodeType.OUTPUT) {
            // Trying to add a new OUTPUT to this net. 
            // If there's already an output on this net (and it's not THIS specific node already part of the net), that's a multiple-driver short circuit.
            if (outputDrivers > 0 && !existingNetNodes.contains(targetNode)) {
                 return new ShortCircuitResult(true, "Short Circuit: Net " + potentialNodeNumber + " is already driven by another OUTPUT pin.", existingNetNodes);
            }
        }
        // If targetNode is an INPUT, adding it to a net with 0 or 1 OUTPUT is fine.
        
        return new ShortCircuitResult(false, "Valid Connection", new ArrayList<>());
    }
}
