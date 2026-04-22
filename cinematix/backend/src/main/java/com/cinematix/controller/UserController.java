package com.cinematix.controller;

import com.cinematix.dto.*;
import com.cinematix.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserDto>> register(@RequestBody Map<String, String> body) {
        UserDto user = userService.register(
                body.get("name"), body.get("email"),
                body.get("phone"), body.get("password"));
        return ResponseEntity.ok(ApiResponse.success(user, "Registration successful!"));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<UserDto>> login(@RequestBody Map<String, String> body) {
        UserDto user = userService.login(body.get("email"), body.get("password"));
        return ResponseEntity.ok(ApiResponse.success(user, "Login successful!"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserDto>> getUser(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(userService.getUser(id)));
    }
}
