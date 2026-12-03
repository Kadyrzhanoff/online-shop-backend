package com.example.onlineshop.service.impl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.example.onlineshop.dto.ImageUploadResult;
import com.example.onlineshop.exception.ImageStorageException;
import com.example.onlineshop.service.ImageStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ImageStorageServiceImpl implements ImageStorageService {
    private final Cloudinary cloudinary;

    @Override
    public ImageUploadResult upload(MultipartFile file) {
        try {
            Map<?, ?> result = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap(
                            "folder", "online-shop/products",
                            "resource_type", "image",
                            "unique_filename", true,
                            "overwrite", false
                    )
            );

            return new ImageUploadResult(
                    (String) result.get("secure_url"),
                    (String) result.get("public_id")
            );

        } catch (IOException | RuntimeException e) {
            throw new ImageStorageException(
                    "Failed to upload image", e
            );
        }
    }

    @Override
    public void delete(String publicId) {
        try {
            cloudinary.uploader().destroy(
                    publicId,
                    ObjectUtils.asMap(
                            "resource_type", "image",
                            "invalidate", true
                    )
            );
        } catch (IOException | RuntimeException e) {
            throw new ImageStorageException(
                    "Failed to delete image", e
            );
        }
    }
}
