package org.example.ui;



import org.example.Main;
import org.example.repository.UserDatabase;

import javax.swing.*;
import java.awt.*;

public class LoginPanel extends JPanel {

    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginPanel() {

        setLayout(null);
        setBackground(new Color(240, 244, 248));

        JLabel title = new JLabel("Welcome Back");

        title.setFont(new Font("Arial", Font.BOLD, 30));
        title.setBounds(130, 50, 250, 40);

        add(title);

        JLabel subtitle = new JLabel("Login to your account");

        subtitle.setBounds(165, 95, 200, 25);

        add(subtitle);

        JLabel usernameLabel = new JLabel("Username");

        usernameLabel.setBounds(70, 160, 350, 25);

        add(usernameLabel);

        usernameField = new JTextField();

        usernameField.setBounds(70, 190, 350, 40);

        add(usernameField);

        JLabel passwordLabel = new JLabel("Password");

        passwordLabel.setBounds(70, 250, 350, 25);

        add(passwordLabel);

        passwordField = new JPasswordField();

        passwordField.setBounds(70, 280, 350, 40);

        add(passwordField);

        JButton loginButton = new JButton("LOGIN");

        loginButton.setBounds(70, 350, 350, 45);

        loginButton.setBackground(new Color(40, 100, 190));

        loginButton.setForeground(Color.WHITE);

        loginButton.setFocusPainted(false);

        add(loginButton);

        JLabel signupText = new JLabel(
                "Don't have an account? Sign Up"
        );

        signupText.setBounds(125, 420, 280, 30);

        signupText.setForeground(Color.BLUE);

        signupText.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        add(signupText);

        loginButton.addActionListener(e -> login());

        signupText.addMouseListener(
                new java.awt.event.MouseAdapter() {

                    @Override
                    public void mouseClicked(
                            java.awt.event.MouseEvent e) {

                        Main.showSignup();
                    }
                }
        );
    }

    private void login() {

        String username = usernameField.getText().trim();

        String password = new String(
                passwordField.getPassword()
        );

        if (username.isEmpty() || password.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please fill in all fields."
            );

            return;
        }

        if (UserDatabase.login(username, password)) {

            JOptionPane.showMessageDialog(
                    this,
                    "Login Successful! Welcome " + username
            );

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Invalid username or password."
            );
        }
    }
}

