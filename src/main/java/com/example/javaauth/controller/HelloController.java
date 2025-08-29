package com.example.javaauth.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {
    
    @GetMapping("/")
    public String hello() {
        return "Hello! Welcome to my Spring Boot application!";
    }
    
    @GetMapping("/greet")
    public String greet(@RequestParam(value = "name", defaultValue = "World") String name) {
        return "Hello, " + name + "! Nice to meet you!";
    }

    @GetMapping("/test")
    public String test() {
        return "This is a test endpoint!";
    }
}