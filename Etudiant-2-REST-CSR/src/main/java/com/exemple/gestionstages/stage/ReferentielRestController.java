package com.exemple.gestionstages.stage;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ReferentielRestController {

    private final ReferentielService referentielService;

    public ReferentielRestController(ReferentielService referentielService) {
        this.referentielService = referentielService;
    }

    @GetMapping("/etudiants")
    public List<Etudiant> listerEtudiants() {
        return referentielService.trouverEtudiants();
    }

    @PostMapping("/etudiants")
    public Etudiant creerEtudiant(@Valid @RequestBody Etudiant etudiant) {
        return referentielService.enregistrerEtudiant(etudiant);
    }

    @PutMapping("/etudiants/{id}")
    public Etudiant modifierEtudiant(@PathVariable Long id, @Valid @RequestBody Etudiant etudiant) {
        return referentielService.modifierEtudiant(id, etudiant);
    }

    @DeleteMapping("/etudiants/{id}")
    public void supprimerEtudiant(@PathVariable Long id) {
        referentielService.supprimerEtudiant(id);
    }

    @GetMapping("/enseignants")
    public List<Enseignant> listerEnseignants() {
        return referentielService.trouverEnseignants();
    }

    @PostMapping("/enseignants")
    public Enseignant creerEnseignant(@Valid @RequestBody Enseignant enseignant) {
        return referentielService.enregistrerEnseignant(enseignant);
    }

    @PutMapping("/enseignants/{id}")
    public Enseignant modifierEnseignant(@PathVariable Long id, @Valid @RequestBody Enseignant enseignant) {
        return referentielService.modifierEnseignant(id, enseignant);
    }

    @DeleteMapping("/enseignants/{id}")
    public void supprimerEnseignant(@PathVariable Long id) {
        referentielService.supprimerEnseignant(id);
    }

    @GetMapping("/entreprises")
    public List<Entreprise> listerEntreprises() {
        return referentielService.trouverEntreprises();
    }

    @PostMapping("/entreprises")
    public Entreprise creerEntreprise(@Valid @RequestBody Entreprise entreprise) {
        return referentielService.enregistrerEntreprise(entreprise);
    }

    @PutMapping("/entreprises/{id}")
    public Entreprise modifierEntreprise(@PathVariable Long id, @Valid @RequestBody Entreprise entreprise) {
        return referentielService.modifierEntreprise(id, entreprise);
    }

    @DeleteMapping("/entreprises/{id}")
    public void supprimerEntreprise(@PathVariable Long id) {
        referentielService.supprimerEntreprise(id);
    }
}
