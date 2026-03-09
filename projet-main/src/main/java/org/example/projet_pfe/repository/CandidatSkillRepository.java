package org.example.projet_pfe.repository;

import org.example.projet_pfe.entity.CandidatSkill;
import org.example.projet_pfe.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CandidatSkillRepository extends JpaRepository<CandidatSkill, Long> {
    List<CandidatSkill> findByCandidat(User candidat);
    Optional<CandidatSkill> findByCandidatAndSkillId(User candidat, Long skillId);
    void deleteByCandidat(User candidat);
}