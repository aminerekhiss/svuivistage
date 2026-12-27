package com.exemple.gestionstages.stage;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class StageService {

    private final StageRepository stageRepository;
    private final ReunionRepository reunionRepository;
    private final ReferentielService referentielService;

    public StageService(StageRepository stageRepository, ReunionRepository reunionRepository,
                        ReferentielService referentielService) {
        this.stageRepository = stageRepository;
        this.reunionRepository = reunionRepository;
        this.referentielService = referentielService;
    }

    public List<Stage> trouverTous() {
        return stageRepository.findAll(Sort.by("id").descending());
    }

    public Stage trouverParId(Long id) {
        return stageRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Stage introuvable."));
    }

    public Stage trouverParEtudiant(Long etudiantId) {
        return stageRepository.findFirstByEtudiantId(etudiantId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Stage introuvable."));
    }

    public Optional<Stage> trouverStageParEtudiant(Long etudiantId) {
        return stageRepository.findFirstByEtudiantId(etudiantId);
    }

    public List<Stage> trouverParEnseignant(Long enseignantId) {
        return stageRepository.findAllByEncadrantId(enseignantId);
    }

    public Stage creer(StageForm form) {
        Stage stage = new Stage(
                referentielService.trouverEtudiant(form.getEtudiantId()),
                referentielService.trouverEntreprise(form.getEntrepriseId()),
                referentielService.trouverEnseignant(form.getEncadrantId()),
                form.getSujet(),
                form.getAvancement(),
                form.getObservations(),
                form.getLienLivrable()
        );
        stage.setRecommandations(form.getRecommandations());
        return stageRepository.save(stage);
    }

    public Stage creer(StageDto dto) {
        Stage stage = new Stage(
                referentielService.trouverEtudiant(dto.etudiantId()),
                referentielService.trouverEntreprise(dto.entrepriseId()),
                referentielService.trouverEnseignant(dto.encadrantId()),
                dto.sujet(),
                dto.avancement(),
                dto.observations(),
                dto.lienLivrable()
        );
        stage.setRecommandations(dto.recommandations());
        stage.setEtapeValidee(dto.etapeValidee());
        return stageRepository.save(stage);
    }

    public Stage modifier(Long id, StageDto dto) {
        Stage stage = trouverParId(id);
        stage.setEtudiant(referentielService.trouverEtudiant(dto.etudiantId()));
        stage.setEntreprise(referentielService.trouverEntreprise(dto.entrepriseId()));
        stage.setEncadrant(referentielService.trouverEnseignant(dto.encadrantId()));
        stage.setSujet(dto.sujet());
        stage.setAvancement(dto.avancement());
        stage.setObservations(dto.observations());
        stage.setRecommandations(dto.recommandations());
        stage.setLienLivrable(dto.lienLivrable());
        stage.setEtapeValidee(dto.etapeValidee());
        return stageRepository.save(stage);
    }

    public Stage declarerAvancement(Long etudiantId, Integer avancement, String lienLivrable) {
        if (avancement == null || avancement < 0 || avancement > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "L’avancement doit être entre 0 et 100 %.");
        }
        Stage stage = trouverParEtudiant(etudiantId);
        stage.setAvancement(avancement);
        stage.setLienLivrable(lienLivrable);
        return stageRepository.save(stage);
    }

    public Stage mettreAJourAvancement(Long stageId, Integer avancement, String lienLivrable) {
        if (avancement == null || avancement < 0 || avancement > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "L’avancement doit être entre 0 et 100 %.");
        }
        Stage stage = trouverParId(stageId);
        stage.setAvancement(avancement);
        stage.setLienLivrable(lienLivrable);
        return stageRepository.save(stage);
    }

    public Stage mettreAJourSuivi(Long id, String observations, String recommandations,
                                  boolean etapeValidee) {
        Stage stage = trouverParId(id);
        stage.setObservations(observations);
        stage.setRecommandations(recommandations);
        stage.setEtapeValidee(etapeValidee);
        return stageRepository.save(stage);
    }

    public List<Reunion> trouverReunions() {
        return reunionRepository.findAll(Sort.by("date").descending());
    }

    public Reunion ajouterReunion(ReunionForm form) {
        Stage stage = trouverParId(form.getStageId());
        Reunion reunion = new Reunion(
                stage,
                form.getDate(),
                form.getCompteRendu(),
                form.getRecommandations()
        );
        return reunionRepository.save(reunion);
    }

    public Reunion ajouterReunion(ReunionDto dto) {
        Stage stage = trouverParId(dto.stageId());
        Reunion reunion = new Reunion(
                stage,
                dto.date(),
                dto.compteRendu(),
                dto.recommandations()
        );
        return reunionRepository.save(reunion);
    }

    public Reunion modifierReunion(Long id, ReunionDto dto) {
        Reunion reunion = reunionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Réunion introuvable."));
        reunion.setStage(trouverParId(dto.stageId()));
        reunion.setDate(dto.date());
        reunion.setCompteRendu(dto.compteRendu());
        reunion.setRecommandations(dto.recommandations());
        return reunionRepository.save(reunion);
    }

    public void supprimerReunion(Long id) {
        if (!reunionRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Réunion introuvable.");
        }
        reunionRepository.deleteById(id);
    }

    public long compterEtapesValidees() {
        return stageRepository.countByEtapeValideeTrue();
    }

    public void supprimer(Long id) {
        Stage stage = trouverParId(id);
        reunionRepository.deleteAll(reunionRepository.findAllByStageId(stage.getId()));
        stageRepository.deleteById(id);
    }
}
