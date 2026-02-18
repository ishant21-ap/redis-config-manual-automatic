package com.example.demo.service;

import com.example.demo.entity.Product;
import com.example.demo.repo.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;

    // For Manual Caching
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String REDIS_KEY_PREFIX = "manual:product:";





    // =========================================================
    // CREATE PRODUCT (no caching)
    // =========================================================

    public Product createProduct(Product product) {
        Product newProduct = productRepository.save(product);
        return newProduct;
    }




    // =========================================================
    // MANUAL CACHING
    // =========================================================

    public Product getProductManual(Long id) {
        String key = REDIS_KEY_PREFIX + id;

        // 1. Check redis Manually
        Product cachedProduct = (Product) redisTemplate.opsForValue().get(key);

        if(cachedProduct != null){
            log.info("MANUAL : Fetching from Redis");
            return cachedProduct;
        }

        // 2. Fetch from DB
        log.info("MANUAL : Fetching from Database");
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        // 3. Store in Redis Manually
        redisTemplate.opsForValue().set(key,product);

        return product;
    }





    // =========================================================
    // AUTOMATIC CACHING
    // =========================================================

    @Cacheable(value = "auto:product", key = "#id")
    public Product getProductAuto(Long id) {
        log.info("Automatic : Fetching from Database");

        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
    }



    // =========================================================
    // UPDATE WITH AUTOMATIC CACHE UPDATE
    // =========================================================

    @CachePut(value = "auto:product", key = "#id")
    public Product updateProduct(Long id, Product product) {
        Product existingProduct = getProductAuto(id);
        existingProduct.setName(product.getName());
        existingProduct.setPrice(product.getPrice());
        return productRepository.save(existingProduct);
    }



    // =========================================================
    // DELETE WITH CACHE REMOVAL
    // =========================================================

    @CacheEvict(value = "auto:product", key = "#id")
    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }
}
