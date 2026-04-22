package com.cinematix.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

/**
 * User Entity - represents a registered customer.
 */
@Entity
@Table(name = "users")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String name;

    private String phone;
    private String passwordHash; // In real app: BCrypt hashed

    @Enumerated(EnumType.STRING)
    private UserRole role;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<Booking> bookings;

    public enum UserRole {
        CUSTOMER, ADMIN
    }
}
