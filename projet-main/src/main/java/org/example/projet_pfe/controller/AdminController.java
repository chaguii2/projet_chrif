package org.example.projet_pfe.controller;

import org.example.projet_pfe.dto.UpdateUserRequest;
import org.example.projet_pfe.dto.UserResponse;
import org.example.projet_pfe.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')") // Toutes les méthodes nécessitent le rôle ADMIN
public class AdminController {

    private final AdminService adminService;

    // Lire tous les utilisateurs
    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(adminService.getAllUsers());
    }

    // Lire un utilisateur par ID
    @GetMapping("/users/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.getUserById(id));
    }

    // Créer un utilisateur (par admin)
    @PostMapping("/users")
    public ResponseEntity<UserResponse> createUser(@RequestBody UpdateUserRequest request) {
        return ResponseEntity.ok(adminService.createUser(request));
    }

    // Mettre à jour un utilisateur
    @PutMapping("/users/{id}")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable Long id,
            @RequestBody UpdateUserRequest request) {
        return ResponseEntity.ok(adminService.updateUser(id, request));
    }

    // Supprimer un utilisateur (soft delete ou hard delete)
    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        adminService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    // Activer/Désactiver un utilisateur
    @PatchMapping("/users/{id}/status")
    public ResponseEntity<UserResponse> toggleUserStatus(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.toggleUserStatus(id));
    }

    // Rechercher des utilisateurs par rôle
    @GetMapping("/users/role/{role}")
    public ResponseEntity<List<UserResponse>> getUsersByRole(@PathVariable String role) {
        return ResponseEntity.ok(adminService.getUsersByRole(role));
    }
}