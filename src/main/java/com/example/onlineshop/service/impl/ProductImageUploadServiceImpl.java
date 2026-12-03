package com.example.onlineshop.service.impl;

import com.example.onlineshop.dto.ImageUploadResult;
import com.example.onlineshop.dto.ProductImageResponse;
import com.example.onlineshop.exception.ProductImageLimitException;
import com.example.onlineshop.service.ImageStorageService;
import com.example.onlineshop.service.ProductImageService;
import com.example.onlineshop.service.ProductImageUploadService;
import com.example.onlineshop.validation.ImageFileValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductImageUploadServiceImpl
        implements ProductImageUploadService {

    private static final int MAX_IMAGES = 5;

    private final ImageStorageService imageStorageService;
    private final ProductImageService productImageService;
    private final ImageFileValidator imageFileValidator;

    @Override
    public ProductImageResponse uploadImage(
            Long variantId,
            MultipartFile file
    ) {
        imageFileValidator.validate(file);

        if (productImageService.getImages(variantId).size()
                >= MAX_IMAGES) {
            throw new ProductImageLimitException(variantId);
        }

        ImageUploadResult uploadResult =
                imageStorageService.upload(file);

        try {
            return productImageService.addUploadedImage(
                    variantId,
                    uploadResult
            );

        } catch (RuntimeException e) {

            try {
                imageStorageService.delete(
                        uploadResult.publicId()
                );
            } catch (RuntimeException cleanupException) {
                e.addSuppressed(cleanupException);

                log.error(
                        "Failed to clean up uploaded image: {}",
                        uploadResult.publicId(),
                        cleanupException
                );
            }

            throw e;
        }
    }
}