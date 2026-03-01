package com.simulator.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public abstract class Component implements Serializable {
    private static final long serialVersionUID = 1L;

    protected int id;
    protected String name;
    protected int x;
    protected int y;
    protected int width;
    protected int height;
    
    protected List<Node> inputNodes;
    protected List<Node> outputNodes;

    public Component(int id, String name) {
        this.id = id;
        this.name = name;
        this.inputNodes = new ArrayList<>();
        this.outputNodes = new ArrayList<>();
        this.width = 60;
        this.height = 40;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }
    
    public int getWidth() {
        return width;
    }
    
    public int getHeight() {
        return height;
    }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public List<Node> getInputNodes() {
        return inputNodes;
    }

    public List<Node> getOutputNodes() {
        return outputNodes;
    }

    /**
     * Evaluates the internal logic of the component and updates its output nodes based on its input nodes.
     * It is the caller's responsibility to propagate values correctly between nodes sharing a nodeNumber.
     */
    public abstract void evaluate();
}
