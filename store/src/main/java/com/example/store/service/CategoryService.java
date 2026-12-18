package com.example.store.service;

import com.example.store.dto.CategoryRequest;
import com.example.store.dto.CategoryResponse;
import com.example.store.exception.ConflictException;
import com.example.store.exception.NotFoundException;
import com.example.store.model.Category;
import com.example.store.model.Product;
import com.example.store.repository.CategoryRepository;
import com.example.store.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;


    @Transactional(readOnly = true)
    public List<CategoryResponse> findAll() {
        return categoryRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse findById(Long id) {
        return toResponse(getOrThrow(id));
    }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        String name = request.name().trim();
        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new ConflictException("Category with name '" + name + "' already exists");
        }
        Category category = new Category();
        category.setName(name);
        return toResponse(categoryRepository.save(category));
    }

    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = getOrThrow(id);
        String name = request.name().trim();
        if (categoryRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new ConflictException("Category with name '" + name + "' already exists");
        }
        category.setName(name);
        return toResponse(category);
    }

    @Transactional
    public void delete(Long id) {
        Category category = getOrThrow(id);
        if (productRepository.existsByCategoryId(id)) {
            throw new ConflictException("Cannot delete category " + id + " because it still has products");
        }
        categoryRepository.delete(category);
    }

    private Category getOrThrow(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Category " + id + " not found"));
    }

    private CategoryResponse toResponse(Category category) {
        List<Product> products = productRepository.findByCategoryId(category.getId());
        long stockValue = products.stream()
                .mapToLong(p -> (long) p.getPrice() * p.getStock())
                .sum();
        return new CategoryResponse(category.getId(), category.getName(), products.size(), stockValue);
    }
}
