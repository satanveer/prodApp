package com.productiveflow.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class TestController {

    @GetMapping("/public/health")
    public String health() {
        return "Application is running!";
    }
    
    @GetMapping("/public/test")
    public String test() {
        return "Public endpoint working!";
    }
    
    @GetMapping("/protected/profile")
    public String protectedProfile() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return "Hello " + auth.getName() + "! This is a protected endpoint.";
    }
}
