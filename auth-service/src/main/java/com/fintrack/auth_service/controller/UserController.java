package com.fintrack.auth_service.controller;

import com.fintrack.auth_service.dto.request.AssignRoleRequest;
import com.fintrack.auth_service.dto.request.ChangePasswordRequest;
import com.fintrack.auth_service.dto.request.RegisterRequest;
import com.fintrack.auth_service.dto.response.UserResponse;
import com.fintrack.auth_service.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/auth/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
//    private final RoleService roleService;

    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(userService.updateUser(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok("User deleted successfully");
    }

    @PutMapping("/{id}/change-password")
    public ResponseEntity<String> changePassword(
            @PathVariable Long id,
            @Valid @RequestBody ChangePasswordRequest request,
            HttpServletRequest httpRequest) {
        userService.changePassword(id, request, httpRequest.getRemoteAddr());
        return ResponseEntity.ok("Password changed successfully");
    }

    @PutMapping("/{id}/deactivate")
    public ResponseEntity<String> deactivateUser(@PathVariable Long id) {
        userService.deactivateUser(id);
        return ResponseEntity.ok("User deactivated");
    }

    @PostMapping("/{id}/assign-role")
    public ResponseEntity<String> assignRole(
            @PathVariable Long id,
            @RequestBody AssignRoleRequest request) {
        userService.assignRole(id, request.getRoleId());
        return ResponseEntity.ok("Role assigned successfully");
    }


}
