package org.example.projet_pfe.service;

import org.example.projet_pfe.Exception.ResourceNotFoundException;
import org.example.projet_pfe.dto.*;
import org.example.projet_pfe.entity.*;
import org.example.projet_pfe.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CandidatService {

    private final UserRepository userRepository;
    private final SkillRepository skillRepository;
    private final CandidatSkillRepository candidatSkillRepository;
    private final ProfilCandidatRepository profilCandidatRepository;
    private final CVParsingService cvParsingService; // À créer pour le parsing

    // Récupérer toutes les compétences disponibles (pour la matrice)
    public List<SkillDTO> getAllSkills() {
        return skillRepository.findByIsActiveTrue()
                .stream()
                .map(this::mapToSkillDTO)
                .collect(Collectors.toList());
    }

    // Récupérer les compétences par catégorie
    public List<SkillDTO> getSkillsByCategorie(String categorie) {
        return skillRepository.findByCategorie(categorie)
                .stream()
                .map(this::mapToSkillDTO)
                .collect(Collectors.toList());
    }

    // Récupérer le profil complet du candidat
    public CandidatProfileResponse getCandidatProfile(String email) {
        User candidat = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Candidat non trouvé"));

        ProfilCandidat profil = profilCandidatRepository.findByUser(candidat)
                .orElse(null);

        List<CandidatSkillDTO> competences = candidatSkillRepository.findByCandidat(candidat)
                .stream()
                .map(this::mapToCandidatSkillDTO)
                .collect(Collectors.toList());

        return CandidatProfileResponse.builder()
                .id(candidat.getIdUtilisateur())
                .email(candidat.getEmail())
                .nomUtilisateur(candidat.getNomUtilisateur())
                .titre(profil != null ? profil.getTitre() : null)
                .bio(profil != null ? profil.getBio() : null)
                .localisation(profil != null ? profil.getLocalisation() : null)
                .cvPath(profil != null ? profil.getCvPath() : null)
                .githubUrl(profil != null ? profil.getGithubUrl() : null)
                .linkedinUrl(profil != null ? profil.getLinkedinUrl() : null)
                .disponible(profil != null ? profil.getDisponible() : null)
                .competences(competences)
                .build();
    }

    // Mettre à jour le profil de base
    @Transactional
    public CandidatProfileResponse updateProfil(String email, ProfilCandidatDTO profilDTO) {
        User candidat = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Candidat non trouvé"));

        ProfilCandidat profil = profilCandidatRepository.findByUser(candidat)
                .orElse(ProfilCandidat.builder()
                        .user(candidat)
                        .dateCreation(LocalDateTime.now())
                        .build());

        profil.setTitre(profilDTO.getTitre());
        profil.setBio(profilDTO.getBio());
        profil.setLocalisation(profilDTO.getLocalisation());
        profil.setGithubUrl(profilDTO.getGithubUrl());
        profil.setLinkedinUrl(profilDTO.getLinkedinUrl());
        profil.setDisponible(profilDTO.getDisponible());
        profil.setDateMiseAJour(LocalDateTime.now());

        profilCandidatRepository.save(profil);

        return getCandidatProfile(email);
    }

    // Ajouter ou mettre à jour une compétence
    @Transactional
    public CandidatSkillDTO addOrUpdateSkill(String email, CandidatSkillDTO skillDTO) {
        User candidat = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Candidat non trouvé"));

        Skill skill = skillRepository.findById(skillDTO.getSkillId())
                .orElseThrow(() -> new ResourceNotFoundException("Compétence non trouvée"));

        CandidatSkill candidatSkill = candidatSkillRepository
                .findByCandidatAndSkillId(candidat, skillDTO.getSkillId())
                .orElse(CandidatSkill.builder()
                        .candidat(candidat)
                        .skill(skill)
                        .build());

        candidatSkill.setNiveau(skillDTO.getNiveau());
        candidatSkill.setAnneesExperience(skillDTO.getAnneesExperience());

        CandidatSkill saved = candidatSkillRepository.save(candidatSkill);
        return mapToCandidatSkillDTO(saved);
    }

    // Supprimer une compétence
    @Transactional
    public void removeSkill(String email, Long skillId) {
        User candidat = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Candidat non trouvé"));

        candidatSkillRepository.findByCandidatAndSkillId(candidat, skillId)
                .ifPresent(candidatSkillRepository::delete);
    }

    // Upload CV et parsing automatique
    @Transactional
    public List<CandidatSkillDTO> uploadCVAndParse(String email, MultipartFile cvFile) {
        User candidat = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Candidat non trouvé"));

        // Sauvegarder le fichier CV
        String cvPath = saveCVFile(cvFile, candidat.getEmail());

        // Mettre à jour le profil avec le chemin du CV
        ProfilCandidat profil = profilCandidatRepository.findByUser(candidat)
                .orElse(ProfilCandidat.builder()
                        .user(candidat)
                        .dateCreation(LocalDateTime.now())
                        .build());
        profil.setCvPath(cvPath);
        profil.setDateMiseAJour(LocalDateTime.now());
        profilCandidatRepository.save(profil);

        // Parser le CV pour extraire les compétences
        List<Skill> competencesDetectees = cvParsingService.parseCV(cvFile);

        // Ajouter automatiquement les compétences détectées
        for (Skill skill : competencesDetectees) {
            CandidatSkill candidatSkill = CandidatSkill.builder()
                    .candidat(candidat)
                    .skill(skill)
                    .niveau(NiveauExpertise.INTERMEDIAIRE) // Niveau par défaut
                    .build();
            candidatSkillRepository.save(candidatSkill);
        }

        return candidatSkillRepository.findByCandidat(candidat)
                .stream()
                .map(this::mapToCandidatSkillDTO)
                .collect(Collectors.toList());
    }

    // Méthodes de mapping
    private SkillDTO mapToSkillDTO(Skill skill) {
        SkillDTO dto = new SkillDTO();
        dto.setId(skill.getId());
        dto.setNom(skill.getNom());
        dto.setCategorie(skill.getCategorie());
        dto.setDescription(skill.getDescription());
        return dto;
    }

    private CandidatSkillDTO mapToCandidatSkillDTO(CandidatSkill candidatSkill) {
        CandidatSkillDTO dto = new CandidatSkillDTO();
        dto.setSkillId(candidatSkill.getSkill().getId());
        dto.setSkillNom(candidatSkill.getSkill().getNom());
        dto.setSkillCategorie(candidatSkill.getSkill().getCategorie());
        dto.setNiveau(candidatSkill.getNiveau());
        dto.setAnneesExperience(candidatSkill.getAnneesExperience());
        return dto;
    }

    private String saveCVFile(MultipartFile file, String email) {
        // Implémentez la logique de sauvegarde du fichier
        // Retournez le chemin du fichier sauvegardé
        return "/uploads/cv/" + email + "_" + file.getOriginalFilename();
    }
}