package org.example.projet_pfe.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Table(name = "profils_candidats")
public class ProfilCandidat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;

    private String titre;
    private String bio;
    private String localisation;
    private String cvPath;
    private String githubUrl;
    private String linkedinUrl;
    private Boolean disponible;
    private LocalDateTime dateCreation;
    private LocalDateTime dateMiseAJour;
}