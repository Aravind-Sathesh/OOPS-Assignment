package com.simulator.model;

public class ANDGate extends Gate {
    private static final long serialVersionUID = 1L;

    public ANDGate(int id) {
        super(id, "AND", 2);
    }

    @Override
    public void evaluate() {
        if (inputNodes.size() == 2 && !outputNodes.isEmpty()) {
            boolean in1 = inputNodes.get(0).getValue();
            boolean in2 = inputNodes.get(1).getValue();
            outputNodes.get(0).setValue(in1 && in2);
        }
    }
}
