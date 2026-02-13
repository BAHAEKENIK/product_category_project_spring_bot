package com.shopapi.application.service;

import com.shopapi.application.dto.ProductRequest;
import com.shopapi.application.dto.ProductResponse;
import com.shopapi.application.mapper.ProductMapper;
import com.shopapi.common.error.DuplicateResourceException;
import com.shopapi.common.error.ResourceNotFoundException;
import com.shopapi.common.error.ValidationErrorException;
import com.shopapi.domain.model.Category;
import com.shopapi.domain.model.Product;
import com.shopapi.domain.repository.CategoryRepository;
import com.shopapi.domain.repository.ProductRepository;
import com.shopapi.domain.service.ProductService;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;

    @Override
    @Transactional
    public ProductResponse create(ProductRequest request) {
        ensureSkuIsUnique(request.getSku(), null);
        Product product = productMapper.toEntity(request);
        product.setCategory(fetchCategory(request.getCategoryId()));
        Product saved = productRepository.save(product);
        return productMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> findAll(String keyword,
                                         Long categoryId,
                                         BigDecimal minPrice,
                                         BigDecimal maxPrice,
                                         Boolean active,
                                         Pageable pageable) {
        validatePriceRange(minPrice, maxPrice);
        Specification<Product> specification = buildSpecification(keyword, categoryId, minPrice, maxPrice, active);
        return productRepository.findAll(specification, pageable).map(productMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        return productMapper.toResponse(fetchProduct(id));
    }

    @Override
    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product existing = fetchProduct(id);
        ensureSkuIsUnique(request.getSku(), id);
        productMapper.updateEntity(request, existing);
        existing.setCategory(fetchCategory(request.getCategoryId()));
        Product saved = productRepository.save(existing);
        return productMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Product existing = fetchProduct(id);
        productRepository.delete(existing);
    }

    private Product fetchProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product with id " + id + " not found"));
    }

    private Category fetchCategory(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category with id " + categoryId + " not found"));
    }

    private void ensureSkuIsUnique(String sku, Long currentProductId) {
        Specification<Product> bySku = (root, query, cb) -> cb.equal(cb.lower(root.get("sku")), sku.toLowerCase());
        productRepository.findOne(bySku).ifPresent(found -> {
            if (currentProductId == null || !found.getId().equals(currentProductId)) {
                throw new DuplicateResourceException("Product SKU already exists: " + sku);
            }
        });
    }

    private void validatePriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new ValidationErrorException("minPrice must be less than or equal to maxPrice");
        }
    }

    private Specification<Product> buildSpecification(String keyword,
                                                      Long categoryId,
                                                      BigDecimal minPrice,
                                                      BigDecimal maxPrice,
                                                      Boolean active) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (keyword != null && !keyword.isBlank()) {
                String likeValue = "%" + keyword.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("name")), likeValue),
                        cb.like(cb.lower(root.get("sku")), likeValue)
                ));
            }
            if (categoryId != null) {
                predicates.add(cb.equal(root.get("category").get("id"), categoryId));
            }
            if (minPrice != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("price"), minPrice));
            }
            if (maxPrice != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("price"), maxPrice));
            }
            if (active != null) {
                predicates.add(cb.equal(root.get("active"), active));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
