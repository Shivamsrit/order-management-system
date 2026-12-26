package com.shivamcodes.userservice.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserServiceController {

    @GetMapping("/api/users/health")
    public String healthcheck() {
        return "User Service is up and running!";
    }
}
