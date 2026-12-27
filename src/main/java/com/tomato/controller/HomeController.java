package com.tomato.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class HomeController {

    @GetMapping("/")
    public Map<String, String> home() {
        return Map.of(
                "application", "Tomato Live",
                "description", "Real-time food order dispatch and rider tracking backend",
                "status", "UP",
                "version", "1.0.0",
                "health", "/actuator/health"
        );
    }
}