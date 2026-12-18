package com.example.store.service;

import com.example.store.dto.SupplierRequest;
import com.example.store.dto.SupplierResponse;
import com.example.store.exception.ConflictException;
import com.example.store.exception.NotFoundException;
import com.example.store.model.Supplier;
import com.example.store.repository.ProductRepository;
import com.example.store.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SupplierService {
    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    public List<SupplierResponse> findAll() {
        return supplierRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public SupplierResponse findById(Long id) {
        return toResponse(getOrThrow(id));
    }

    @Transactional
    public SupplierResponse create(SupplierRequest request) {
        String name = request.name().trim();
        if (supplierRepository.existsByNameIgnoreCase(name)) {
            throw new ConflictException("Supplier with name '" + name + "' already exists");
        }
        Supplier supplier = new Supplier();
        fill(supplier, request, name);
        return toResponse(supplierRepository.save(supplier));
    }

    @Transactional
    public SupplierResponse update(Long id, SupplierRequest request) {
        Supplier supplier = getOrThrow(id);
        String name = request.name().trim();
        if (supplierRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new ConflictException("Supplier with name '" + name + "' already exists");
        }
        fill(supplier, request, name);
        return toResponse(supplier);
    }

    @Transactional
    public void delete(Long id) {
        Supplier supplier = getOrThrow(id);
        if (productRepository.existsBySupplierId(id)) {
            throw new ConflictException("Cannot delete supplier " + id + " because it still has products");
        }
        supplierRepository.delete(supplier);
    }

    private Supplier getOrThrow(Long id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Supplier " + id + " not found"));
    }

    private void fill(Supplier supplier, SupplierRequest request, String name) {
        supplier.setName(name);
        supplier.setPhone(request.phone());
        supplier.setCity(request.city().trim());
    }

    private SupplierResponse toResponse(Supplier s) {
        return new SupplierResponse(s.getId(), s.getName(), s.getPhone(), s.getCity());
    }
}
