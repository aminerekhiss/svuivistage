package com.exemple.gestionstages.stage;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReunionRepository extends JpaRepository<Reunion, Long> {
    List<Reunion> findAllByStageId(Long stageId);
}
