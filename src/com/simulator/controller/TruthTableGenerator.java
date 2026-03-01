package com.simulator.controller;

import com.simulator.model.Circuit;
import com.simulator.model.LED;
import com.simulator.model.Switch;

import java.util.ArrayList;
import java.util.List;

public class TruthTableGenerator {
    private Circuit circuit;
    private Simulator simulator;

    public TruthTableGenerator(Circuit circuit, Simulator simulator) {
        this.circuit = circuit;
        this.simulator = simulator;
    }

    public TruthTable generate() {
        List<Switch> switches = circuit.getSwitches();
        List<LED> leds = circuit.getLEDs();

        List<String> inLabels = new ArrayList<>();
        for (Switch s : switches) inLabels.add("SW_" + s.getId());

        List<String> outLabels = new ArrayList<>();
        for (LED l : leds) outLabels.add("LED_" + l.getId());

        TruthTable table = new TruthTable(inLabels, outLabels);

        int numRows = (int) Math.pow(2, switches.size());
        for (int i = 0; i < numRows; i++) {
            boolean[] inComb = new boolean[switches.size()];
            for (int k = 0; k < switches.size(); k++) {
                boolean state = ((i >> (switches.size() - 1 - k)) & 1) == 1;
                inComb[k] = state;
                switches.get(k).setState(state);
            }

            simulator.simulate();

            boolean[] outComb = new boolean[leds.size()];
            for (int k = 0; k < leds.size(); k++) {
                outComb[k] = leds.get(k).isLit();
            }

            table.addRow(inComb, outComb);
        }

        return table;
    }
}
