package com.gft.desafio_api.services;

import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gft.desafio_api.DTOs.UserResponse;
import com.gft.desafio_api.exceptions.ResourceNotFoundException;
import com.gft.desafio_api.models.User;
import com.gft.desafio_api.repositories.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponse toResponse(User user) {
        return new UserResponse(
                user.getName(),
                user.getEmail());
    }

    public User findById(Long id) {
        Optional<User> user = this.userRepository.findById(id);

        return user.orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado. ID: " + id));
    }

    public UserResponse findResponseById(Long id) {
        User user = findById(id);
        return toResponse(user);
    }

    public User findByEmail(String email) {
        Optional<User> user = this.userRepository.findByEmail(email);

        return user.orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado. Email: " + email));
    }

    @Transactional
    public User createUser(User obj) {
        obj.setId(null);

        String encodedPassword = passwordEncoder.encode(obj.getPassword());
        obj.setPassword(encodedPassword);
        obj = this.userRepository.save(obj);

        return obj;
    }

    @Transactional
    public User updateUser(User obj) {
        User newObj = findById(obj.getId());

        newObj.setName(obj.getName());
        newObj.setEmail(obj.getEmail());
        if (obj.getPassword() != null && !obj.getPassword().isEmpty()) {
            String encodedPassword = passwordEncoder.encode(obj.getPassword());
            newObj.setPassword(encodedPassword);
        }
        newObj.setEndereco(obj.getEndereco());

        return this.userRepository.save(newObj);
    }

    public void deleteUser(Long id) {
        findById(id);

        this.userRepository.deleteById(id);
    }

}
