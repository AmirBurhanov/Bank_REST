package com.example.bankcards.controller;

import com.example.bankcards.dto.UserDto;
import com.example.bankcards.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
@Tag(name = "User Management", description = "API для управления пользователями")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    @Operation(summary = "Получить всех пользователей", description = "Возвращает список всех зарегистрированных пользователей")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        List<UserDto> userDtos = userService.getAllUsers();
        List<UserResponse> responses = userDtos.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить пользователя по ID", description = "Возвращает информацию о конкретном пользователе")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {
        UserDto userDto = userService.getUserById(id);
        return ResponseEntity.ok(convertToResponse(userDto));
    }

    @PostMapping
    @Operation(summary = "Создать нового пользователя", description = "Регистрирует нового пользователя в системе")
    public ResponseEntity<UserResponse> createUser(@RequestBody UserRequest userRequest) {
        UserDto userDto = convertRequestToUserDto(userRequest);
        UserDto createdUser = userService.createUser(userDto);
        return ResponseEntity.ok(convertToResponse(createdUser));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Обновить пользователя", description = "Обновляет информацию о пользователе")
    public ResponseEntity<UserResponse> updateUser(@PathVariable Long id, @RequestBody UserRequest userRequest) {
        UserDto userDto = convertRequestToUserDto(userRequest);
        UserDto updatedUser = userService.updateUser(id, userDto);
        return ResponseEntity.ok(convertToResponse(updatedUser));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить пользователя", description = "Удаляет пользователя из системы")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/role")
    @Operation(summary = "Изменить роль пользователя", description = "Изменяет роль пользователя")
    public ResponseEntity<UserResponse> changeUserRole(@PathVariable Long id, @RequestParam String role) {
        UserDto updatedUser = userService.changeUserRole(id, com.example.bankcards.security.model.Role.valueOf(role));
        return ResponseEntity.ok(convertToResponse(updatedUser));
    }

    private UserDto convertRequestToUserDto(UserRequest request) {
        UserDto dto = new UserDto();
        dto.setEmail(request.getEmail());
        dto.setPassword(request.getPassword());
        dto.setFirstName(request.getFirstName());
        dto.setLastName(request.getLastName());
        dto.setPhone(request.getPhone());
        return dto;
    }

    private UserResponse convertToResponse(UserDto dto) {
        UserResponse response = new UserResponse();
        response.setId(dto.getId());
        response.setEmail(dto.getEmail());
        response.setFirstName(dto.getFirstName());
        response.setLastName(dto.getLastName());
        response.setPhone(dto.getPhone());
        response.setRole(dto.getRole().name()); // Преобразуем Role в String
        return response;
    }

    // DTO классы
    public static class UserRequest {
        private String email;
        private String password;
        private String firstName;
        private String lastName;
        private String phone;

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getFirstName() { return firstName; }
        public void setFirstName(String firstName) { this.firstName = firstName; }
        public String getLastName() { return lastName; }
        public void setLastName(String lastName) { this.lastName = lastName; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
    }

    public static class UserResponse {
        private Long id;
        private String email;
        private String firstName;
        private String lastName;
        private String phone;
        private String role; // Изменено на String

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getFirstName() { return firstName; }
        public void setFirstName(String firstName) { this.firstName = firstName; }
        public String getLastName() { return lastName; }
        public void setLastName(String lastName) { this.lastName = lastName; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; } // Принимает String
    }
}