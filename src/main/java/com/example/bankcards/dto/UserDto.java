package com.example.bankcards.dto;

import com.example.bankcards.security.model.Role;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserDto {
    private Long id; // Используем Long вместо UUID
    private String email;
    private String firstName;
    private String lastName;
    private String phone;
    private Role role;
    private LocalDateTime createdAt;

    // Добавим поле password для регистрации
    private String password;

    // Геттеры и сеттеры уже есть благодаря @Data
}