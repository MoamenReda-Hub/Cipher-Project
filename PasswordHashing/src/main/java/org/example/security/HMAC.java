package org.example.security;




import java.util.Arrays;

public class HMAC {

    private static final int BLOCK_SIZE = 64;

    public static byte[] calculate(byte[] key, byte[] message) {

        if (key.length > BLOCK_SIZE) {
            key = SHA256.hash(key);
        }

        byte[] paddedKey = new byte[BLOCK_SIZE];

        System.arraycopy(
                key, 0, paddedKey, 0, key.length
        );

        byte[] innerPad = new byte[BLOCK_SIZE];
        byte[] outerPad = new byte[BLOCK_SIZE];

        for (int i = 0; i < BLOCK_SIZE; i++) {
            innerPad[i] = (byte) (paddedKey[i] ^ 0x36);
            outerPad[i] = (byte) (paddedKey[i] ^ 0x5c);
        }

        byte[] innerData = combine(innerPad, message);
        byte[] innerHash = SHA256.hash(innerData);

        byte[] outerData = combine(outerPad, innerHash);

        return SHA256.hash(outerData);
    }

    private static byte[] combine(byte[] a, byte[] b) {

        byte[] result = Arrays.copyOf(a, a.length + b.length);

        System.arraycopy(
                b, 0, result, a.length, b.length
        );

        return result;
    }
}

