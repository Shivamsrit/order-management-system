package com.shivamcodes.userservice.service;

import com.shivamcodes.userservice.dto.UserRequest;
import com.shivamcodes.userservice.dto.UserResponse;
import com.shivamcodes.userservice.entity.User;
import com.shivamcodes.userservice.exception.DuplicateEmailException;
import com.shivamcodes.userservice.exception.UserNotFoundException;
import com.shivamcodes.userservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly=true)
public class UserService {
    private final UserRepository userRepository;

    public UserResponse createUser(UserRequest request) {
        String email = normalizeEmail(request.email());
        if(userRepository.existsByEmail(email)) {
            throw new DuplicateEmailException("User already exists with email: "+email);
        }
        User user = new User();
        user.setName(request.name().trim());
        user.setEmail(email);
        user.setPhone(request.phone());
        User saved = userRepository.save(user);
        return mapToResponse(saved);


    }

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(()->
                        new UserNotFoundException("User not found with id: "+id));
        return mapToResponse(user);
    }

    @Transactional
    public UserResponse updateUser(Long id, UserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(()->
                        new UserNotFoundException("User not found with id: "+id));
        String email = normalizeEmail(request.email());
        if(userRepository.existsByEmailAndIdNot(email,id)) {
            throw new DuplicateEmailException("Email already used by another user: : "+email);
        }
        user.setName(request.name().trim());
        user.setEmail(email);
        user.setPhone(request.phone());
        return mapToResponse(userRepository.save(user));
    }

    @Transactional
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(()-> new UserNotFoundException("User not found with id: "+id));
        userRepository.deleteById(id);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }

    private UserResponse mapToResponse(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getPhone());
    }
}
