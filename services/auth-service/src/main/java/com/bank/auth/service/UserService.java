package com.bank.auth.service;

import com.bank.auth.model.User;
import com.bank.auth.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {
    private final UserRepository repository;

    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    public User create(User entity) {
        return repository.save(entity);
    }

    public User get(Long id) {
        return repository.findById(id).orElseThrow();
    }

    public List<User> listByUser(Long userId) {
        return repository.findByUserId(userId);
    }
}
