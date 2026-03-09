package org.example.projet_pfe.dto;

import lombok.Data;
import java.util.List;

@Data
public class ProfilCandidatDTO {
    private String titre;
    private String bio;
    private String localisation;
    private String githubUrl;
    private String linkedinUrl;
    private Boolean disponible;
    private List<CandidatSkillDTO> competences;
}