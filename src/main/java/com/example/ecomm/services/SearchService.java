package com.example.ecomm.services;

import com.example.ecomm.dtos.SearchRequestDto;
import com.example.ecomm.models.Product;
import com.example.ecomm.models.State;
import com.example.ecomm.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class SearchService {

    private final ProductRepository productRepo;

    public Page<Product> search(SearchRequestDto request) {
        String word = StringUtils.hasText(request.getQuery()) ? "%" + request.getQuery().trim() + "%" : null;
        return productRepo.search(State.ACTIVE, word, request.getMaxPrice(), PageRequest.of(0, 20));
    }
}
