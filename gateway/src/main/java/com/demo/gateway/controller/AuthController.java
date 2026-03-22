package com.demo.gateway.controller;

import com.demo.gateway.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final JwtUtil jwtUtil;

    @GetMapping("/token")
    public Map<String, String> getToken(@RequestParam String username) {
        String token = jwtUtil.generateToken(username);

        return Map.of(
                "token", token,
                "username", username
        );
    }
}
