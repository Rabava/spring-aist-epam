package com.codekitchen.controller.common;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import io.swagger.v3.oas.annotations.Operation;

@Controller
public class PublicHomeController {

    @Operation(summary = "Home Page")
    @GetMapping("/")
    public String getHomePage() {
        return "public/home-page";
    }
}