package com.dlos.auth_service.service;

import com.dlos.auth_service.model.User;
import com.dlos.auth_service.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Set;

@Service
public class UserService {

    private  final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;


    public UserService(UserRepository userRepository){
        this.userRepository=userRepository;
        this.passwordEncoder=new BCryptPasswordEncoder();

    }

    public User registerUser(String username, String rawPassword, Set<String> roles){
        if(userRepository.existsByUsername(username)){
            throw new IllegalArgumentException("Username Already Exist");
        }
        String hashed = passwordEncoder.encode(rawPassword);

        User u = new User(username,hashed,roles);

        return  userRepository.save(u);
    }

    public Optional<User> login(String username, String rawPassword){
        Optional<User> userOpt = userRepository.findByUsername(username);

        if (userOpt.isEmpty()) {
            return Optional.empty();
        }

        User user = userOpt.get();

        // Compare raw password with hashed password
        if (!passwordEncoder.matches(rawPassword, user.getPasswordHash())) {
            return Optional.empty();
        }

        return Optional.of(user);
    }
}
