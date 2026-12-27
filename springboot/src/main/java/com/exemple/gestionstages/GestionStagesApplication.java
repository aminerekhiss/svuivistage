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
import java.util.List;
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
                while (etudiants.count() < 3) {
                    int index = (int) etudiants.count();
                    String[] noms = {"Amine Ben Ali", "Sara Mansour", "Youssef Gharbi"};
                    String[] emails = {"amine@example.com", "sara@example.com", "youssef@example.com"};
                    etudiants.save(new Etudiant(noms[index], emails[index]));
                }
                while (enseignants.count() < 3) {
                    int index = (int) enseignants.count();
                    String[] noms = {"Mme Trabelsi", "M. Ben Salah", "Mme Khelifi"};
                    String[] emails = {"trabelsi@example.com", "bensalah@example.com", "khelifi@example.com"};
                    enseignants.save(new Enseignant(noms[index], emails[index]));
                }
                while (entreprises.count() < 3) {
                    int index = (int) entreprises.count();
                    String[] noms = {"Tech Solutions", "Innovate Lab", "Digital Tunisia"};
                    String[] domaines = {"Informatique", "Recherche et développement", "Services numériques"};
                    entreprises.save(new Entreprise(noms[index], domaines[index]));
                }

                List<Etudiant> listeEtudiants = etudiants.findAll();
                List<Enseignant> listeEnseignants = enseignants.findAll();
                List<Entreprise> listeEntreprises = entreprises.findAll();

                Stage stage1 = new Stage(
                        listeEtudiants.get(0), listeEntreprises.get(0), listeEnseignants.get(0),
                        "Application de gestion des stages", 35,
                        "La collecte des besoins est terminée.", "https://github.com/"
                );
                stage1.setRecommandations("Continuer la conception des écrans.");

                Stage stage2 = new Stage(
                        listeEtudiants.get(1), listeEntreprises.get(1), listeEnseignants.get(1),
                        "Plateforme collaborative pour les équipes", 60,
                        "Le prototype fonctionnel est en cours de validation.", "https://example.com/livrable-2"
                );
                stage2.setRecommandations("Préparer les tests utilisateurs.");

                Stage stage3 = new Stage(
                        listeEtudiants.get(2), listeEntreprises.get(2), listeEnseignants.get(2),
                        "Tableau de bord d’analyse commerciale", 80,
                        "Les principaux indicateurs sont disponibles.", "https://example.com/livrable-3"
                );
                stage3.setRecommandations("Finaliser les rapports et la documentation.");

                stages.saveAll(List.of(stage1, stage2, stage3));

                reunions.saveAll(List.of(
                        new Reunion(stage1, LocalDateTime.now().minusDays(2),
                                "Première réunion de suivi.", "Préparer une première version de l’application."),
                        new Reunion(stage2, LocalDateTime.now().minusDays(1),
                                "Revue du prototype.", "Recueillir les retours des utilisateurs."),
                        new Reunion(stage3, LocalDateTime.now(),
                                "Point d’avancement.", "Préparer la démonstration finale.")
                ));
            }
        };
    }
}
