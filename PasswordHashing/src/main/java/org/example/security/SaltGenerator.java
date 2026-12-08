package org.example.security;

import java.security.SecureRandom;

public class SaltGenerator {

    private static final SecureRandom RANDOM =
            new SecureRandom();

    public static byte[] generateSalt(int length) {
        byte[] salt = new byte[length];
        RANDOM.nextBytes(salt);
        return salt;
    }
}
