package com.bank.auth.controller;

import com.bank.auth.model.User;
import com.bank.auth.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/auth")
public class UserController {
    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @PostMapping
    public User create(@RequestBody User entity) {
        return service.create(entity);
    }

    @GetMapping("/{id}")
    public User get(@PathVariable Long id) {
        return service.get(id);
    }

    @GetMapping
    public List<User> listByUser(@RequestParam Long userId) {
        return service.listByUser(userId);
    }
}
