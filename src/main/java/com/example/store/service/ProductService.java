package com.example.store.service;

import java.time.OffsetDateTime;
import java.util.List;

import com.example.store.dto.ProductRequest;
import com.example.store.dto.ProductResponse;
import com.example.store.entity.Product;
import com.example.store.exception.ProductNotFoundException;
import com.example.store.repository.ProductRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "products", key = "#id")
    public ProductResponse getById(Long id) {
        return repository.findById(id)
                .map(ProductResponse::from)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getAll() {
        return repository.findAll().stream().map(ProductResponse::from).toList();
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = "products", allEntries = true)
    })
    public ProductResponse create(ProductRequest request) {
        Product product = new Product(
                request.name(), request.description(),
                request.price(), request.quantity());
        product.setTimestamps(OffsetDateTime.now());
        return ProductResponse.from(repository.save(product));
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = "products", key = "#id"),
            @CacheEvict(cacheNames = "products", allEntries = true)
    })
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = repository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        product.update(request.name(), request.description(),
                request.price(), request.quantity());
        product.setTimestamps(OffsetDateTime.now());
        return ProductResponse.from(repository.save(product));
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = "products", key = "#id"),
            @CacheEvict(cacheNames = "products", allEntries = true)
    })
    public void delete(Long id) {
        Product product = repository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        repository.delete(product);
    }
}
