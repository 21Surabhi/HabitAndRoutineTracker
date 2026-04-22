package com.habittracker.controller;

import com.habittracker.model.User;
import com.habittracker.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

@Controller
public class AuthController {

    @Autowired
    private AuthService authService;

    public User login(String emailOrUsername, String password) {
        return authService.login(emailOrUsername, password);
    }

    public boolean register(String name, String email, String password) {
        return authService.register(name, email, password);
    }

    public boolean emailExists(String email) {
        return authService.emailExists(email);
    }
}
