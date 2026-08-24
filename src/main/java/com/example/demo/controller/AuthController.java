package com.example.demo.controller;

import com.example.demo.dto.MobileRequest;
import com.example.demo.dto.OtpRequest;
import com.example.demo.dto.RegisterRequest;
import com.example.demo.service.AuthService;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/check-mobile")
    public Map<String, Object> checkMobile(
            @RequestBody MobileRequest request) {

        return authService.checkMobile(
                request.getMobileNumber()
        );
    }

    @PostMapping("/verify-otp")
    public Map<String, Object> verifyOtp(
            @RequestBody OtpRequest request) {

        return authService.verifyOtp(
                request.getMobileNumber(),
                request.getOtp()
        );
    }

    @PostMapping("/register")
    public Map<String, Object> register(
            @RequestBody RegisterRequest request) {

        return authService.register(request);
    }
}