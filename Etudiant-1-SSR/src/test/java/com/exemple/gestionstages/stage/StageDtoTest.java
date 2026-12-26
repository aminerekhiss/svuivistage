package com.exemple.gestionstages.stage;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class StageDtoTest {

    @Test
    void convertitUnStageEnDtoSansExposerLEntiteJpa() {
        Etudiant etudiant = new Etudiant("Sara Martin", "sara@example.com");
        Enseignant enseignant = new Enseignant("M. Dupont", "dupont@example.com");
        Entreprise entreprise = new Entreprise("Entreprise Exemple", "Informatique");
        Stage stage = new Stage(
                etudiant,
                entreprise,
                enseignant,
                "Site web",
                20,
                "Première réunion faite.",
                "https://example.com"
        );
        stage.setId(5L);

        StageDto dto = StageDto.depuis(stage);

        assertThat(dto.id()).isEqualTo(5L);
        assertThat(dto.nomEtudiant()).isEqualTo("Sara Martin");
        assertThat(dto.nomEntreprise()).isEqualTo("Entreprise Exemple");
        assertThat(dto.nomEncadrant()).isEqualTo("M. Dupont");
        assertThat(dto.avancement()).isEqualTo(20);
    }
}
