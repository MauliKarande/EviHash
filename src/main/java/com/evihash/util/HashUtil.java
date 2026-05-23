package com.evihash.util;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@Component
public class HashUtil {
    
    private static final String SHA_256 = "SHA-256";
    
    /**
     * Generate SHA-256 hash from MultipartFile
     */
    public String generateHash(MultipartFile file) throws IOException, NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance(SHA_256);
        
        try (InputStream is = file.getInputStream()) {
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = is.read(buffer)) != -1) {
                digest.update(buffer, 0, bytesRead);
            }
        }
        
        byte[] hashBytes = digest.digest();
        return bytesToHex(hashBytes);
    }
    
    /**
     * Generate SHA-256 hash from file path
     */
    public String generateHash(Path filePath) throws IOException, NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance(SHA_256);
        
        try (InputStream is = Files.newInputStream(filePath)) {
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = is.read(buffer)) != -1) {
                digest.update(buffer, 0, bytesRead);
            }
        }
        
        byte[] hashBytes = digest.digest();
        return bytesToHex(hashBytes);
    }
    
    /**
     * Generate SHA-256 hash from byte array
     */
    public String generateHash(byte[] data) throws NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance(SHA_256);
        byte[] hashBytes = digest.digest(data);
        return bytesToHex(hashBytes);
    }
    
    /**
     * Compare two hashes and return match percentage
     * For SHA-256, it's either 100% match or 0% (hash is completely different)
     */
    public double compareHashes(String originalHash, String newHash) {
        if (originalHash == null || newHash == null) {
            return 0.0;
        }
        
        if (originalHash.equalsIgnoreCase(newHash)) {
            return 100.0;
        }
        
        // Calculate character-by-character similarity (for display purposes)
        // In reality, even 1 bit change results in completely different hash
        int matchCount = 0;
        String hash1 = originalHash.toLowerCase();
        String hash2 = newHash.toLowerCase();
        
        int minLength = Math.min(hash1.length(), hash2.length());
        for (int i = 0; i < minLength; i++) {
            if (hash1.charAt(i) == hash2.charAt(i)) {
                matchCount++;
            }
        }
        
        // If hashes don't match exactly, return 0% (tampered)
        // The character comparison above is just informational
        return originalHash.equalsIgnoreCase(newHash) ? 100.0 : 0.0;
    }
    
    /**
     * Check if evidence is authentic (hashes match exactly)
     */
    public boolean isAuthentic(String originalHash, String newHash) {
        return originalHash != null && originalHash.equalsIgnoreCase(newHash);
    }
    
    /**
     * Convert byte array to hexadecimal string
     */
    private String bytesToHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }
}
