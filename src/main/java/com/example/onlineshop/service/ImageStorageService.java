package com.example.onlineshop.service;

import com.example.onlineshop.dto.ImageUploadResult;
import org.springframework.web.multipart.MultipartFile;

public interface ImageStorageService {

    ImageUploadResult upload(MultipartFile file);

    void delete(String publicId);
}
