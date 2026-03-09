package org.example.projet_pfe.dto;

import lombok.Data;
import org.example.projet_pfe.entity.NiveauExpertise;

@Data
public class CandidatSkillDTO {
    private Long skillId;
    private String skillNom;
    private String skillCategorie;
    private NiveauExpertise niveau;
    private Integer anneesExperience;
}