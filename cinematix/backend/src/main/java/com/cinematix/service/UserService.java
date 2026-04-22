package com.cinematix.service;

import com.cinematix.dto.UserDto;

public interface UserService {
    UserDto register(String name, String email, String phone, String password);
    UserDto login(String email, String password);
    UserDto getUser(Long id);
}
