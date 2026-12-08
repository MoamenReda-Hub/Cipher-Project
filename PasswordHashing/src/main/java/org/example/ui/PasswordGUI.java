
package org.example.ui;

import org.example.security.PasswordHashing;

import javax.swing.*;
import java.awt.*;

public class PasswordGUI extends JFrame {

    private JPasswordField passwordField;
    private JPasswordField verifyField;

    private JTextArea hashArea;

    private JLabel statusLabel;

    private String savedHash;

    private JButton hashButton;
    private JButton verifyButton;

    public PasswordGUI() {

        setTitle("Password Hashing System");
        setSize(650, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        createGUI();
    }

    private void createGUI() {

        JPanel mainPanel = new JPanel();

        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));

        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(25, 30, 25, 30)
        );

        mainPanel.setBackground(new Color(245, 247, 250));

        JLabel title = new JLabel("Password Hashing System");

        title.setFont(new Font("Arial", Font.BOLD, 25));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        mainPanel.add(title);
        mainPanel.add(Box.createVerticalStrut(25));

        // Password Input

        JLabel passwordLabel = new JLabel("Enter Password");
        passwordLabel.setFont(new Font("Arial", Font.BOLD, 15));

        mainPanel.add(passwordLabel);

        passwordField = new JPasswordField();

        passwordField.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 38)
        );

        mainPanel.add(passwordField);
        mainPanel.add(Box.createVerticalStrut(15));

        // Hash Button

        hashButton = new JButton("Hash Password");

        hashButton.setFont(new Font("Arial", Font.BOLD, 15));
        hashButton.setBackground(new Color(35, 100, 180));
        hashButton.setForeground(Color.WHITE);
        hashButton.setFocusPainted(false);
        hashButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        hashButton.addActionListener(e -> hashPassword());

        mainPanel.add(hashButton);
        mainPanel.add(Box.createVerticalStrut(20));

        // Hash Result

        JLabel hashLabel = new JLabel("Password Hash (Salt + Hash)");

        hashLabel.setFont(new Font("Arial", Font.BOLD, 14));

        mainPanel.add(hashLabel);

        hashArea = createTextArea();

        mainPanel.add(new JScrollPane(hashArea));
        mainPanel.add(Box.createVerticalStrut(25));

        // Verify Password

        JLabel verifyLabel = new JLabel(
                "Enter Password Again to Verify"
        );

        verifyLabel.setFont(new Font("Arial", Font.BOLD, 14));

        mainPanel.add(verifyLabel);

        verifyField = new JPasswordField();

        verifyField.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 38)
        );

        mainPanel.add(verifyField);
        mainPanel.add(Box.createVerticalStrut(15));

        verifyButton = new JButton("Verify Password");

        verifyButton.setFont(new Font("Arial", Font.BOLD, 15));
        verifyButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        verifyButton.setEnabled(false);

        verifyButton.addActionListener(e -> verifyPassword());

        mainPanel.add(verifyButton);
        mainPanel.add(Box.createVerticalStrut(20));

        // Status

        statusLabel = new JLabel("Ready");

        statusLabel.setFont(new Font("Arial", Font.BOLD, 15));
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        mainPanel.add(statusLabel);
        mainPanel.add(Box.createVerticalStrut(15));

        // Clear Button

        JButton clearButton = new JButton("Clear");

        clearButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        clearButton.addActionListener(e -> clearFields());

        mainPanel.add(clearButton);

        add(mainPanel);
    }

    private JTextArea createTextArea() {

        JTextArea area = new JTextArea(3, 40);

        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);

        area.setFont(new Font("Monospaced", Font.PLAIN, 12));

        area.setBorder(
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        );

        return area;
    }

    private void hashPassword() {

        String password = new String(passwordField.getPassword());

        if (password.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a password."
            );

            return;
        }

        hashButton.setEnabled(false);
        verifyButton.setEnabled(false);

        statusLabel.setText("Generating hash...");

        new SwingWorker<String, Void>() {

            @Override
            protected String doInBackground() {

                return PasswordHashing.hashPassword(password);
            }

            @Override
            protected void done() {

                try {

                    savedHash = get();

                    hashArea.setText(savedHash);

                    verifyButton.setEnabled(true);

                    statusLabel.setText(
                            "Password hashed successfully!"
                    );

                    statusLabel.setForeground(
                            new Color(0, 140, 60)
                    );

                } catch (Exception ex) {

                    statusLabel.setText("Hashing failed.");

                    JOptionPane.showMessageDialog(
                            PasswordGUI.this,
                            "Error: " + ex.getMessage()
                    );

                } finally {

                    hashButton.setEnabled(true);
                }
            }

        }.execute();
    }

    private void verifyPassword() {

        if (savedHash == null) {
            return;
        }

        String password = new String(verifyField.getPassword());

        if (password.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a password to verify."
            );

            return;
        }

        verifyButton.setEnabled(false);

        statusLabel.setText("Verifying...");

        new SwingWorker<Boolean, Void>() {

            @Override
            protected Boolean doInBackground() {

                return PasswordHashing.verifyPassword(
                        password,
                        savedHash
                );
            }

            @Override
            protected void done() {

                try {

                    boolean valid = get();

                    if (valid) {

                        statusLabel.setText("Password Matched!");

                        statusLabel.setForeground(
                                new Color(0, 140, 60)
                        );

                    } else {

                        statusLabel.setText(
                                "Password Does Not Match!"
                        );

                        statusLabel.setForeground(Color.RED);
                    }

                } catch (Exception ex) {

                    statusLabel.setText("Verification failed.");

                } finally {

                    verifyButton.setEnabled(true);
                }
            }

        }.execute();
    }

    private void clearFields() {

        passwordField.setText("");
        verifyField.setText("");
        hashArea.setText("");

        savedHash = null;

        verifyButton.setEnabled(false);

        statusLabel.setText("Ready");
        statusLabel.setForeground(Color.BLACK);
    }
}
