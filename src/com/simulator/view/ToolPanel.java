package com.simulator.view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ToolPanel extends JPanel {
    private Tool selectedTool = Tool.SELECT;
    private final JLabel currentToolLabel;

    public ToolPanel() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createTitledBorder("Component Palette"));

        currentToolLabel = new JLabel("Mode: " + selectedTool.name());
        currentToolLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        add(Box.createVerticalStrut(10));
        add(currentToolLabel);
        add(Box.createVerticalStrut(20));

        addToolButton("Select / Toggle Switch", Tool.SELECT);
        addToolButton("Wire (Connect Nodes)", Tool.WIRE);
        addToolButton("Delete", Tool.DELETE);
        
        add(Box.createVerticalStrut(20));
        add(new JSeparator(SwingConstants.HORIZONTAL));
        add(Box.createVerticalStrut(20));

        addToolButton("AND Gate", Tool.ADD_AND);
        addToolButton("OR Gate", Tool.ADD_OR);
        addToolButton("NOT Gate", Tool.ADD_NOT);
        addToolButton("XOR Gate", Tool.ADD_XOR);
        addToolButton("Switch", Tool.ADD_SWITCH);
        addToolButton("LED", Tool.ADD_LED);
    }

    private void addToolButton(String text, Tool tool) {
        JButton btn = new JButton(text);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(180, 40));
        btn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                selectedTool = tool;
                currentToolLabel.setText("Mode: " + selectedTool.name());
            }
        });
        add(btn);
        add(Box.createVerticalStrut(10));
    }

    public Tool getSelectedTool() {
        return selectedTool;
    }
}
