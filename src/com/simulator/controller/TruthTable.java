package com.simulator.controller;

import java.util.ArrayList;
import java.util.List;

public class TruthTable {
    private List<String> inputLabels;
    private List<String> outputLabels;
    private List<boolean[]> inputRows;
    private List<boolean[]> outputRows;

    public TruthTable(List<String> inputLabels, List<String> outputLabels) {
        this.inputLabels = inputLabels;
        this.outputLabels = outputLabels;
        this.inputRows = new ArrayList<>();
        this.outputRows = new ArrayList<>();
    }

    public void addRow(boolean[] in, boolean[] out) {
        inputRows.add(in);
        outputRows.add(out);
    }

    public List<String> getInputLabels() {
        return inputLabels;
    }

    public List<String> getOutputLabels() {
        return outputLabels;
    }

    public List<boolean[]> getInputRows() {
        return inputRows;
    }

    public List<boolean[]> getOutputRows() {
        return outputRows;
    }

    public String toCSV() {
        StringBuilder sb = new StringBuilder();
        // Header
        for (String lbl : inputLabels) sb.append(lbl).append(",");
        for (int i = 0; i < outputLabels.size(); i++) {
            sb.append(outputLabels.get(i));
            if (i < outputLabels.size() - 1) sb.append(",");
        }
        sb.append("\n");

        // Rows
        for (int i = 0; i < inputRows.size(); i++) {
            boolean[] in = inputRows.get(i);
            boolean[] out = outputRows.get(i);
            
            for (boolean b : in) sb.append(b ? "1" : "0").append(",");
            for (int k = 0; k < out.length; k++) {
                sb.append(out[k] ? "1" : "0");
                if (k < out.length - 1) sb.append(",");
            }
            sb.append("\n");
        }
        
        return sb.toString();
    }
}
