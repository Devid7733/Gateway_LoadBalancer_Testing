package com.kshrd.productservice.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/products")
public class ProductController {

    @Value("${server.port}")
    private String serverPort;

    @GetMapping("/{id}")
    public ProductResponse getProduct(@PathVariable("id") Long id) {
        return new ProductResponse(id, "Wireless Keyboard", "Served by port: " + serverPort);
    }

    public record ProductResponse(Long id, String name, String servedBy) {}
}
