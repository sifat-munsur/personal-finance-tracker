package com.finance.finance_tracker.service;

import com.finance.finance_tracker.entity.User;
import com.finance.finance_tracker.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // CREATE USER
    public User save(User user) {
        return userRepository.save(user);
    }

    // GET ALL USERS
    public List<User> getAll() {
        return userRepository.findAll();
    }

    // GET USER BY ID
    public User getById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
