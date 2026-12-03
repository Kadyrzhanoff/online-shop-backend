package com.example.onlineshop.service;

import com.example.onlineshop.dto.ProductImageResponse;
import org.springframework.web.multipart.MultipartFile;

public interface ProductImageUploadService {

    ProductImageResponse uploadImage(
            Long variantId,
            MultipartFile file
    );
}