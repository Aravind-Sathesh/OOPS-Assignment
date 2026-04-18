package com.simulator.model;

public class LED extends Component {
    private static final long serialVersionUID = 1L;
    private boolean lit;

    public LED(int id) {
        super(id, "LED");
        this.lit = false;
    }

    public boolean isLit() {
        return lit;
    }

    public void setLit(boolean lit) {
        this.lit = lit;
    }

    @Override
    public void evaluate() {
        if (!inputNodes.isEmpty()) {
            Node in = inputNodes.get(0);
            if (in.getNodeNumber() == -1) {
                // Per spec: open LED input defaults to GND (false) — LED stays off
                this.lit = false;
                in.setValue(false);
            } else {
                this.lit = in.getValue();
            }
        }
    }
}
