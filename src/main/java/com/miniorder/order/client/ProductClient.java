
package com.miniorder.order.client;

import com.miniorder.order.dto.ProductResponse;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "product-service")
public interface ProductClient {

    @GetMapping("/api/products/{id}")
    ProductResponse getProductById(@PathVariable("id") Long id);
    
    
    @PutMapping("/api/products/{id}/decrease-stock")
    void decreaseStock(
            @PathVariable("id") Long id,
            @RequestParam("quantity") Integer quantity
    );
    
    @PutMapping("/api/products/{id}/increase-stock")
    void increaseStock(
            @PathVariable("id") Long id,
            @RequestParam("quantity") Integer quantity
    );
    

}



