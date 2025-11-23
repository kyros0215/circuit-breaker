package com.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    /**
     * Endpoint para mostrar el dashboard visual
     * GET http://localhost:8080/
     */
    @GetMapping("/")
    public String dashboard() {
        return "dashboard";
    }
}