package com.cinematix.service.impl;

import com.cinematix.dto.UserDto;
import com.cinematix.entity.User;
import com.cinematix.exception.ResourceNotFoundException;
import com.cinematix.repository.UserRepository;
import com.cinematix.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    @Transactional
    public UserDto register(String name, String email, String phone, String password) {
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already registered: " + email);
        }
        User user = User.builder()
                .name(name).email(email).phone(phone)
                .passwordHash(password)
                .role(User.UserRole.CUSTOMER)
                .build();
        return mapToDto(userRepository.save(user));
    }

    @Override
    @Transactional(readOnly = true)
    public UserDto login(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
        if (!user.getPasswordHash().equals(password)) {
            throw new RuntimeException("Invalid credentials");
        }
        return mapToDto(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDto getUser(Long id) {
        return mapToDto(userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id)));
    }

    // CRITICAL FIX: role field was missing from mapToDto - this caused admin login to not work
    private UserDto mapToDto(User u) {
        return UserDto.builder()
                .id(u.getId())
                .name(u.getName())
                .email(u.getEmail())
                .phone(u.getPhone())
                .role(u.getRole())   // <-- THIS was the root cause
                .build();
    }
}
