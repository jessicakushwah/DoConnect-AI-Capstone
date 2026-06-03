package com.doconnect.service;


import com.doconnect.exception.ApiException;
import com.doconnect.entity.User;
import com.doconnect.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {
    private final UserRepository users;

    public CurrentUserService(UserRepository users) {
        this.users = users;
    }

    public User user() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            throw new ApiException("Login required");
        }
        return users.findByEmail(auth.getName()).orElseThrow(() -> new ApiException("User not found"));
    }
}

