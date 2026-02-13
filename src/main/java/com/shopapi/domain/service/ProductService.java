package com.shopapi.domain.service;

import com.shopapi.application.dto.ProductRequest;
import com.shopapi.application.dto.ProductResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;

public interface ProductService {

    ProductResponse create(ProductRequest request);

    Page<ProductResponse> findAll(String keyword,
                                  Long categoryId,
                                  BigDecimal minPrice,
                                  BigDecimal maxPrice,
                                  Boolean active,
                                  Pageable pageable);

    ProductResponse findById(Long id);

    ProductResponse update(Long id, ProductRequest request);

    void delete(Long id);
}
