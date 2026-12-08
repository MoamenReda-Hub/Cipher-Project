
        package org.example.security;

import java.nio.charset.StandardCharsets;

public class PasswordHashing {

    private static final int ITERATIONS = 100_000;
    private static final int SALT_LENGTH = 16;
    private static final int HASH_LENGTH = 32;

    public static String hashPassword(String password) {

        byte[] passwordBytes =
                password.getBytes(StandardCharsets.UTF_8);

        byte[] salt =
                SaltGenerator.generateSalt(SALT_LENGTH);

        byte[] hash = PBKDF2.deriveKey(
                passwordBytes,
                salt,
                ITERATIONS,
                HASH_LENGTH
        );

        // Combine Salt and Hash
        return toHex(salt) + ":" + toHex(hash);
    }

    public static boolean verifyPassword(
            String password,
            String storedPassword
    ) {

        try {

            String[] parts = storedPassword.split(":");

            if (parts.length != 2) {
                return false;
            }

            byte[] salt = fromHex(parts[0]);
            byte[] expectedHash = fromHex(parts[1]);

            if (salt.length != SALT_LENGTH ||
                    expectedHash.length != HASH_LENGTH) {
                return false;
            }

            byte[] passwordBytes =
                    password.getBytes(StandardCharsets.UTF_8);

            byte[] actualHash = PBKDF2.deriveKey(
                    passwordBytes,
                    salt,
                    ITERATIONS,
                    HASH_LENGTH
            );

            return constantTimeEquals(
                    actualHash,
                    expectedHash
            );

        } catch (Exception e) {
            return false;
        }
    }

    public static String toHex(byte[] bytes) {

        StringBuilder result = new StringBuilder();

        for (byte b : bytes) {
            result.append(
                    String.format("%02x", b & 0xff)
            );
        }

        return result.toString();
    }

    public static byte[] fromHex(String hex) {

        if (hex == null || hex.length() % 2 != 0) {
            throw new IllegalArgumentException("Invalid hex");
        }

        byte[] result = new byte[hex.length() / 2];

        for (int i = 0; i < result.length; i++) {

            int high = Character.digit(hex.charAt(i * 2), 16);
            int low = Character.digit(hex.charAt(i * 2 + 1), 16);

            if (high < 0 || low < 0) {
                throw new IllegalArgumentException("Invalid hex");
            }

            result[i] = (byte) ((high << 4) | low);
        }

        return result;
    }

    private static boolean constantTimeEquals(
            byte[] a, byte[] b) {

        if (a.length != b.length) {
            return false;
        }

        int difference = 0;

        for (int i = 0; i < a.length; i++) {
            difference |= a[i] ^ b[i];
        }

        return difference == 0;
    }
}
