package com.exemple.gestionstages.stage;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StageRepository extends JpaRepository<Stage, Long> {
    long countByEtapeValideeTrue();
    Optional<Stage> findFirstByEtudiantId(Long etudiantId);
    List<Stage> findAllByEncadrantId(Long enseignantId);
    boolean existsByEtudiantId(Long etudiantId);
    boolean existsByEncadrantId(Long enseignantId);
    boolean existsByEntrepriseId(Long entrepriseId);
}
