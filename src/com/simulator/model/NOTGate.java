package com.simulator.model;

public class NOTGate extends Gate {
    private static final long serialVersionUID = 1L;

    public NOTGate(int id) {
        super(id, "NOT", 1);
    }

    @Override
    public void evaluate() {
        if (inputNodes.size() == 1 && !outputNodes.isEmpty()) {
            boolean in1 = inputNodes.get(0).getValue();
            outputNodes.get(0).setValue(!in1);
        }
    }
}
