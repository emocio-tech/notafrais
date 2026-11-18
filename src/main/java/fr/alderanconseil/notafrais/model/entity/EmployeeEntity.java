package fr.alderanconseil.notafrais.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Employé, tel que stocké dans la table {@code employes}.
 */
@Entity
@Table(name = "employes")
public class EmployeeEntity {

    @Id
    @Column(columnDefinition = "integer")
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private String prenom;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String telephone;

    @Column(nullable = false)
    private String iban;

    /** Puissance fiscale (CV) du véhicule personnel, {@code null} si aucun véhicule n'est déclaré. */
    @Column(name = "puissance_fiscale")
    private Integer puissanceFiscale;

    /** RH rattaché, qui valide les notes de l'employé ; {@code null} si aucun. */
    @Column(name = "rh_id", columnDefinition = "integer")
    private Long rhId;

    protected EmployeeEntity() {
    }

    public Long getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    /**
     * Nom complet de l'employé : prénom puis nom.
     */
    public String getNomComplet() {
        return prenom + " " + nom;
    }

    public Integer getPuissanceFiscale() {
        return puissanceFiscale;
    }

    public Long getRhId() {
        return rhId;
    }

    public void setRhId(Long rhId) {
        this.rhId = rhId;
    }
}
