package filehashevaluator;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Scanner;

/**
 * Практика 6. Консольная утилита для вычисления хэш-функции файла.
 */
public class FileHashEvaluator {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // 1. Get the file path from the user
        System.out.print("Enter the full path to the file: ");
        String filePath = scanner.nextLine().trim();

        // 2. Get the desired hash algorithm
        System.out.print("Enter the algorithm (e.g., SHA-256, MD5, SHA-1): ");
        String algorithm = scanner.nextLine().trim();

        try {
            System.out.println("\nCalculating hash... Please wait.");
            String hashResult = calculateFileHash(filePath, algorithm);

            System.out.println("\n--- Results ---");
            System.out.println("File: " + filePath);
            System.out.println(algorithm.toUpperCase() + " Hash: " + hashResult);

        } catch (NoSuchAlgorithmException e) {
            System.err.println("Error: The algorithm '" + algorithm + "' is not supported.");
        } catch (IOException e) {
            System.err.println("Error reading the file: " + e.getMessage());
        } finally {
            scanner.close();
        }
    }

    /**
     * Computes the hash of a file using a streaming buffer to handle large files efficiently.
     */
    public static String calculateFileHash(String filePath, String algorithm)
            throws NoSuchAlgorithmException, IOException {

        MessageDigest digest = MessageDigest.getInstance(algorithm);

        // Use a buffer so we don't load the entire file into memory at once
        byte[] buffer = new byte[8192];
        int bytesRead;

        try (InputStream fis = new FileInputStream(filePath)) {
            while ((bytesRead = fis.read(buffer)) != -1) {
                digest.update(buffer, 0, bytesRead);
            }
        }

        // Complete the hash computation
        byte[] hashBytes = digest.digest();

        // Convert the byte array into a readable Hexadecimal string
        StringBuilder hexString = new StringBuilder();
        for (byte b : hashBytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }

        return hexString.toString();
    }
}
