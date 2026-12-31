package com.shivamcodes.productservice.repository;

import com.shivamcodes.productservice.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product,Long> {
    boolean existsBySku(String sku);
    Boolean existsBySkuAndIdNot(String sku,Long id);

}
