package com.inventory.service;

import org.springframework.stereotype.Service;

import com.inventory.entities.User;
import com.inventory.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {
	
    private final UserRepository userRepo;

    public User authenticate(String email, String password) {
        return userRepo.findByEmailAndPassword(email, password).orElse(null);
    }

    public void saveUser(User user) {
        userRepo.save(user);
    }
}
