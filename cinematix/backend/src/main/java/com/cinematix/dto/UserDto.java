package com.cinematix.dto;

import com.cinematix.entity.User;
import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class UserDto {
    private Long id;
    private String name;
    private String email;
    private String phone;
    private User.UserRole role;
}
