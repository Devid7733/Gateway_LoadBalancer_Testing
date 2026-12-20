package com.kshrd.orderservice.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private static final Logger logger = LoggerFactory.getLogger(OrderController.class);

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getOrder(
            @PathVariable("id") String id,
            @RequestHeader(value = "X-Transaction-ID", required = false) String transactionId) {

        logger.info("[Order-Service] Processing order ID: {} | Correlation ID: {}", id, transactionId);

        return ResponseEntity.ok(Map.of(
                "orderId", id,
                "status", "SHIPPED",
                "receivedTransactionId", transactionId != null ? transactionId : "NONE"
        ));
    }
}
