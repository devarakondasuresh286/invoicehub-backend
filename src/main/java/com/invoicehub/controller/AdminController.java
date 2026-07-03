package com.invoicehub.controller;

import com.invoicehub.dto.AdminUserResponse;
import com.invoicehub.dto.ApiMessageResponse;
import com.invoicehub.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Tag(name = "Admin", description = "Administrative user management APIs")
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/users")
    @Operation(summary = "View Users", description = "Return all registered users. Requires admin role.")
    @ApiResponse(responseCode = "200", description = "Users returned")
    @ApiResponse(responseCode = "401", description = "JWT token is missing or invalid")
    @ApiResponse(responseCode = "403", description = "Admin role is required")
    public ResponseEntity<List<AdminUserResponse>> users() {
        return ResponseEntity.ok(adminService.users());
    }

    @PostMapping("/users")
    @Operation(summary = "Create User", description = "Create a user from the admin panel. Requires admin role.")
    @ApiResponse(responseCode = "200", description = "User created")
    @ApiResponse(responseCode = "400", description = "Invalid user request")
    @ApiResponse(responseCode = "401", description = "JWT token is missing or invalid")
    @ApiResponse(responseCode = "403", description = "Admin role is required")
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
    @Operation(summary = "Enable/Disable User", description = "Toggle a user's active status. Requires admin role.")
    @ApiResponse(responseCode = "200", description = "User active status changed")
    @ApiResponse(responseCode = "401", description = "JWT token is missing or invalid")
    @ApiResponse(responseCode = "403", description = "Admin role is required")
    @ApiResponse(responseCode = "404", description = "User not found")
    public ResponseEntity<AdminUserResponse> toggleActive(
            @Parameter(description = "User ID", required = true) @PathVariable Long id) {
        return ResponseEntity.ok(adminService.toggleActive(id));
    }

    @PutMapping("/users/{id}/role")
    @Operation(summary = "Change User Role", description = "Change a user's role. Requires admin role.")
    @ApiResponse(responseCode = "200", description = "User role changed")
    @ApiResponse(responseCode = "400", description = "Invalid role")
    @ApiResponse(responseCode = "401", description = "JWT token is missing or invalid")
    @ApiResponse(responseCode = "403", description = "Admin role is required")
    @ApiResponse(responseCode = "404", description = "User not found")
    public ResponseEntity<AdminUserResponse> updateRole(
            @Parameter(description = "User ID", required = true) @PathVariable Long id,
            @RequestBody Map<String, String> payload) {
        return ResponseEntity.ok(adminService.updateRole(id, payload.get("role")));
    }

    @DeleteMapping("/users/{id}")
    @Operation(summary = "Delete User", description = "Delete a user account. Requires admin role.")
    @ApiResponse(responseCode = "200", description = "User deleted")
    @ApiResponse(responseCode = "401", description = "JWT token is missing or invalid")
    @ApiResponse(responseCode = "403", description = "Admin role is required")
    @ApiResponse(responseCode = "404", description = "User not found")
    public ResponseEntity<ApiMessageResponse> delete(
            @Parameter(description = "User ID", required = true) @PathVariable Long id) {
        return ResponseEntity.ok(adminService.delete(id));
    }
}
