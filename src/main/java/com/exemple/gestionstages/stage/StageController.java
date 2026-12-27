package com.exemple.gestionstages.stage;

import jakarta.validation.Valid;
import java.util.List;
<<<<<<< HEAD
import org.springframework.security.core.Authentication;
=======
>>>>>>> origin/jawhar-partie-ssr
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class StageController {

    private final StageService stageService;
    private final ReferentielService referentielService;

    public StageController(StageService stageService, ReferentielService referentielService) {
        this.stageService = stageService;
        this.referentielService = referentielService;
    }

    @GetMapping("/")
<<<<<<< HEAD
    public String afficherStages(Model model, Authentication authentication) {
        chargerPage(model, authentication);
=======
    public String afficherStages(Model model) {
        chargerPage(model);
>>>>>>> origin/jawhar-partie-ssr
        return "stages";
    }

    @PostMapping("/stages")
    public String enregistrerStage(@Valid @ModelAttribute("nouveauStage") StageForm stage,
                                   BindingResult result, Model model) {
        if (result.hasErrors()) {
<<<<<<< HEAD
            chargerPage(model, null);
=======
            chargerPage(model);
>>>>>>> origin/jawhar-partie-ssr
            return "stages";
        }

        stageService.creer(stage);
        return "redirect:/";
    }

    @PostMapping("/stages/{id}/supprimer")
    public String supprimerStage(@PathVariable Long id) {
        stageService.supprimer(id);
        return "redirect:/";
    }

    @PostMapping("/stages/{id}/validation")
    public String enregistrerSuiviEnseignant(@PathVariable Long id,
                                             @RequestParam(defaultValue = "") String observations,
                                             @RequestParam(defaultValue = "") String recommandations,
                                             @RequestParam(defaultValue = "false") boolean etapeValidee) {
        stageService.mettreAJourSuivi(id, observations, recommandations, etapeValidee);
        return "redirect:/";
    }

    @PostMapping("/etudiants/{id}/avancement")
    public String enregistrerAvancementEtudiant(@PathVariable Long id,
                                                @RequestParam Integer avancement,
                                                @RequestParam(defaultValue = "") String lienLivrable) {
        stageService.declarerAvancement(id, avancement, lienLivrable);
        return "redirect:/";
    }

    @PostMapping("/reunions")
    public String ajouterReunion(@Valid @ModelAttribute("nouvelleReunion") ReunionForm reunion,
                                 BindingResult result, Model model) {
        if (result.hasErrors()) {
<<<<<<< HEAD
            chargerPage(model, null);
=======
            chargerPage(model);
>>>>>>> origin/jawhar-partie-ssr
            return "stages";
        }

        stageService.ajouterReunion(reunion);
        return "redirect:/";
    }

    @PostMapping("/reunions/{id}/supprimer")
    public String supprimerReunion(@PathVariable Long id) {
        stageService.supprimerReunion(id);
        return "redirect:/";
    }

    @PostMapping("/etudiants")
    public String ajouterEtudiant(@Valid @ModelAttribute("nouvelEtudiant") Etudiant etudiant,
                                  BindingResult result, Model model) {
        if (result.hasErrors()) {
<<<<<<< HEAD
            chargerPage(model, null);
=======
            chargerPage(model);
>>>>>>> origin/jawhar-partie-ssr
            return "stages";
        }

        referentielService.enregistrerEtudiant(etudiant);
        return "redirect:/";
    }

    @PostMapping("/enseignants")
    public String ajouterEnseignant(@Valid @ModelAttribute("nouvelEnseignant") Enseignant enseignant,
                                    BindingResult result, Model model) {
        if (result.hasErrors()) {
<<<<<<< HEAD
            chargerPage(model, null);
=======
            chargerPage(model);
>>>>>>> origin/jawhar-partie-ssr
            return "stages";
        }

        referentielService.enregistrerEnseignant(enseignant);
        return "redirect:/";
    }

    @PostMapping("/entreprises")
    public String ajouterEntreprise(@Valid @ModelAttribute("nouvelleEntreprise") Entreprise entreprise,
                                    BindingResult result, Model model) {
        if (result.hasErrors()) {
            chargerPage(model);
            return "stages";
        }

        referentielService.enregistrerEntreprise(entreprise);
        return "redirect:/";
    }

    private void chargerPage(Model model) {
<<<<<<< HEAD
        chargerPage(model, null);
    }

    private void chargerPage(Model model, Authentication authentication) {
        List<Stage> tousLesStages = stageService.trouverTous();
        List<Stage> stages = tousLesStages;
        if (authentication != null) {
            if (authentication.getAuthorities().stream()
                    .anyMatch(authority -> authority.getAuthority().equals("ROLE_TEACHER"))) {
                stages = tousLesStages.stream()
                        .filter(stage -> "Mme Trabelsi".equals(stage.getEncadrant().getNom()))
                        .toList();
            } else if (authentication.getAuthorities().stream()
                    .anyMatch(authority -> authority.getAuthority().equals("ROLE_STUDENT"))) {
                stages = tousLesStages.stream()
                        .filter(stage -> "Amine Ben Ali".equals(stage.getEtudiant().getNom()))
                        .toList();
            }
        }
        model.addAttribute("roleTeacher", authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_TEACHER")));
        model.addAttribute("roleStudent", authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_STUDENT")));
=======
        List<Stage> stages = stageService.trouverTous();
>>>>>>> origin/jawhar-partie-ssr
        model.addAttribute("stages", stages);
        model.addAttribute("etudiants", referentielService.trouverEtudiants());
        model.addAttribute("enseignants", referentielService.trouverEnseignants());
        model.addAttribute("entreprises", referentielService.trouverEntreprises());
<<<<<<< HEAD
        var stageIds = stages.stream().map(Stage::getId).toList();
        model.addAttribute("reunions", stageService.trouverReunions().stream()
                .filter(reunion -> stageIds.contains(reunion.getStage().getId()))
                .toList());
=======
        model.addAttribute("reunions", stageService.trouverReunions());
>>>>>>> origin/jawhar-partie-ssr
        model.addAttribute("nombreStages", stages.size());
        model.addAttribute("etapesValidees", stageService.compterEtapesValidees());
        model.addAttribute("avancementMoyen", stages.stream()
                .mapToInt(Stage::getAvancement)
                .average()
                .orElse(0));
        if (!model.containsAttribute("nouveauStage")) {
            model.addAttribute("nouveauStage", new StageForm());
        }
        if (!model.containsAttribute("nouvelEtudiant")) {
            model.addAttribute("nouvelEtudiant", new Etudiant());
        }
        if (!model.containsAttribute("nouvelEnseignant")) {
            model.addAttribute("nouvelEnseignant", new Enseignant());
        }
        if (!model.containsAttribute("nouvelleEntreprise")) {
            model.addAttribute("nouvelleEntreprise", new Entreprise());
        }
        if (!model.containsAttribute("nouvelleReunion")) {
            model.addAttribute("nouvelleReunion", new ReunionForm());
        }
    }
}
