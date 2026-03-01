package com.simulator.model;

public abstract class Gate extends Component {
    private static final long serialVersionUID = 1L;
    protected int numInputs;

    public Gate(int id, String name, int numInputs) {
        super(id, name);
        this.numInputs = numInputs;
    }

    public int getNumInputs() {
        return numInputs;
    }
}
