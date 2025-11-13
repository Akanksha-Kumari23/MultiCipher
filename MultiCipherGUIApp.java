import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.nio.file.*;
public class MultiCipherGUIApp extends JFrame {
    private JTextField caesarKeyField, vigenereKeyField, imagePathField, savePathField;
    private JTextArea inputArea, outputArea;
    private File imageKeyFile, saveFile;
    public MultiCipherGUIApp() {
        setTitle("Triple Cipher Encryption Tool");
        setSize(750, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(9, 2, 10, 10));
        getContentPane().setBackground(new Color(173, 216, 230));
        add(createColoredLabel("Enter Caesar Key (Number):"));
        caesarKeyField = new JTextField();
        caesarKeyField.setBackground(Color.WHITE);
        caesarKeyField.setForeground(Color.BLACK);
        add(caesarKeyField);
        add(createColoredLabel("Enter Vigenère Key (Text):"));
        vigenereKeyField = new JTextField();
        vigenereKeyField.setBackground(Color.WHITE);
        vigenereKeyField.setForeground(Color.BLACK);
        add(vigenereKeyField);
        add(createColoredLabel("Enter Image Key Path"));
        imagePathField = new JTextField();
        imagePathField.setBackground(Color.WHITE);
        imagePathField.setForeground(Color.BLACK);
        add(imagePathField);
        add(createColoredLabel("Enter Message:"));
        inputArea = new JTextArea();
        inputArea.setBackground(Color.WHITE);
        inputArea.setForeground(Color.BLACK);
        add(new JScrollPane(inputArea));
        add(createColoredLabel("Output:"));
        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setBackground(Color.WHITE);
        outputArea.setForeground(Color.BLACK);
        add(new JScrollPane(outputArea));
        add(createColoredLabel("Enter Save Path for Encrypted File"));
        savePathField = new JTextField();
        savePathField.setBackground(Color.WHITE);
        savePathField.setForeground(Color.BLACK);
        add(savePathField);
        GradientButton encryptButton = new GradientButton("Encrypt & Save");
        GradientButton decryptButton = new GradientButton("Decrypt");
        add(encryptButton);
        add(decryptButton);
        encryptButton.addActionListener(e -> encryptMessage());
        decryptButton.addActionListener(e -> decryptMessage());
        setVisible(true);
    }
    private static class GradientButton extends JButton {
        public GradientButton(String text) {
            super(text);
            setForeground(Color.BLACK);
            setFont(new Font("Arial", Font.BOLD, 16));
            setContentAreaFilled(false);
            setFocusPainted(false);
        }
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color startColor = new Color(100, 200, 100);
            Color endColor = new Color(144, 238, 144);
            GradientPaint gradient = new GradientPaint(0, 0, startColor, 0, getHeight(), endColor);
            g2.setPaint(gradient);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
            g2.setColor(Color.BLACK);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 15, 15);
            super.paintComponent(g2);
            g2.dispose();
        }}
    private JLabel createColoredLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.BLACK);
        label.setFont(new Font("Arial", Font.BOLD, 16));
        return label;
    }
    private void encryptMessage() {
        try {
            String caesarKeyText = caesarKeyField.getText().trim();
            if (caesarKeyText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Error: Caesar key cannot be empty. Please enter a number.");
                return;
            }
            int caesarKey;
            try {
                caesarKey = Integer.parseInt(caesarKeyText);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Error: Caesar key must be a valid integer (e.g., 3).");
                return;
            }
            String vigenereKey = vigenereKeyField.getText().trim();
            if (vigenereKey.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Error: Vigenère key cannot be empty. Please enter text.");
                return;
            }
            String imagePath = imagePathField.getText().trim();
            if (imagePath.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Error: Image key path cannot be empty. Please enter a valid file path.");
                return;
            }
            imageKeyFile = new File(imagePath);
            if (!imageKeyFile.exists() || !imageKeyFile.canRead()) {
                JOptionPane.showMessageDialog(this, "Error: Image file does not exist or cannot be read. Please check the path.");
                return;
            }
            String savePath = savePathField.getText().trim();
            if (savePath.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Error: Save path cannot be empty. Please enter a valid file path.");
                return;
            }
            saveFile = new File(savePath);
            String plaintext = inputArea.getText();
            if (plaintext.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Error: Message cannot be empty.");
                return;
            }
            String caesarEncrypted = caesarEncrypt(plaintext, caesarKey);
            String vigenereEncrypted = vigenereEncrypt(caesarEncrypted, vigenereKey);
            String finalEncrypted = vernamEncrypt(vigenereEncrypted, imageKeyFile);
            outputArea.setText(finalEncrypted);
            saveEncryptedToFile(finalEncrypted, saveFile);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }}
    private void decryptMessage() {
        try {
            String caesarKeyText = caesarKeyField.getText().trim();
            if (caesarKeyText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Error: Caesar key cannot be empty. Please enter a number.");
                return;
            }
            int caesarKey;
            try {
                caesarKey = Integer.parseInt(caesarKeyText);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Error: Caesar key must be a valid integer (e.g., 3).");
                return;
            }
            String vigenereKey = vigenereKeyField.getText().trim();
            if (vigenereKey.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Error: Vigenère key cannot be empty. Please enter text.");
                return;
            }
            String imagePath = imagePathField.getText().trim();
            if (imagePath.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Error: Image key path cannot be empty. Please enter a valid file path.");
                return;
            }
            imageKeyFile = new File(imagePath);
            if (!imageKeyFile.exists() || !imageKeyFile.canRead()) {
                JOptionPane.showMessageDialog(this, "Error: Image file does not exist or cannot be read. Please check the path.");
                return;
            }
            String ciphertext = inputArea.getText();
            if (ciphertext.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Error: Ciphertext cannot be empty.");
                return;
            }
            String vernamDecrypted = vernamDecrypt(ciphertext, imageKeyFile);
            String vigenereDecrypted = vigenereDecrypt(vernamDecrypted, vigenereKey);
            String finalDecrypted = caesarDecrypt(vigenereDecrypted, caesarKey);
            outputArea.setText(finalDecrypted);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }}
    private String caesarEncrypt(String text, int shift) {
        StringBuilder result = new StringBuilder();
        for (char c : text.toUpperCase().toCharArray()) {
            if (Character.isLetter(c)) {
                char ch = (char) ((c - 'A' + shift) % 26 + 'A');
                result.append(ch);
            } else result.append(c);
        }
        return result.toString();
    }
    private String caesarDecrypt(String text, int shift) {
        return caesarEncrypt(text, 26 - shift);
    }
    private String vigenereEncrypt(String text, String key) {
        StringBuilder result = new StringBuilder();
        key = key.toUpperCase();
        int keyIndex = 0;
        for (char c : text.toUpperCase().toCharArray()) {
            if (Character.isLetter(c)) {
                int shift = key.charAt(keyIndex % key.length()) - 'A';
                char encryptedChar = (char) ((c - 'A' + shift) % 26 + 'A');
                result.append(encryptedChar);
                keyIndex++;
            } else result.append(c);
        }
        return result.toString();
    }
    private String vigenereDecrypt(String text, String key) {
        StringBuilder result = new StringBuilder();
        key = key.toUpperCase();
        int keyIndex = 0;
        for (char c : text.toUpperCase().toCharArray()) {
            if (Character.isLetter(c)) {
                int shift = key.charAt(keyIndex % key.length()) - 'A';
                char decryptedChar = (char) ((c - 'A' - shift + 26) % 26 + 'A');
                result.append(decryptedChar);
                keyIndex++;
            } else result.append(c);
        }
        return result.toString();
    }
    private String vernamEncrypt(String text, File imageFile) throws IOException {
        byte[] keyBytes = Files.readAllBytes(imageFile.toPath());
        byte[] textBytes = text.getBytes();
        byte[] result = new byte[textBytes.length];
        for (int i = 0; i < textBytes.length; i++) {
            result[i] = (byte) (textBytes[i] ^ keyBytes[i % keyBytes.length]);
        }
        return java.util.Base64.getEncoder().encodeToString(result);
    }
    private String vernamDecrypt(String base64Cipher, File imageFile) throws IOException {
        byte[] cipherBytes = java.util.Base64.getDecoder().decode(base64Cipher);
        byte[] keyBytes = Files.readAllBytes(imageFile.toPath());
        byte[] result = new byte[cipherBytes.length];
        for (int i = 0; i < cipherBytes.length; i++) {
            result[i] = (byte) (cipherBytes[i] ^ keyBytes[i % keyBytes.length]);
        }
        return new String(result);
    }
    private void saveEncryptedToFile(String encryptedText, File destinationFile) {
        try (FileWriter writer = new FileWriter(destinationFile)) {
            writer.write(encryptedText);
            JOptionPane.showMessageDialog(this, "Encrypted message saved at: " + destinationFile.getAbsolutePath());
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving file: " + e.getMessage());
        }
    }
    public static void main(String[] args) {
        new MultiCipherGUIApp();
    }
}