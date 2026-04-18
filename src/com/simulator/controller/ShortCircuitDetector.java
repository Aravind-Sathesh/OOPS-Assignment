package com.simulator.controller;

import com.simulator.model.Circuit;
import com.simulator.model.Node;
import com.simulator.model.NodeType;

import java.util.ArrayList;
import java.util.List;

public class ShortCircuitDetector {

    private Circuit circuit;

    public ShortCircuitDetector(Circuit circuit) {
        this.circuit = circuit;
    }

    /**
     * Validates whether assigning {@code potentialNodeNumber} to {@code targetNode} is safe.
     *
     * Rules enforced:
     * 1. A net can only have ONE output driver (OUTPUT node).
     *    Two OUTPUT nodes on the same net = short circuit.
     * 2. An INPUT node that already belongs to a different net may not be silently
     *    moved; the caller should warn the user (handled in CircuitPanel).
     */
    public ShortCircuitResult checkAssignment(Node targetNode, int potentialNodeNumber) {

        // Disconnecting is always safe
        if (potentialNodeNumber == -1) {
            return new ShortCircuitResult(false, "Disconnecting node is safe.", new ArrayList<>());
        }

        // Assigning the same number it already has is a no-op — safe
        if (targetNode.getNodeNumber() == potentialNodeNumber) {
            return new ShortCircuitResult(false, "No change.", new ArrayList<>());
        }

        List<Node> existingNetNodes = circuit.getNodesByNumber(potentialNodeNumber);

        // Count OUTPUT nodes already on this net, excluding the target itself
        int outputDriverCount = 0;
        List<Node> conflicting = new ArrayList<>();
        for (Node n : existingNetNodes) {
            if (n == targetNode) continue;
            if (n.getType() == NodeType.OUTPUT) {
                outputDriverCount++;
                conflicting.add(n);
            }
        }

        if (targetNode.getType() == NodeType.OUTPUT && outputDriverCount > 0) {
            return new ShortCircuitResult(
                true,
                "Short Circuit: Net " + potentialNodeNumber
                    + " already has an OUTPUT driver. "
                    + "Two outputs cannot share the same net.",
                conflicting
            );
        }

        // Check that we are not connecting OUTPUT -> OUTPUT directly without an INPUT in between
        // (edge case: both source and target are OUTPUT on the same net attempt)
        if (targetNode.getType() == NodeType.OUTPUT) {
            // Check if any INPUT on this net is also directly driven by another OUTPUT
            // This is already covered above; just return clear here.
        }

        return new ShortCircuitResult(false, "Valid connection.", new ArrayList<>());
    }
}
