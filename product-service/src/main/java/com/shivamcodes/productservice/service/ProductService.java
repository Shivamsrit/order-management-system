package com.shivamcodes.productservice.service;

import com.shivamcodes.productservice.dto.ProductRequest;
import com.shivamcodes.productservice.dto.ProductResponse;
import com.shivamcodes.productservice.entity.Product;
import com.shivamcodes.productservice.exception.DuplicateProductSkuException;
import com.shivamcodes.productservice.exception.ProductNotFoundException;
import com.shivamcodes.productservice.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {
    private final ProductRepository productRepository;

    public ProductResponse createProduct(ProductRequest request) {
        String sku = normalizeSku(request.sku());
        if(productRepository.existsBySku(sku)){
            throw new DuplicateProductSkuException("Product with SKU "+sku+" already exists" );
        }
        Product product = new Product();
        product.setName(request.name().trim());
        product.setSku(sku);
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setStockQuantity(request.stockQuantity());
        return mapToResponse(productRepository.save(product));
    }
    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }
    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(()-> new ProductNotFoundException("Product with id "+id+" not found"));
        return mapToResponse(product);
    }
    public ProductResponse updateProductById(Long id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(()-> new ProductNotFoundException("Product with id "+id+" not found"));

        String sku = normalizeSku(request.sku());
        if(productRepository.existsBySku(sku)){
            throw new DuplicateProductSkuException("Product with SKU "+sku+" already exists" );
        }
        product.setName(request.name().trim());
        product.setSku(sku);
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setStockQuantity(request.stockQuantity());
        return mapToResponse(productRepository.save(product));
    }

    public void deleteProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(()-> new ProductNotFoundException("Product with id "+id+" not found"));
        productRepository.deleteById(id);
    }
    private String normalizeSku(String sku) {
        return sku.trim().toUpperCase(Locale.ROOT);
    }

    private ProductResponse mapToResponse(Product product){
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getSku(),
                product.getDescription(),
                product.getPrice(),
                product.getStockQuantity()
        );
    }

}
