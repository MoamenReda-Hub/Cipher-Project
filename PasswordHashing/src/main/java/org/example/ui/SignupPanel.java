package org.example.ui;



import org.example.Main;
import org.example.repository.UserDatabase;

import javax.swing.*;
import java.awt.*;

public class SignupPanel extends JPanel {

    private JTextField usernameField;

    private JPasswordField passwordField;

    private JPasswordField confirmPasswordField;

    public SignupPanel() {

        setLayout(null);

        setBackground(new Color(240, 244, 248));

        JLabel title = new JLabel("Create Account");

        title.setFont(new Font("Arial", Font.BOLD, 30));

        title.setBounds(125, 40, 300, 40);

        add(title);

        JLabel subtitle = new JLabel(
                "Create your secure account"
        );

        subtitle.setBounds(155, 85, 250, 25);

        add(subtitle);

        JLabel usernameLabel = new JLabel("Username");

        usernameLabel.setBounds(70, 135, 350, 25);

        add(usernameLabel);

        usernameField = new JTextField();

        usernameField.setBounds(70, 165, 350, 40);

        add(usernameField);

        JLabel passwordLabel = new JLabel("Password");

        passwordLabel.setBounds(70, 220, 350, 25);

        add(passwordLabel);

        passwordField = new JPasswordField();

        passwordField.setBounds(70, 250, 350, 40);

        add(passwordField);

        JLabel confirmLabel = new JLabel("Confirm Password");

        confirmLabel.setBounds(70, 305, 350, 25);

        add(confirmLabel);

        confirmPasswordField = new JPasswordField();

        confirmPasswordField.setBounds(70, 335, 350, 40);

        add(confirmPasswordField);

        JButton signupButton = new JButton("CREATE ACCOUNT");

        signupButton.setBounds(70, 395, 350, 45);

        signupButton.setBackground(new Color(40, 100, 190));

        signupButton.setForeground(Color.WHITE);

        signupButton.setFocusPainted(false);

        add(signupButton);

        JLabel loginText = new JLabel(
                "Already have an account? Login"
        );

        loginText.setBounds(125, 455, 280, 25);

        loginText.setForeground(Color.BLUE);

        loginText.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        add(loginText);

        signupButton.addActionListener(e -> signup());

        loginText.addMouseListener(
                new java.awt.event.MouseAdapter() {

                    @Override
                    public void mouseClicked(
                            java.awt.event.MouseEvent e) {

                        Main.showLogin();
                    }
                }
        );
    }

    private void signup() {

        String username = usernameField.getText().trim();

        String password = new String(
                passwordField.getPassword()
        );

        String confirmPassword = new String(
                confirmPasswordField.getPassword()
        );

        if (username.isEmpty()
                || password.isEmpty()
                || confirmPassword.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please fill in all fields."
            );

            return;
        }

        if (password.length() < 8) {

            JOptionPane.showMessageDialog(
                    this,
                    "Password must contain at least 8 characters."
            );

            return;
        }

        if (!password.equals(confirmPassword)) {

            JOptionPane.showMessageDialog(
                    this,
                    "Passwords do not match!"
            );

            return;
        }

        try {

            if (UserDatabase.register(username, password)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Account created successfully!"
                );

                Main.showLogin();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Registration failed. Please check database logs."
                );
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error: " + e.getMessage()
            );
        }

    }
}
