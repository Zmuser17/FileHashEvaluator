package filehashevaluator;

import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.UIManager;

/**
 * Практика 6 (ветвь gui-dropdown-menu). Полностью диалоговая версия:
 * файл выбирается в JFileChooser, алгоритм - из выпадающего списка
 * JOptionPane, результат выводится в отдельном окне и автоматически
 * копируется в системный буфер обмена.
 */
public class FileHashEvaluator {

    public static void main(String[] args) {
        // Set native system look and feel so windows match your OS (Windows/Mac/Linux)
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Fallback to default Java style if system look fails
        }

        // 1. Graphical File Selection
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Step 1: Select a file to hash");
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);

        int fileResponse = fileChooser.showOpenDialog(null);
        if (fileResponse != JFileChooser.APPROVE_OPTION) {
            JOptionPane.showMessageDialog(null, "No file selected. Exiting program.", "Cancelled", JOptionPane.WARNING_MESSAGE);
            return;
        }
        File selectedFile = fileChooser.getSelectedFile();

        // 2. Graphical Algorithm Selection Dropdown
        String[] algorithms = {"SHA-256", "MD5", "SHA-1", "SHA-512", "SHA-384"};
        String selectedAlgorithm = (String) JOptionPane.showInputDialog(
                null,
                "Step 2: Choose the hash algorithm to apply:",
                "Select Algorithm",
                JOptionPane.QUESTION_MESSAGE,
                null,
                algorithms, // The options array
                algorithms[0] // Default choice
        );

        // If user canceled the dropdown menu
        if (selectedAlgorithm == null) {
            JOptionPane.showMessageDialog(null, "No algorithm chosen. Exiting program.", "Cancelled", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 3. Calculate, Copy to Clipboard, and Display Results
        try {
            String hashResult = calculateFileHash(selectedFile.getAbsolutePath(), selectedAlgorithm);

            // AUTOMATICALLY COPY TO CLIPBOARD
            copyToClipboard(hashResult);

            // Build a formatted message string notifying the user it's copied
            String resultMessage = String.format(
                    "File: %s\n\nAlgorithm: %s\n\nHash Result (Copied to Clipboard!):\n%s",
                    selectedFile.getName(),
                    selectedAlgorithm,
                    hashResult
            );

            // Show result window
            JOptionPane.showMessageDialog(null, resultMessage, "Hash Computation Complete", JOptionPane.INFORMATION_MESSAGE);

        } catch (NoSuchAlgorithmException e) {
            JOptionPane.showMessageDialog(null, "The algorithm is not supported.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error reading file: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Copies a string directly to the operating system's system clipboard.
     */
    public static void copyToClipboard(String text) {
        StringSelection stringSelection = new StringSelection(text);
        Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
        clipboard.setContents(stringSelection, null);
    }

    /**
     * Computes the hash of a file using a streaming buffer.
     */
    public static String calculateFileHash(String filePath, String algorithm)
            throws NoSuchAlgorithmException, IOException {

        MessageDigest digest = MessageDigest.getInstance(algorithm);

        byte[] buffer = new byte[8192]; // 8 KB buffer
        int bytesRead;

        try (InputStream fis = new FileInputStream(filePath)) {
            while ((bytesRead = fis.read(buffer)) != -1) {
                digest.update(buffer, 0, bytesRead);
            }
        }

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
