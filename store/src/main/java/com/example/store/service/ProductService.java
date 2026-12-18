package com.example.store.service;

import com.example.store.dto.ProductRequest;
import com.example.store.dto.ProductResponse;
import com.example.store.exception.ConflictException;
import com.example.store.exception.NotFoundException;
import com.example.store.model.Category;
import com.example.store.model.Product;
import com.example.store.model.Supplier;
import com.example.store.repository.CategoryRepository;
import com.example.store.repository.ProductRepository;
import com.example.store.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;


    @Transactional(readOnly = true)
    public List<ProductResponse> findAll() {
        return productRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        return toResponse(getOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> findByCategory(Long categoryId) {
        if (!categoryRepository.existsById(categoryId)) {
            throw new NotFoundException("Category " + categoryId + " not found");
        }
        return productRepository.findByCategoryId(categoryId).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> findBySupplier(Long supplierId) {
        if (!supplierRepository.existsById(supplierId)) {
            throw new NotFoundException("Supplier " + supplierId + " not found");
        }
        return productRepository.findBySupplierId(supplierId).stream().map(this::toResponse).toList();
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        String name = request.name().trim();
        if (productRepository.existsByNameIgnoreCase(name)) {
            throw new ConflictException("Product with name '" + name + "' already exists");
        }
        Category category = getCategoryOrThrow(request.categoryId());
        Supplier supplier = getSupplierOrThrow(request.supplierId());

        Product product = new Product();
        product.setName(name);
        product.setPrice(request.price());
        product.setStock(request.stock());
        product.setCategory(category);
        product.setSupplier(supplier);
        return toResponse(productRepository.save(product));
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = getOrThrow(id);
        String name = request.name().trim();
        if (productRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new ConflictException("Product with name '" + name + "' already exists");
        }
        Category category = getCategoryOrThrow(request.categoryId());
        Supplier supplier = getSupplierOrThrow(request.supplierId());

        checkPriceChange(product.getPrice(), request.price());

        product.setName(name);
        product.setPrice(request.price());
        product.setStock(request.stock());
        product.setCategory(category);
        product.setSupplier(supplier);
        return toResponse(productRepository.save(product));
    }

    @Transactional
    public void delete(Long id) {
        productRepository.delete(getOrThrow(id));
    }

    @Transactional
    public ProductResponse sell(Long id, int quantity) {
        Product product = getOrThrow(id);
        if (quantity > product.getStock()) {
            throw new ConflictException("Not enough stock: requested " + quantity
                    + " but only " + product.getStock() + " available");
        }
        product.setStock(product.getStock() - quantity);
        return toResponse(productRepository.save(product));
    }

    @Transactional
    public ProductResponse restock(Long id, int quantity) {
        Product product = getOrThrow(id);
        if ((long) product.getStock() + quantity > Integer.MAX_VALUE) {
            throw new ConflictException("Restocking " + quantity + " units would exceed the maximum stock");
        }
        product.setStock(product.getStock() + quantity);
        return toResponse(productRepository.save(product));
    }


    private void checkPriceChange(int oldPrice, int newPrice) {
        long difference = Math.abs((long) newPrice - oldPrice);
        if (difference * 2 > oldPrice) {
            throw new ConflictException("Price cannot change by more than 50% at once ");
        }
    }


    private Product getOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Product " + id + " not found"));
    }

    private Category getCategoryOrThrow(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Category " + id + " not found"));
    }

    private Supplier getSupplierOrThrow(Long id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Supplier " + id + " not found"));
    }

    private ProductResponse toResponse(Product p) {
        return new ProductResponse(p.getId(), p.getName(), p.getPrice(), p.getStock(),
                p.getCategory().getId(), p.getSupplier().getId());
    }
}
