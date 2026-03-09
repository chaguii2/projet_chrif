package org.example.projet_pfe.config;

import org.example.projet_pfe.entity.Skill;
import org.example.projet_pfe.repository.SkillRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final SkillRepository skillRepository;

    @Override
    public void run(String... args) throws Exception {
        if (skillRepository.count() == 0) {
            // Compétences techniques
            saveSkill("Java", "Technique", "Programmation orientée objet");
            saveSkill("Python", "Technique", "Langage polyvalent");
            saveSkill("JavaScript", "Technique", "Langage web");
            saveSkill("React", "Technique", "Framework frontend");
            saveSkill("Spring Boot", "Technique", "Framework Java");
            saveSkill("PostgreSQL", "Technique", "Base de données relationnelle");
            saveSkill("MongoDB", "Technique", "Base de données NoSQL");
            saveSkill("Docker", "Technique", "Conteneurisation");
            saveSkill("AWS", "Technique", "Cloud computing");

            // Soft Skills
            saveSkill("Gestion de projet", "Soft Skill", "Management d'équipe");
            saveSkill("Communication", "Soft Skill", "Communication efficace");
            saveSkill("Travail d'équipe", "Soft Skill", "Collaboration");

            // Langues
            saveSkill("Français", "Langue", "Langue maternelle");
            saveSkill("Anglais", "Langue", "Langue étrangère");
            saveSkill("Arabe", "Langue", "Langue maternelle");
        }
    }

    private void saveSkill(String nom, String categorie, String description) {
        Skill skill = Skill.builder()
                .nom(nom)
                .categorie(categorie)
                .description(description)
                .isActive(true)
                .build();
        skillRepository.save(skill);
    }
}