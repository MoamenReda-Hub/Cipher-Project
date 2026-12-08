package org.example;



import org.example.ui.LoginPanel;
import org.example.ui.SignupPanel;

import javax.swing.*;

public class Main {

    public static JFrame frame;

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            frame = new JFrame("Secure Password System");

            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            frame.setSize(500, 550);

            frame.setLocationRelativeTo(null);

            frame.setResizable(false);

            showLogin();

            frame.setVisible(true);
        });
    }

    public static void showLogin() {

        frame.setContentPane(new LoginPanel());

        frame.revalidate();
        frame.repaint();
    }

    public static void showSignup() {

        frame.setContentPane(new SignupPanel());

        frame.revalidate();
        frame.repaint();
    }
}
