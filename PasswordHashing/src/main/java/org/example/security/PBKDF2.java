package org.example.security;




import java.util.Arrays;

public class PBKDF2 {

    public static byte[] deriveKey(
            byte[] password,
            byte[] salt,
            int iterations,
            int keyLength
    ) {

        if (iterations <= 0 || keyLength <= 0) {
            throw new IllegalArgumentException(
                    "Invalid PBKDF2 parameters"
            );
        }

        int hashLength = 32;

        int blocks = (keyLength + hashLength - 1)
                / hashLength;

        byte[] output = new byte[keyLength];

        for (int block = 1; block <= blocks; block++) {

            byte[] blockInput = Arrays.copyOf(
                    salt, salt.length + 4
            );

            blockInput[salt.length] =
                    (byte) (block >>> 24);

            blockInput[salt.length + 1] =
                    (byte) (block >>> 16);

            blockInput[salt.length + 2] =
                    (byte) (block >>> 8);

            blockInput[salt.length + 3] =
                    (byte) block;

            byte[] u = HMAC.calculate(password, blockInput);

            byte[] t = u.clone();

            for (int i = 1; i < iterations; i++) {

                u = HMAC.calculate(password, u);

                for (int j = 0; j < hashLength; j++) {
                    t[j] ^= u[j];
                }
            }

            int offset = (block - 1) * hashLength;

            int length = Math.min(
                    hashLength, keyLength - offset
            );

            System.arraycopy(
                    t, 0, output, offset, length
            );
        }

        return output;
    }
}
