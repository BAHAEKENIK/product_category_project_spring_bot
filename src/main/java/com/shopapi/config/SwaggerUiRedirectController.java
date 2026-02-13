package com.shopapi.config;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SwaggerUiRedirectController {

    @GetMapping("/swagger-ui.html")
    public String swaggerUi() {
        return "redirect:/swagger-ui/index.html";
    }
}
