package com.simulator.view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.function.Consumer;

public class ToolPanel extends JPanel {
    private Tool selectedTool = Tool.SELECT;
    private final JLabel currentToolLabel;
    private Consumer<String> onToolChanged;

    public ToolPanel() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 0, 1, Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(10, 8, 10, 8)
        ));
        setBackground(new Color(250, 250, 250));
        setPreferredSize(new Dimension(170, 0));

        JLabel title = new JLabel("PALETTE");
        title.setFont(new Font("SansSerif", Font.BOLD, 11));
        title.setForeground(Color.GRAY);
        title.setAlignmentX(CENTER_ALIGNMENT);

        currentToolLabel = new JLabel("SELECT");
        currentToolLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        currentToolLabel.setForeground(new Color(40, 80, 160));
        currentToolLabel.setAlignmentX(CENTER_ALIGNMENT);

        add(Box.createVerticalStrut(6));
        add(title);
        add(Box.createVerticalStrut(4));
        add(currentToolLabel);
        add(Box.createVerticalStrut(14));

        addSectionLabel("Actions");
        addToolButton("Select / Toggle", Tool.SELECT);
        addToolButton("Connect Nodes", Tool.WIRE);
        addToolButton("Delete", Tool.DELETE);

        add(Box.createVerticalStrut(10));
        addSectionLabel("Gates");
        addToolButton("AND Gate", Tool.ADD_AND);
        addToolButton("OR Gate", Tool.ADD_OR);
        addToolButton("NOT Gate", Tool.ADD_NOT);
        addToolButton("XOR Gate", Tool.ADD_XOR);

        add(Box.createVerticalStrut(10));
        addSectionLabel("I/O");
        addToolButton("Switch", Tool.ADD_SWITCH);
        addToolButton("LED", Tool.ADD_LED);
    }

    private void addSectionLabel(String text) {
        JLabel lbl = new JLabel(text.toUpperCase());
        lbl.setFont(new Font("SansSerif", Font.BOLD, 10));
        lbl.setForeground(Color.GRAY);
        lbl.setAlignmentX(CENTER_ALIGNMENT);
        add(lbl);
        add(Box.createVerticalStrut(5));
    }

    private void addToolButton(String text, Tool tool) {
        JButton btn = new JButton(text);
        btn.setAlignmentX(CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(155, 32));
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 12));
        btn.addActionListener(e -> {
            selectedTool = tool;
            currentToolLabel.setText(tool.name().replace("ADD_", ""));
            if (onToolChanged != null) {
                onToolChanged.accept(tool.name().replace("ADD_", ""));
            }
        });
        add(btn);
        add(Box.createVerticalStrut(5));
    }

    public void setOnToolChanged(Consumer<String> callback) {
        this.onToolChanged = callback;
    }

    public Tool getSelectedTool() {
        return selectedTool;
    }
}
