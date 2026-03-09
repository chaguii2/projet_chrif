package org.example.projet_pfe.controller;

import org.example.projet_pfe.dto.ChangePasswordRequest;
import org.example.projet_pfe.dto.UpdateUserRequest;
import org.example.projet_pfe.dto.UserResponse;
import org.example.projet_pfe.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // Voir son propre profil
    @GetMapping("/profile")
    public ResponseEntity<UserResponse> getMyProfile(@AuthenticationPrincipal UserDetails userDetails) {
        String email = userDetails.getUsername();
        return ResponseEntity.ok(userService.getUserByEmail(email));
    }

    // Mettre à jour son propre profil (sauf rôle et statut)
    @PutMapping("/profile")
    public ResponseEntity<UserResponse> updateMyProfile(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody UpdateUserRequest request) {
        String email = userDetails.getUsername();
        return ResponseEntity.ok(userService.updateMyProfile(email, request));
    }

    // Changer son mot de passe
    @PostMapping("/change-password")
    public ResponseEntity<String> changePassword(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody ChangePasswordRequest request) {
        String email = userDetails.getUsername();
        userService.changePassword(email, request);
        return ResponseEntity.ok("Mot de passe changé avec succès");
    }

    // Désactiver son propre compte
    @PostMapping("/deactivate")
    public ResponseEntity<String> deactivateMyAccount(@AuthenticationPrincipal UserDetails userDetails) {
        String email = userDetails.getUsername();
        userService.deactivateMyAccount(email);
        return ResponseEntity.ok("Compte désactivé avec succès");
    }
}