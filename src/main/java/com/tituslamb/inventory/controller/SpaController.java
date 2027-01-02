package com.tituslamb.inventory.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// Sends React's page routes to index.html so refreshing or sharing a link works.
@Controller
public class SpaController {

    @GetMapping({ "/items", "/items/**", "/categories" })
    public String forwardToReact() {
        return "forward:/index.html";
    }
}