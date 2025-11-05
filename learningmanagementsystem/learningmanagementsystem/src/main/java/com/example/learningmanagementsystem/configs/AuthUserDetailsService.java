package com.example.learningmanagementsystem.configs;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import com.example.learningmanagementsystem.repository.UserRepository;
import com.example.learningmanagementsystem.entity.User;

@Service
public class AuthUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository repo;

    @Override
    public UserDetails loadUserByUsername(String usernameOrEmail) throws UsernameNotFoundException {

        // Find user by username or email
        User appUser = repo.findByUsername(usernameOrEmail)
                .or(() -> repo.findByEmail(usernameOrEmail))
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + usernameOrEmail));

        return org.springframework.security.core.userdetails.User.builder()
                // ✅ We return *email* here because login input could be email or username
                .username(appUser.getEmail())
                .password(appUser.getPassword()) // ✅ already encoded
                .roles(appUser.getRole()) // ✅ Ensure DB stores role like: ADMIN, INSTRUCTOR, STUDENT
                .build();
    }
}
