package com.simulator.view;

import javax.swing.*;
import java.awt.*;

public class StatusBar extends JPanel {
    private final JLabel messageLabel;
    private final JLabel modeLabel;

    public StatusBar() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(3, 8, 3, 8)
        ));
        setBackground(new Color(245, 245, 245));

        messageLabel = new JLabel("Ready. Select a tool from the palette to begin.");
        messageLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));

        modeLabel = new JLabel("Mode: SELECT");
        modeLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        modeLabel.setForeground(new Color(60, 100, 180));

        add(messageLabel, BorderLayout.WEST);
        add(modeLabel, BorderLayout.EAST);
    }

    public void setMessage(String message) {
        messageLabel.setText(message);
    }

    public void setMode(String mode) {
        modeLabel.setText("Mode: " + mode);
    }
}
