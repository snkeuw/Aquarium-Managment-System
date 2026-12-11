package com.oceanarium.ui;

import com.oceanarium.service.OceanariumManager;
import javax.swing.*;

import java.awt.*;

public class LoginWindow extends JFrame {
    OceanariumManager manager;

    public LoginWindow(OceanariumManager manager) {
        this.manager = manager;
        setTitle("Oceanarium - Login");
        setSize(300, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel loginLabel = new JLabel("Login:");
        JLabel passLabel = new JLabel("Password:");
        JTextField loginField = new JTextField(15);
        JPasswordField passField = new JPasswordField(15);
        JButton loginButton = new JButton("Login");
        JLabel errorLabel = new JLabel("");
        errorLabel.setForeground(Color.RED);
        loginButton.addActionListener(e -> {
            String login = loginField.getText();
            String pass = new String(passField.getPassword());

            if (login.equals("admin") && pass.equals("admin123")) {
                new AdminWindow(manager);
                dispose(); // zamknij okno logowania
            } else if (login.equals("user") && pass.equals("user123")) {
                new UserWindow(manager);
                dispose();
            } else {
                errorLabel.setText("Invalid login or password!");
            }
        });

        JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.add(loginLabel);
        panel.add(loginField);
        panel.add(passLabel);
        panel.add(passField);
        panel.add(errorLabel);
        panel.add(new JLabel()); // puste miejsce
        panel.add(loginButton);

        add(panel);
        setVisible(true);
    }
}