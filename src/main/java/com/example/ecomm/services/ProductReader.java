package com.example.ecomm.services;

import com.example.ecomm.dtos.ProductDto;
import com.example.ecomm.mappers.ProductMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductReader {
    private final IProductService productService;
    private final ProductMapper productMapper;

    @Cacheable(cacheNames = "product", key = "#id") // product::<id>
    public ProductDto read(UUID id) {
        return productMapper.toDto(productService.getProductById(id));
    }
}
