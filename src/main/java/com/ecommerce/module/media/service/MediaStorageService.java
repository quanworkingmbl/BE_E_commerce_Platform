package com.ecommerce.module.media.service;

import com.ecommerce.common.exception.BusinessException;
import com.ecommerce.common.exception.ErrorCode;
import com.ecommerce.config.MediaProperties;
import com.ecommerce.module.media.dto.MediaUploadResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MediaStorageService {

    private final MediaProperties mediaProperties;

    public MediaUploadResponse store(MultipartFile file) {
        validate(file);
        String extension = extractExtension(file.getOriginalFilename());
        String filename = UUID.randomUUID() + extension;
        LocalDate today = LocalDate.now();
        Path directory = Paths.get(
                mediaProperties.getUploadDir(),
                String.valueOf(today.getYear()),
                String.format("%02d", today.getMonthValue())
        );
        try {
            Files.createDirectories(directory);
            Path target = directory.resolve(filename);
            Files.copy(file.getInputStream(), target);
            String relativeUrl = "/uploads/" + today.getYear() + "/"
                    + String.format("%02d", today.getMonthValue()) + "/" + filename;
            return MediaUploadResponse.builder()
                    .url(relativeUrl)
                    .filename(filename)
                    .size(file.getSize())
                    .build();
        } catch (IOException ex) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "Failed to store file");
        }
    }

    private void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "File is required");
        }
        if (file.getSize() > mediaProperties.getMaxSizeBytes()) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "File exceeds max size");
        }
        String contentType = file.getContentType();
        if (contentType == null || !mediaProperties.getAllowedContentTypes().contains(contentType)) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Unsupported file type");
        }
    }

    private String extractExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf('.'));
    }
}
