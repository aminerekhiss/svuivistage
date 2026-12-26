package com.exemple.gestionstages.stage;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;

public record ReunionDto(
        Long id,
        @NotNull(message = "L’identifiant du stage est obligatoire.")
        Long stageId,
        String nomEtudiant,
        @NotNull(message = "La date est obligatoire.")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        LocalDateTime date,
        @NotBlank(message = "Le compte rendu est obligatoire.")
        String compteRendu,
        String recommandations) {

    public static ReunionDto depuis(Reunion reunion) {
        return new ReunionDto(
                reunion.getId(),
                reunion.getStage().getId(),
                reunion.getStage().getEtudiant().getNom(),
                reunion.getDate(),
                reunion.getCompteRendu(),
                reunion.getRecommandations()
        );
    }
}
