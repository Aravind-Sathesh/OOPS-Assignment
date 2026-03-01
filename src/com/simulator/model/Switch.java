package com.simulator.model;

public class Switch extends Component {
    private static final long serialVersionUID = 1L;
    private boolean state;

    public Switch(int id) {
        super(id, "Switch");
        this.state = false;
        // The evaluate method dictates open-switch connection defaults
    }

    public void toggle() {
        this.state = !this.state;
    }

    public boolean getState() {
        return state;
    }

    public void setState(boolean s) {
        this.state = s;
    }

    @Override
    public void evaluate() {
        if (!outputNodes.isEmpty()) {
            Node outNode = outputNodes.get(0);
            if (outNode.getNodeNumber() == -1) {
                // Open switch defaults to VCC (true) as per design document
                outNode.setValue(true);
            } else {
                outNode.setValue(state);
            }
        }
    }
}
