package org.example.projet_pfe.service;

import org.example.projet_pfe.entity.Skill;
import org.example.projet_pfe.repository.SkillRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SimpleCVParsingService implements CVParsingService {

    private final SkillRepository skillRepository;

    @Override
    public List<Skill> parseCV(MultipartFile cvFile) {
        String text = extractTextFromPDF(cvFile);
        List<String> detectedSkillNames = detectSkills(text);

        // Récupérer les compétences correspondantes dans la base
        List<Skill> skills = new ArrayList<>();
        for (String skillName : detectedSkillNames) {
            // Chercher la compétence dans la base (ignorer la casse)
            skillRepository.findAll().stream()
                    .filter(s -> s.getNom().equalsIgnoreCase(skillName))
                    .findFirst()
                    .ifPresent(skills::add);
        }

        return skills;
    }

    @Override
    public String extractTextFromPDF(MultipartFile file) {
        // Pour l'instant, version simplifiée
        // À remplacer par Apache PDFBox ou Tika
        try {
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(file.getInputStream()));
            StringBuilder text = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                text.append(line).append("\n");
            }
            return text.toString();
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    @Override
    public List<String> detectSkills(String text) {
        List<String> detected = new ArrayList<>();
        List<Skill> allSkills = skillRepository.findAll();

        for (Skill skill : allSkills) {
            if (text.toLowerCase().contains(skill.getNom().toLowerCase())) {
                detected.add(skill.getNom());
            }
        }

        return detected;
    }
}