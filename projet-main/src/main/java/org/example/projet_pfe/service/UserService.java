package org.example.projet_pfe.service;

import org.example.projet_pfe.Exception.ResourceNotFoundException;
import org.example.projet_pfe.dto.ChangePasswordRequest;
import org.example.projet_pfe.dto.UpdateUserRequest;
import org.example.projet_pfe.dto.UserResponse;
import org.example.projet_pfe.entity.User;
import org.example.projet_pfe.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserResponse getUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec email: " + email));
        return mapToUserResponse(user);
    }

    public UserResponse updateMyProfile(String email, UpdateUserRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec email: " + email));

        // Vérifier si le nouvel email est déjà utilisé
        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
            userRepository.findByEmail(request.getEmail())
                    .ifPresent(u -> {
                        throw new RuntimeException("Email déjà utilisé");
                    });
            user.setEmail(request.getEmail());
        }

        if (request.getNomUtilisateur() != null) {
            user.setNomUtilisateur(request.getNomUtilisateur());
        }

        // Note: l'utilisateur ne peut pas changer son propre rôle ou statut

        User updatedUser = userRepository.save(user);
        return mapToUserResponse(updatedUser);
    }

    public void changePassword(String email, ChangePasswordRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec email: " + email));

        // Vérifier l'ancien mot de passe
        if (!passwordEncoder.matches(request.getOldPassword(), user.getMotDePasse())) {
            throw new RuntimeException("Ancien mot de passe incorrect");
        }

        // Changer le mot de passe
        user.setMotDePasse(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    public void deactivateMyAccount(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec email: " + email));

        user.setStatutCompte(false);
        userRepository.save(user);
    }

    private UserResponse mapToUserResponse(User user) {
        return UserResponse.builder()
                .idUtilisateur(user.getIdUtilisateur())
                .nomUtilisateur(user.getNomUtilisateur())
                .email(user.getEmail())
                .role(user.getRole())
                .dateCreation(user.getDateCreation())
                .statutCompte(user.getStatutCompte())
                .build();
    }
}