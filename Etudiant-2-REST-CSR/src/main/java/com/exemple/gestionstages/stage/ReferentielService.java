package com.exemple.gestionstages.stage;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ReferentielService {

    private final EtudiantRepository etudiantRepository;
    private final EnseignantRepository enseignantRepository;
    private final EntrepriseRepository entrepriseRepository;
    private final StageRepository stageRepository;

    public ReferentielService(EtudiantRepository etudiantRepository,
                              EnseignantRepository enseignantRepository,
                              EntrepriseRepository entrepriseRepository,
                              StageRepository stageRepository) {
        this.etudiantRepository = etudiantRepository;
        this.enseignantRepository = enseignantRepository;
        this.entrepriseRepository = entrepriseRepository;
        this.stageRepository = stageRepository;
    }

    public List<Etudiant> trouverEtudiants() {
        return etudiantRepository.findAll();
    }

    public List<Enseignant> trouverEnseignants() {
        return enseignantRepository.findAll();
    }

    public List<Entreprise> trouverEntreprises() {
        return entrepriseRepository.findAll();
    }

    public Etudiant trouverEtudiant(Long id) {
        return etudiantRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Étudiant introuvable."));
    }

    public Enseignant trouverEnseignant(Long id) {
        return enseignantRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Enseignant introuvable."));
    }

    public Entreprise trouverEntreprise(Long id) {
        return entrepriseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Entreprise introuvable."));
    }

    public Etudiant enregistrerEtudiant(Etudiant etudiant) {
        return etudiantRepository.save(etudiant);
    }

    public Enseignant enregistrerEnseignant(Enseignant enseignant) {
        return enseignantRepository.save(enseignant);
    }

    public Entreprise enregistrerEntreprise(Entreprise entreprise) {
        return entrepriseRepository.save(entreprise);
    }

    public Etudiant modifierEtudiant(Long id, Etudiant nouvellesDonnees) {
        Etudiant etudiant = trouverEtudiant(id);
        etudiant.setNom(nouvellesDonnees.getNom());
        etudiant.setEmail(nouvellesDonnees.getEmail());
        return etudiantRepository.save(etudiant);
    }

    public Enseignant modifierEnseignant(Long id, Enseignant nouvellesDonnees) {
        Enseignant enseignant = trouverEnseignant(id);
        enseignant.setNom(nouvellesDonnees.getNom());
        enseignant.setEmail(nouvellesDonnees.getEmail());
        return enseignantRepository.save(enseignant);
    }

    public Entreprise modifierEntreprise(Long id, Entreprise nouvellesDonnees) {
        Entreprise entreprise = trouverEntreprise(id);
        entreprise.setNom(nouvellesDonnees.getNom());
        entreprise.setDomaine(nouvellesDonnees.getDomaine());
        return entrepriseRepository.save(entreprise);
    }

    public void supprimerEtudiant(Long id) {
        trouverEtudiant(id);
        if (stageRepository.existsByEtudiantId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cet étudiant a déjà un stage.");
        }
        etudiantRepository.deleteById(id);
    }

    public void supprimerEnseignant(Long id) {
        trouverEnseignant(id);
        if (stageRepository.existsByEncadrantId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cet enseignant encadre déjà un stage.");
        }
        enseignantRepository.deleteById(id);
    }

    public void supprimerEntreprise(Long id) {
        trouverEntreprise(id);
        if (stageRepository.existsByEntrepriseId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette entreprise accueille déjà un stage.");
        }
        entrepriseRepository.deleteById(id);
    }
}
