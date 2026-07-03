package com.invoicehub.service;

import com.invoicehub.dto.AdminUserResponse;
import com.invoicehub.dto.ApiMessageResponse;
import com.invoicehub.entity.RoleName;
import com.invoicehub.entity.User;
import com.invoicehub.exception.BadRequestException;
import com.invoicehub.exception.ResourceNotFoundException;
import com.invoicehub.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public List<AdminUserResponse> users() {
        return userRepository.findAll().stream().map(this::map).toList();
    }

    public AdminUserResponse createUser(String fullName, String email, String password, String role) {
        RoleName roleName = RoleName.valueOf(role.toUpperCase());
        User user = User.builder()
                .fullName(fullName)
                .email(email)
                .password(passwordEncoder.encode(password))
                .role(roleName)
                .active(true)
                .build();
        return map(userRepository.save(user));
    }

    public AdminUserResponse toggleActive(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        user.setActive(!user.isActive());
        return map(userRepository.save(user));
    }

    public AdminUserResponse updateRole(Long id, String role) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        try {
            user.setRole(RoleName.valueOf(role.toUpperCase()));
        } catch (Exception ignored) {
            throw new BadRequestException("Invalid role: " + role);
        }

        return map(userRepository.save(user));
    }

    public ApiMessageResponse delete(Long id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
        return new ApiMessageResponse("User deleted");
    }

    private AdminUserResponse map(User user) {
        return new AdminUserResponse(user.getId(), user.getFullName(), user.getEmail(), user.getRole().name(), user.isActive());
    }
}
