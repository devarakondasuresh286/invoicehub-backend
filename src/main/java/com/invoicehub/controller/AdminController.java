package com.invoicehub.controller;

import com.invoicehub.dto.AdminUserResponse;
import com.invoicehub.dto.ApiMessageResponse;
import com.invoicehub.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/users")
    public ResponseEntity<List<AdminUserResponse>> users() {
        return ResponseEntity.ok(adminService.users());
    }

    @PostMapping("/users")
    public ResponseEntity<AdminUserResponse> createUser(@RequestBody Map<String, String> payload) {
        return ResponseEntity.ok(
                adminService.createUser(
                        payload.getOrDefault("fullName", "New User"),
                        payload.get("email"),
                        payload.getOrDefault("password", "ChangeMe123"),
                        payload.getOrDefault("role", "ROLE_USER")
                )
        );
    }

    @PutMapping("/users/{id}/toggle-active")
    public ResponseEntity<AdminUserResponse> toggleActive(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.toggleActive(id));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<ApiMessageResponse> delete(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.delete(id));
    }
}
