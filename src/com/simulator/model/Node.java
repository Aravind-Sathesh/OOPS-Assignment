package com.simulator.model;

import java.awt.Point;
import java.io.Serializable;

public class Node implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int nodeId;
    private final Component owner;
    private final NodeType type;
    
    private boolean value;
    private int relX;
    private int relY;

    // Defines electrical connection. Nodes with the same nodeNumber are connected.
    // -1 signifies an unconnected node.
    private int nodeNumber = -1;

    public Node(int nodeId, Component owner, NodeType type) {
        this.nodeId = nodeId;
        this.owner = owner;
        this.type = type;
        this.value = false;
    }

    public int getNodeId() {
        return nodeId;
    }

    public boolean getValue() {
        // Open connections are handled dynamically in the logic/Simulator loop based on nodeNumber
        return value;
    }

    public void setValue(boolean value) {
        this.value = value;
    }

    public Component getOwner() {
        return owner;
    }

    public NodeType getType() {
        return type;
    }

    public int getNodeNumber() {
        return nodeNumber;
    }

    public void setNodeNumber(int nodeNumber) {
        this.nodeNumber = nodeNumber;
    }

    public Point getAbsolutePosition() {
        if (owner != null) {
            return new Point(owner.getX() + relX, owner.getY() + relY);
        }
        return new Point(relX, relY);
    }

    public void setRelativePosition(int rx, int ry) {
        this.relX = rx;
        this.relY = ry;
    }
}
