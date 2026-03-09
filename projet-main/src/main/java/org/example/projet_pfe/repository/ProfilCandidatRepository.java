package org.example.projet_pfe.repository;

import org.example.projet_pfe.entity.ProfilCandidat;
import org.example.projet_pfe.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface ProfilCandidatRepository extends JpaRepository<ProfilCandidat, Long> {
    Optional<ProfilCandidat> findByUser(User user);
    boolean existsByUser(User user);
}