package org.example.projet_pfe.controller;

import org.example.projet_pfe.dto.*;
import org.example.projet_pfe.service.CandidatService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/candidat")
@RequiredArgsConstructor
public class CandidatController {

    private final CandidatService candidatService;

    // Récupérer toutes les compétences disponibles (Skills Matrix)
    @GetMapping("/skills")
    public ResponseEntity<List<SkillDTO>> getAllSkills() {
        return ResponseEntity.ok(candidatService.getAllSkills());
    }

    // Récupérer les compétences par catégorie
    @GetMapping("/skills/categorie/{categorie}")
    public ResponseEntity<List<SkillDTO>> getSkillsByCategorie(@PathVariable String categorie) {
        return ResponseEntity.ok(candidatService.getSkillsByCategorie(categorie));
    }

    // Récupérer le profil complet du candidat connecté
    @GetMapping("/profile")
    public ResponseEntity<CandidatProfileResponse> getMyProfile(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(candidatService.getCandidatProfile(userDetails.getUsername()));
    }

    // Mettre à jour le profil
    @PutMapping("/profile")
    public ResponseEntity<CandidatProfileResponse> updateProfile(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody ProfilCandidatDTO profilDTO) {
        return ResponseEntity.ok(candidatService.updateProfil(userDetails.getUsername(), profilDTO));
    }

    // Ajouter une compétence
    @PostMapping("/skills")
    public ResponseEntity<CandidatSkillDTO> addSkill(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody CandidatSkillDTO skillDTO) {
        return ResponseEntity.ok(candidatService.addOrUpdateSkill(userDetails.getUsername(), skillDTO));
    }

    // Mettre à jour une compétence
    @PutMapping("/skills/{skillId}")
    public ResponseEntity<CandidatSkillDTO> updateSkill(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long skillId,
            @RequestBody CandidatSkillDTO skillDTO) {
        skillDTO.setSkillId(skillId);
        return ResponseEntity.ok(candidatService.addOrUpdateSkill(userDetails.getUsername(), skillDTO));
    }

    // Supprimer une compétence
    @DeleteMapping("/skills/{skillId}")
    public ResponseEntity<Void> removeSkill(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long skillId) {
        candidatService.removeSkill(userDetails.getUsername(), skillId);
        return ResponseEntity.noContent().build();
    }

    // Upload CV pour parsing automatique
    @PostMapping("/cv/upload")
    public ResponseEntity<List<CandidatSkillDTO>> uploadCV(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(candidatService.uploadCVAndParse(userDetails.getUsername(), file));
    }

    // Récupérer toutes mes compétences
    @GetMapping("/my-skills")
    public ResponseEntity<List<CandidatSkillDTO>> getMySkills(
            @AuthenticationPrincipal UserDetails userDetails) {
        CandidatProfileResponse profile = candidatService.getCandidatProfile(userDetails.getUsername());
        return ResponseEntity.ok(profile.getCompetences());
    }
}