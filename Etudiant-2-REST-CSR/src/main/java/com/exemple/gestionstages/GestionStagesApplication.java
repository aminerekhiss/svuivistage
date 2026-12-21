package com.exemple.gestionstages;

import com.exemple.gestionstages.stage.Stage;
import com.exemple.gestionstages.stage.StageRepository;
import com.exemple.gestionstages.stage.Etudiant;
import com.exemple.gestionstages.stage.EtudiantRepository;
import com.exemple.gestionstages.stage.Enseignant;
import com.exemple.gestionstages.stage.EnseignantRepository;
import com.exemple.gestionstages.stage.Entreprise;
import com.exemple.gestionstages.stage.EntrepriseRepository;
import com.exemple.gestionstages.stage.Reunion;
import com.exemple.gestionstages.stage.ReunionRepository;
import java.time.LocalDateTime;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class GestionStagesApplication {

    public static void main(String[] args) {
        SpringApplication.run(GestionStagesApplication.class, args);
    }

    @Bean
    CommandLineRunner ajouterExemple(StageRepository stages,
                                     EtudiantRepository etudiants,
                                     EnseignantRepository enseignants,
                                     EntrepriseRepository entreprises,
                                     ReunionRepository reunions) {
        return args -> {
            if (stages.count() == 0) {
                Etudiant etudiant = etudiants.save(new Etudiant("Amine Ben Ali", "amine@example.com"));
                Enseignant enseignant = enseignants.save(new Enseignant("Mme Trabelsi", "trabelsi@example.com"));
                Entreprise entreprise = entreprises.save(new Entreprise("Tech Solutions", "Informatique"));
                Stage stage = new Stage(
                        etudiant,
                        entreprise,
                        enseignant,
                        "Application de gestion",
                        35,
                        "Le travail avance bien.",
                        "https://github.com/"
                );
                stage.setRecommandations("Continuer la conception des écrans.");
                stages.save(stage);
                reunions.save(new Reunion(
                        stage,
                        LocalDateTime.now().minusDays(2),
                        "Première réunion de suivi.",
                        "Préparer une première version de l’application."
                ));
            }
        };
    }
}
