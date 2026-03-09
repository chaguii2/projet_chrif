package org.example.projet_pfe.dto;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class CandidatProfileResponse {
    private Long id;
    private String email;
    private String nomUtilisateur;
    private String titre;
    private String bio;
    private String localisation;
    private String cvPath;
    private String githubUrl;
    private String linkedinUrl;
    private Boolean disponible;
    private List<CandidatSkillDTO> competences;
}