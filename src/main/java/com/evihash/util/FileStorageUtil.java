package com.evihash.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Component
public class FileStorageUtil {
    
    @Value("${file.upload-dir:./uploads}")
    private String uploadDir;
    
    private Path uploadPath;
    
    @PostConstruct
    public void init() {
        uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(uploadPath);
        } catch (IOException e) {
            throw new RuntimeException("Could not create upload directory!", e);
        }
    }
    
    /**
     * Store file and return the stored file path
     */
    public String storeFile(MultipartFile file, Long firId) throws IOException {
        // Create FIR-specific directory
        Path firDir = uploadPath.resolve("fir_" + firId);
        Files.createDirectories(firDir);
        
        // Generate unique filename
        String originalFilename = file.getOriginalFilename();
        String extension = getFileExtension(originalFilename);
        String uniqueFilename = UUID.randomUUID().toString() + "_" + System.currentTimeMillis() + extension;
        
        // Store file
        Path targetLocation = firDir.resolve(uniqueFilename);
        Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
        
        return targetLocation.toString();
    }
    
    /**
     * Get file extension
     */
    public String getFileExtension(String filename) {
        if (filename == null || filename.lastIndexOf('.') == -1) {
            return "";
        }
        return filename.substring(filename.lastIndexOf('.'));
    }
    
    /**
     * Get file type category
     */
    public String getFileType(String filename) {
        String extension = getFileExtension(filename).toLowerCase();
        
        if (extension.matches("\\.(jpg|jpeg|png|gif|bmp|webp)")) {
            return "image";
        } else if (extension.matches("\\.(mp4|avi|mov|wmv|flv|mkv)")) {
            return "video";
        } else if (extension.matches("\\.(mp3|wav|aac|flac|ogg)")) {
            return "audio";
        } else if (extension.matches("\\.(pdf|doc|docx|txt|xls|xlsx|ppt|pptx)")) {
            return "document";
        } else {
            return "other";
        }
    }
    
    /**
     * Delete file
     */
    public boolean deleteFile(String filePath) {
        try {
            Path path = Paths.get(filePath);
            return Files.deleteIfExists(path);
        } catch (IOException e) {
            return false;
        }
    }
    
    /**
     * Get file as bytes
     */
    public byte[] getFileBytes(String filePath) throws IOException {
        Path path = Paths.get(filePath);
        return Files.readAllBytes(path);
    }
    
    /**
     * Check if file exists
     */
    public boolean fileExists(String filePath) {
        return Files.exists(Paths.get(filePath));
    }
    
    /**
     * Get upload path
     */
    public Path getUploadPath() {
        return uploadPath;
    }
}
