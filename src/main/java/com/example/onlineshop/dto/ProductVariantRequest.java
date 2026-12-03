package com.example.onlineshop.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record ProductVariantRequest(

        @NotBlank
        @Size(max = 100)
        String color,

        @NotEmpty
        List<@Valid VariantStockRequest> stocks

) {}