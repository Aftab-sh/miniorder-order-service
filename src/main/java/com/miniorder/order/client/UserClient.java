package com.miniorder.order.client;

import com.miniorder.order.dto.UserResponse;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "user-service")
public interface UserClient {

    
    @GetMapping("/api/users/{id}")
    UserResponse getUserById(
            @PathVariable("id") Long id,
            @RequestHeader("Authorization") String authorization
    );
}