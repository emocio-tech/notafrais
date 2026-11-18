package fr.alderanconseil.notafrais.model.entity;

import fr.alderanconseil.notafrais.model.Expense;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Note de frais, telle que stockée dans la table {@code notes}.
 *
 * <p>La date reste une chaîne au format {@code yyyy-MM-dd}, comme en base, et le statut
 * le nom d'une valeur de {@link fr.alderanconseil.notafrais.model.ExpenseStatus}.
 * La colonne {@code employe_id} est exposée deux fois : en identifiant, pour enregistrer
 * une note sans charger l'employé, et en association, en lecture seule, pour le nom complet.
 */
@Entity
@Table(name = "notes")
public class ExpenseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(columnDefinition = "integer")
    private Long id;

    @Column(name = "employe_id", nullable = false, columnDefinition = "integer")
    private Long employeId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employe_id", insertable = false, updatable = false)
    private EmployeeEntity employe;

    @Column(name = "date_note", nullable = false)
    private String dateNote;

    @Column(nullable = false)
    private String categorie;

    @Column(nullable = false)
    private String libelle;

    @Column(name = "montant_ht", nullable = false, columnDefinition = "real")
    private double montantHt;

    @Column(nullable = false)
    private String statut;

    /** Distance d'un déplacement en voiture personnelle, {@code null} hors indemnité kilométrique. */
    @Column(name = "distance_km", columnDefinition = "real")
    private Double distanceKm;

    protected ExpenseEntity() {
    }

    public ExpenseEntity(long employeId, String dateNote, String categorie, String libelle,
                         double montantHt, String statut, Double distanceKm) {
        this.employeId = employeId;
        this.dateNote = dateNote;
        this.categorie = categorie;
        this.libelle = libelle;
        this.montantHt = montantHt;
        this.statut = statut;
        this.distanceKm = distanceKm;
    }

    /**
     * Convertit l'entité en modèle de lecture. L'employé doit avoir été chargé
     * avec la note (graphe d'entités des méthodes de {@code ExpenseRepository}).
     */
    public Expense toExpense() {
        return new Expense(id, employeId, employe.getNomComplet(), dateNote, categorie,
                libelle, montantHt, statut, distanceKm);
    }

    public Long getId() {
        return id;
    }

    public Long getEmployeId() {
        return employeId;
    }

    public String getDateNote() {
        return dateNote;
    }

    public String getStatut() {
        return statut;
    }

    public Double getDistanceKm() {
        return distanceKm;
    }
}
