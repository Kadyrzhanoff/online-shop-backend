package com.example.onlineshop.validation;

import com.example.onlineshop.exception.InvalidImageFileException;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.util.Set;

@Component
public class ImageFileValidator {

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    private static final Set<String> ALLOWED_CONTENT_TYPES =
            Set.of("image/jpeg", "image/png");

    public void validate(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new InvalidImageFileException(
                    "Image file must not be empty"
            );
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new InvalidImageFileException(
                    "Image size must not exceed 5 MB"
            );
        }

        String contentType = file.getContentType();

        if (contentType == null
                || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new InvalidImageFileException(
                    "Only JPEG and PNG images are allowed"
            );
        }

        try (var inputStream = file.getInputStream()) {

            if (ImageIO.read(inputStream) == null) {
                throw new InvalidImageFileException(
                        "Invalid image content"
                );
            }

        } catch (IOException e) {
            throw new InvalidImageFileException(
                    "Unable to read image file"
            );
        }
    }
}