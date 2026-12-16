package com.ssn.healthcare.Order_Management_Service.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

@Service
public class PrescriptionFileService {

    @Value("${file.upload-dir:uploads/prescriptions}")
    private String uploadDir;

    public String uploadPrescription(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                    "Prescription file is required");
        }

        if (file.getSize() > 5 * 1024 * 1024) {
            throw new IllegalArgumentException(
                    "File size must not exceed 5 MB");
        }

        try {
            byte[] content = file.getBytes();

            String extension = validateFile(content);

            String fileName = UUID.randomUUID() + extension;

            Path uploadPath = Paths.get(uploadDir)
                    .toAbsolutePath()
                    .normalize();

            Files.createDirectories(uploadPath);

            Path targetPath = uploadPath.resolve(fileName)
                    .normalize();

            if (!targetPath.startsWith(uploadPath)) {
                throw new IllegalArgumentException(
                        "Invalid file path");
            }

            Files.write(targetPath, content);

            return fileName;

        } catch (IOException e) {
            throw new RuntimeException(
                    "Unable to upload prescription file", e);
        }
    }

    private String validateFile(byte[] content) {

        // PDF signature
        if (content.length >= 5 &&
                content[0] == '%' &&
                content[1] == 'P' &&
                content[2] == 'D' &&
                content[3] == 'F' &&
                content[4] == '-') {
            return ".pdf";
        }

        // JPEG signature
        if (content.length >= 3 &&
                (content[0] & 0xFF) == 0xFF &&
                (content[1] & 0xFF) == 0xD8 &&
                (content[2] & 0xFF) == 0xFF) {
            return ".jpg";
        }

        // PNG signature
        if (content.length >= 8 &&
                (content[0] & 0xFF) == 0x89 &&
                content[1] == 'P' &&
                content[2] == 'N' &&
                content[3] == 'G' &&
                content[4] == 0x0D &&
                content[5] == 0x0A &&
                content[6] == 0x1A &&
                content[7] == 0x0A) {
            return ".png";
        }

        throw new IllegalArgumentException(
                "Only valid PDF, JPG and PNG files are allowed");
    }
}

