package com.exemple.gestionstages.stage;

import jakarta.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stages")
public class StageRestController {

    private final StageService stageService;

    public StageRestController(StageService stageService) {
        this.stageService = stageService;
    }

    @GetMapping
    public List<StageDto> listerStages() {
        return stageService.trouverTous().stream()
                .map(StageDto::depuis)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public StageDto trouverStage(@PathVariable Long id) {
        return StageDto.depuis(stageService.trouverParId(id));
    }

    @GetMapping("/etudiant/{etudiantId}")
    public StageDto trouverStageEtudiant(@PathVariable Long etudiantId) {
        return StageDto.depuis(stageService.trouverParEtudiant(etudiantId));
    }

    @GetMapping("/enseignant/{enseignantId}")
    public List<StageDto> trouverStagesEnseignant(@PathVariable Long enseignantId) {
        return stageService.trouverParEnseignant(enseignantId).stream()
                .map(StageDto::depuis)
                .collect(Collectors.toList());
    }

    @PostMapping
    public StageDto creerStage(@Valid @RequestBody StageDto stageDto) {
        return StageDto.depuis(stageService.creer(stageDto));
    }

    @PutMapping("/{id}")
    public StageDto modifierStage(@PathVariable Long id, @Valid @RequestBody StageDto stageDto) {
        return StageDto.depuis(stageService.modifier(id, stageDto));
    }

    @PatchMapping("/{id}/avancement")
    public StageDto declarerAvancement(@PathVariable Long id,
                                       @Valid @RequestBody AvancementDto avancementDto) {
        Stage stage = stageService.mettreAJourAvancement(
                id,
                avancementDto.avancement(),
                avancementDto.lienLivrable()
        );
        return StageDto.depuis(stage);
    }

    @PatchMapping("/{id}/validation")
    public StageDto validerEtape(@PathVariable Long id,
                                 @RequestParam boolean validee,
                                 @RequestParam(required = false) String observations,
                                 @RequestParam(required = false) String recommandations) {
        Stage stage = stageService.mettreAJourSuivi(
                id,
                observations == null ? "" : observations,
                recommandations == null ? "" : recommandations,
                validee
        );
        return StageDto.depuis(stage);
    }

    @DeleteMapping("/{id}")
    public void supprimerStage(@PathVariable Long id) {
        stageService.supprimer(id);
    }
}
