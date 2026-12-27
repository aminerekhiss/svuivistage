package com.exemple.gestionstages.stage;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class StageForm {

    @NotNull(message = "Choisissez un étudiant.")
    private Long etudiantId;

    @NotNull(message = "Choisissez une entreprise.")
    private Long entrepriseId;

    @NotNull(message = "Choisissez un enseignant.")
    private Long encadrantId;

    @NotBlank(message = "Le sujet est obligatoire.")
    private String sujet;

    @NotNull(message = "L’avancement est obligatoire.")
    @Min(value = 0, message = "L’avancement minimum est 0 %.")
    @Max(value = 100, message = "L’avancement maximum est 100 %.")
    private Integer avancement;

    private String observations;
    private String recommandations;
    private String lienLivrable;

    public Long getEtudiantId() {
        return etudiantId;
    }

    public void setEtudiantId(Long etudiantId) {
        this.etudiantId = etudiantId;
    }

    public Long getEntrepriseId() {
        return entrepriseId;
    }

    public void setEntrepriseId(Long entrepriseId) {
        this.entrepriseId = entrepriseId;
    }

    public Long getEncadrantId() {
        return encadrantId;
    }

    public void setEncadrantId(Long encadrantId) {
        this.encadrantId = encadrantId;
    }

    public String getSujet() {
        return sujet;
    }

    public void setSujet(String sujet) {
        this.sujet = sujet;
    }

    public Integer getAvancement() {
        return avancement;
    }

    public void setAvancement(Integer avancement) {
        this.avancement = avancement;
    }

    public String getObservations() {
        return observations;
    }

    public void setObservations(String observations) {
        this.observations = observations;
    }

    public String getRecommandations() {
        return recommandations;
    }

    public void setRecommandations(String recommandations) {
        this.recommandations = recommandations;
    }

    public String getLienLivrable() {
        return lienLivrable;
    }

    public void setLienLivrable(String lienLivrable) {
        this.lienLivrable = lienLivrable;
    }
}
