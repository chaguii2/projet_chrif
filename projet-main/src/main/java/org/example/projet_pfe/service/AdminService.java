package org.example.projet_pfe.service;

import org.example.projet_pfe.Exception.ResourceNotFoundException;
import org.example.projet_pfe.dto.UpdateUserRequest;
import org.example.projet_pfe.dto.UserResponse;
import org.example.projet_pfe.entity.Role;
import org.example.projet_pfe.entity.User;
import org.example.projet_pfe.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());
    }

    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec id: " + id));
        return mapToUserResponse(user);
    }

    public UserResponse createUser(UpdateUserRequest request) {
        // Vérifier si l'email existe déjà
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email déjà utilisé");
        }

        User user = User.builder()
                .nomUtilisateur(request.getNomUtilisateur())
                .email(request.getEmail())
                .motDePasse(passwordEncoder.encode("default123")) // Mot de passe par défaut
                .role(request.getRole())
                .dateCreation(LocalDate.now())
                .statutCompte(true)
                .build();

        User savedUser = userRepository.save(user);
        return mapToUserResponse(savedUser);
    }

    public UserResponse updateUser(Long id, UpdateUserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec id: " + id));

        // Vérifier si le nouvel email est déjà utilisé par un autre utilisateur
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

        if (request.getRole() != null) {
            user.setRole(request.getRole());
        }

        if (request.getStatutCompte() != null) {
            user.setStatutCompte(request.getStatutCompte());
        }

        User updatedUser = userRepository.save(user);
        return mapToUserResponse(updatedUser);
    }

    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec id: " + id));

        // Hard delete (suppression définitive)
        userRepository.delete(user);

        // Ou soft delete (désactivation seulement) :
        // user.setStatutCompte(false);
        // userRepository.save(user);
    }

    public UserResponse toggleUserStatus(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec id: " + id));

        user.setStatutCompte(!user.getStatutCompte());
        User updatedUser = userRepository.save(user);
        return mapToUserResponse(updatedUser);
    }

    public List<UserResponse> getUsersByRole(String roleName) {
        Role role = Role.valueOf(roleName.toUpperCase());
        return userRepository.findAll()
                .stream()
                .filter(user -> user.getRole() == role)
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());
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