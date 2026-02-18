package com.example.demo.controller;

import com.example.demo.entity.Product;
import com.example.demo.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    // Create product
    @PostMapping
    public Product create(@RequestBody Product product) {

        return productService.createProduct(product);
    }

    // Manual caching endpoint
    @GetMapping("/manual/{id}")
    public Product getManual(@PathVariable Long id) {

        return productService.getProductManual(id);
    }

    // Automatic caching endpoint
    @GetMapping("/auto/{id}")
    public Product getAuto(@PathVariable Long id) {

        return productService.getProductAuto(id);
    }

    // Update product
    @PutMapping("/{id}")
    public Product update(
            @PathVariable Long id,
            @RequestBody Product product) {

        return productService.updateProduct(id, product);
    }

    // Delete product
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {

        productService.deleteProduct(id);
    }
}
