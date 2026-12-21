package util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class passwordHashing {

    public static String generateSHA256Hash(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] encodedhash = digest.digest(input.getBytes());

            StringBuilder hexString = new StringBuilder();

            for (byte b : encodedhash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }

            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    public static boolean verifyPassword(String givenPassword, String storedHash) {
        String enteredHash = generateSHA256Hash(givenPassword);
        return enteredHash.equals(storedHash);
    }

}
