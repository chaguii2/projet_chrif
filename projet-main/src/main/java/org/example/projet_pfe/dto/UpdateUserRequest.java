package org.example.projet_pfe.dto;

import lombok.Data;
import org.example.projet_pfe.entity.Role;

@Data
public class UpdateUserRequest {
    private String nomUtilisateur;
    private String email;
    private Role role;
    private Boolean statutCompte;
}