package org.example.projet_pfe.dto;

import lombok.Builder;
import lombok.Data;
import org.example.projet_pfe.entity.Role;
import java.time.LocalDate;

@Data
@Builder
public class UserResponse {
    private Long idUtilisateur;
    private String nomUtilisateur;
    private String email;
    private Role role;
    private LocalDate dateCreation;
    private Boolean statutCompte;
}