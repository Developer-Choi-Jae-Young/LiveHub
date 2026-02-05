package org.example.livehub.global;

import org.example.livehub.constants.AppConstants;

import java.security.SecureRandom;

public class RandomKeyGenerator {
    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final SecureRandom random = new SecureRandom();

    private RandomKeyGenerator() {
        // Utility class - prevent instantiation
    }

    public static String generateRandomKey() {
        StringBuilder sb = new StringBuilder(AppConstants.RandomKey.KEY_LENGTH);
        for (int i = 0; i < AppConstants.RandomKey.KEY_LENGTH; i++) {
            int index = random.nextInt(CHARACTERS.length());
            sb.append(CHARACTERS.charAt(index));
        }
        return sb.toString();
    }
}
