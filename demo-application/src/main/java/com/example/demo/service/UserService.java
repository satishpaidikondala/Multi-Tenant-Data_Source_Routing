package com.example.demo.service;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import com.example.multitenancy.context.TenantContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User createUser(User user) {
        logger.info("Service: Creating user for tenant: {}", TenantContext.getCurrentTenant());
        return userRepository.save(user);
    }

    public List<User> getAllUsers() {
        logger.info("Service: Fetching all users for tenant: {}", TenantContext.getCurrentTenant());
        return userRepository.findAll();
    }

    public Optional<User> getUserById(Long id) {
        logger.info("Service: Fetching user {} for tenant: {}", id, TenantContext.getCurrentTenant());
        return userRepository.findById(id);
    }
}
