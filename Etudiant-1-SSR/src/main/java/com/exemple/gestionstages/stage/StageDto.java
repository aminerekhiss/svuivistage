package com.exemple.gestionstages.stage;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record StageDto(
        Long id,
        @NotNull(message = "Choisissez un étudiant.")
        Long etudiantId,
        String nomEtudiant,
        @NotNull(message = "Choisissez une entreprise.")
        Long entrepriseId,
        String nomEntreprise,
        @NotNull(message = "Choisissez un enseignant.")
        Long encadrantId,
        String nomEncadrant,
        @NotBlank(message = "Le sujet du stage est obligatoire.")
        String sujet,
        @NotNull(message = "L’avancement est obligatoire.")
        @Min(value = 0, message = "L’avancement minimum est 0 %.")
        @Max(value = 100, message = "L’avancement maximum est 100 %.") Integer avancement,
        String observations,
        String recommandations,
        String lienLivrable,
        boolean etapeValidee) {

    public static StageDto depuis(Stage stage) {
        return new StageDto(
                stage.getId(),
                stage.getEtudiant().getId(),
                stage.getEtudiant().getNom(),
                stage.getEntreprise().getId(),
                stage.getEntreprise().getNom(),
                stage.getEncadrant().getId(),
                stage.getEncadrant().getNom(),
                stage.getSujet(),
                stage.getAvancement(),
                stage.getObservations(),
                stage.getRecommandations(),
                stage.getLienLivrable(),
                stage.isEtapeValidee()
        );
    }
}
