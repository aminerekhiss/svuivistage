package com.exemple.gestionstages.stage;

import jakarta.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reunions")
public class ReunionRestController {

    private final StageService stageService;

    public ReunionRestController(StageService stageService) {
        this.stageService = stageService;
    }

    @GetMapping
    public List<ReunionDto> listerReunions() {
        return stageService.trouverReunions().stream()
                .map(ReunionDto::depuis)
                .collect(Collectors.toList());
    }

    @PostMapping
    public ReunionDto creerReunion(@Valid @RequestBody ReunionDto reunionDto) {
        Reunion reunion = stageService.ajouterReunion(reunionDto);
        return ReunionDto.depuis(reunion);
    }

    @PutMapping("/{id}")
    public ReunionDto modifierReunion(@PathVariable Long id, @Valid @RequestBody ReunionDto reunionDto) {
        return ReunionDto.depuis(stageService.modifierReunion(id, reunionDto));
    }

    @DeleteMapping("/{id}")
    public void supprimerReunion(@PathVariable Long id) {
        stageService.supprimerReunion(id);
    }
}
