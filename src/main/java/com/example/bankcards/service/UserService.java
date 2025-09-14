// UserService.java
package com.example.bankcards.service;

import com.example.bankcards.dto.UserDto;
import com.example.bankcards.entity.User;
import com.example.bankcards.security.model.Role;

import java.util.List;

public interface UserService {
    UserDto createUser(User user); // Оставляем для обратной совместимости
    UserDto createUser(UserDto userDto); // Добавляем новый метод
    UserDto getUserById(Long id);
    UserDto getUserByEmail(String email);
    List<UserDto> getAllUsers();
    UserDto updateUser(Long id, User userDetails); // Оставляем для обратной совместимости
    UserDto updateUser(Long id, UserDto userDetails); // Добавляем новый метод
    void deleteUser(Long id);
    UserDto changeUserRole(Long id, Role role);
}