package com.example.demo;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LoginController {

    @PostMapping("/login")
    public ResponseEntity<Void> login(HttpServletRequest request,
                                      @RequestParam String username) {
        // Stocke le pseudo dans la session HTTP
        request.getSession().setAttribute("username", username);
        return ResponseEntity.ok().build();
    }
}
