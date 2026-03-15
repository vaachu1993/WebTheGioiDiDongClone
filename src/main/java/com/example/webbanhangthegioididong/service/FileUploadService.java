package com.example.webbanhangthegioididong.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileUploadService {

    private final String productUploadDir = "uploads/products";
    private final String categoryUploadDir = "uploads/categories";

    // Save file for products
    public String saveFile(MultipartFile file) throws IOException {
        return saveFile(file, productUploadDir, "/uploads/products/");
    }

    // Save file for categories
    public String saveCategoryFile(MultipartFile file) throws IOException {
        return saveFile(file, categoryUploadDir, "/uploads/categories/");
    }

    // Generic save file method
    private String saveFile(MultipartFile file, String uploadDir, String urlPrefix) throws IOException {
        if (file.isEmpty()) {
            return null;
        }

        // Tạo thư mục nếu chưa tồn tại
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // Tạo tên file unique
        String originalFilename = file.getOriginalFilename();
        String fileExtension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String fileName = UUID.randomUUID().toString() + fileExtension;

        // Lưu file
        Path filePath = uploadPath.resolve(fileName);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        return urlPrefix + fileName;
    }

    // Delete file
    public void deleteFile(String imageUrl) {
        if (imageUrl != null && !imageUrl.isEmpty()) {
            try {
                // Determine which directory based on URL
                String uploadDir;
                if (imageUrl.contains("/categories/")) {
                    uploadDir = categoryUploadDir;
                } else {
                    uploadDir = productUploadDir;
                }

                String fileName = imageUrl.substring(imageUrl.lastIndexOf("/") + 1);
                Path filePath = Paths.get(uploadDir).resolve(fileName);
                Files.deleteIfExists(filePath);
            } catch (IOException e) {
                // Log error
                System.err.println("Không thể xóa file: " + e.getMessage());
            }
        }
    }
}

