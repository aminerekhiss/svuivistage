package com.exemple.gestionstages.stage;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
public class Stage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "L’étudiant est obligatoire.")
    @ManyToOne(optional = false)
    @JoinColumn(name = "etudiant_id")
    private Etudiant etudiant;

    @NotNull(message = "L’entreprise est obligatoire.")
    @ManyToOne(optional = false)
    @JoinColumn(name = "entreprise_id")
    private Entreprise entreprise;

    @NotNull(message = "L’enseignant encadrant est obligatoire.")
    @ManyToOne(optional = false)
    @JoinColumn(name = "enseignant_id")
    private Enseignant encadrant;

    @NotBlank(message = "Le sujet du stage est obligatoire.")
    private String sujet;

    @NotNull(message = "L’avancement est obligatoire.")
    @Min(value = 0, message = "L’avancement minimum est 0 %.")
    @Max(value = 100, message = "L’avancement maximum est 100 %.")
    private Integer avancement;

    private String observations;
    private String recommandations;
    private String lienLivrable;
    private boolean etapeValidee;

    protected Stage() {
    }

    public Stage(Etudiant etudiant, Entreprise entreprise, Enseignant encadrant,
                 String sujet, Integer avancement, String observations, String lienLivrable) {
        this.etudiant = etudiant;
        this.entreprise = entreprise;
        this.encadrant = encadrant;
        this.sujet = sujet;
        this.avancement = avancement;
        this.observations = observations;
        this.lienLivrable = lienLivrable;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Etudiant getEtudiant() {
        return etudiant;
    }

    public void setEtudiant(Etudiant etudiant) {
        this.etudiant = etudiant;
    }

    public Entreprise getEntreprise() {
        return entreprise;
    }

    public void setEntreprise(Entreprise entreprise) {
        this.entreprise = entreprise;
    }

    public Enseignant getEncadrant() {
        return encadrant;
    }

    public void setEncadrant(Enseignant encadrant) {
        this.encadrant = encadrant;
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

    public boolean isEtapeValidee() {
        return etapeValidee;
    }

    public void setEtapeValidee(boolean etapeValidee) {
        this.etapeValidee = etapeValidee;
    }
}
