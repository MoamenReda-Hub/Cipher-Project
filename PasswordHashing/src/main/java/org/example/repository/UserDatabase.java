package org.example.repository;

import org.example.security.PasswordHashing;
import org.example.config.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDatabase {

    public static boolean register(String username, String password) {

        String sql = """
                INSERT INTO users (username, password_hash)
                VALUES (?, ?)
                """;

        try {

            // Generate Salt + Hash
            String hash = PasswordHashing.hashPassword(password);

            try (Connection connection =
                         DatabaseConnection.getConnection();

                 PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setString(1, username);
                statement.setString(2, hash);

                statement.executeUpdate();

                return true;
            }

        } catch (SQLException e) {

            System.out.println("Registration Error: " + e.getMessage());

            return false;
        }
    }

    public static boolean login(String username, String password) {

        String sql = """
                SELECT password_hash
                FROM users
                WHERE username = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, username);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    String storedHash =
                            result.getString("password_hash");

                    return PasswordHashing.verifyPassword(
                            password,
                            storedHash
                    );
                }
            }

        } catch (SQLException e) {

            System.out.println("Login Error: " + e.getMessage());
        }

        return false;
    }
}
