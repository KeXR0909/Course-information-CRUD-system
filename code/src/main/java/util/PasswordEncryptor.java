package util;
public class PasswordEncryptor {
    private static final byte ENCRYPTION_KEY = 0x55;

    public static String encrypt(String password) {
        if (password == null || password.isEmpty()) {
            return password;
        }
        
        byte[] bytes = password.getBytes();
        byte[] encrypted = new byte[bytes.length];
        
        for (int i = 0; i < bytes.length; i++) {
            encrypted[i] = (byte)(bytes[i] ^ ENCRYPTION_KEY);
        }
        
        return bytesToHex(encrypted);
    }

    public static String decrypt(String encryptedPassword) {
        if (encryptedPassword == null || encryptedPassword.isEmpty()) {
            return encryptedPassword;
        }
        
        byte[] encrypted = hexToBytes(encryptedPassword);
        byte[] decrypted = new byte[encrypted.length];
        
        for (int i = 0; i < encrypted.length; i++) {
            decrypted[i] = (byte)(encrypted[i] ^ ENCRYPTION_KEY);
        }
        
        return new String(decrypted);
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private static byte[] hexToBytes(String hex) {
        int len = hex.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte)((Character.digit(hex.charAt(i), 16) << 4)
                             + Character.digit(hex.charAt(i+1), 16));
        }
        return data;
    }
}