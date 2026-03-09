package org.example.projet_pfe.repository;

import org.example.projet_pfe.entity.Skill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SkillRepository extends JpaRepository<Skill, Long> {
    List<Skill> findByCategorie(String categorie);
    List<Skill> findByIsActiveTrue();
    boolean existsByNom(String nom);
}