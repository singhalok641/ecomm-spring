package com.example.ecomm.controllers;


import com.example.ecomm.dtos.MeaningHitDto;
import com.example.ecomm.dtos.ProductDto;
import com.example.ecomm.dtos.SearchRequestDto;
import com.example.ecomm.mappers.ProductMapper;
import com.example.ecomm.services.MeaningSearchService;
import com.example.ecomm.services.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.web.PagedModel;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;
    private final ProductMapper productMapper;
    private final MeaningSearchService meaningSearchService;

    @PostMapping
    public PagedModel<ProductDto> search(@RequestBody SearchRequestDto request) {
        return new PagedModel<>(searchService.search(request).map(productMapper::toDto));
    }

    @GetMapping
    public PagedModel<ProductDto> searchByAddress(SearchRequestDto request) {
        return new PagedModel<>(searchService.search(request).map(productMapper::toDto));
    }

    @GetMapping("/meaning")
    public List<MeaningHitDto> meaning(@RequestParam String query) {
        return meaningSearchService.search(query, 5);
    }
}
