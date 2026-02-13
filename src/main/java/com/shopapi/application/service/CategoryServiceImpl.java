package com.shopapi.application.service;

import com.shopapi.application.dto.CategoryRequest;
import com.shopapi.application.dto.CategoryResponse;
import com.shopapi.application.mapper.CategoryMapper;
import com.shopapi.common.error.DuplicateResourceException;
import com.shopapi.common.error.ResourceNotFoundException;
import com.shopapi.domain.model.Category;
import com.shopapi.domain.repository.CategoryRepository;
import com.shopapi.domain.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    @Override
    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        ensureNameIsUnique(request.getName(), null);
        Category category = categoryMapper.toEntity(request);
        Category saved = categoryRepository.save(category);
        return categoryMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CategoryResponse> findAll(Pageable pageable) {
        return categoryRepository.findAll(pageable).map(categoryMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryResponse findById(Long id) {
        return categoryMapper.toResponse(fetchCategory(id));
    }

    @Override
    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category existing = fetchCategory(id);
        ensureNameIsUnique(request.getName(), id);
        categoryMapper.updateEntity(request, existing);
        Category saved = categoryRepository.save(existing);
        return categoryMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Category existing = fetchCategory(id);
        categoryRepository.delete(existing);
    }

    private Category fetchCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category with id " + id + " not found"));
    }

    private void ensureNameIsUnique(String name, Long currentId) {
        categoryRepository.findByNameIgnoreCase(name)
                .ifPresent(found -> {
                    if (currentId == null || !found.getId().equals(currentId)) {
                        throw new DuplicateResourceException("Category name already exists: " + name);
                    }
                });
    }
}
