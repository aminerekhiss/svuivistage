package com.exemple.gestionstages.stage;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
class StageRepositoryTest {

    @Autowired
    private StageRepository stageRepository;

    @Autowired
    private EtudiantRepository etudiantRepository;

    @Autowired
    private EnseignantRepository enseignantRepository;

    @Autowired
    private EntrepriseRepository entrepriseRepository;

    @Test
    void enregistreEtRetrouveUnStage() {
        Etudiant etudiant = etudiantRepository.save(new Etudiant("Sara Martin", "sara@example.com"));
        Enseignant enseignant = enseignantRepository.save(new Enseignant("M. Dupont", "dupont@example.com"));
        Entreprise entreprise = entrepriseRepository.save(new Entreprise("Entreprise Exemple", "Informatique"));
        Stage stage = new Stage(
                etudiant,
                entreprise,
                enseignant,
                "Site web",
                20,
                "Première réunion faite.",
                "https://example.com"
        );

        Stage stageEnregistre = stageRepository.save(stage);

        assertThat(stageEnregistre.getId()).isNotNull();
        assertThat(stageRepository.findById(stageEnregistre.getId()))
                .get()
                .extracting(savedStage -> savedStage.getEtudiant().getNom())
                .isEqualTo("Sara Martin");
    }
}
