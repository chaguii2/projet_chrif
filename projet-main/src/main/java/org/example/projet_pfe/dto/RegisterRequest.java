package org.example.projet_pfe.dto;

import lombok.Data;
import org.example.projet_pfe.entity.Role;

@Data
public class RegisterRequest {
    private String nomUtilisateur;
    private String email;
    private String password;
    private Role role;
}