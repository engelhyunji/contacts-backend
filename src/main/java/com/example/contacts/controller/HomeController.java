package com.example.contacts.controller;

import com.example.contacts.dto.HomeResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping("/")
    public HomeResponse home() {
        return new HomeResponse(
                "contacts-backend server is running",
                "/api/contacts",
                "/h2-console"
        );
    }
}
