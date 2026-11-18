package fr.alderanconseil.notafrais.model.entity;

import fr.alderanconseil.notafrais.model.Role;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Compte de connexion, tel que stocké dans la table {@code comptes}.
 */
@Entity
@Table(name = "comptes")
public class AccountEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(columnDefinition = "integer")
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    /** Mot de passe haché, préfixé par l'algorithme ({@code {bcrypt}...}). */
    @Column(name = "mot_de_passe", nullable = false)
    private String motDePasse;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    /** Fiche employé liée, {@code null} pour un compte sans fiche (invité, administrateur). */
    @Column(name = "employe_id", unique = true, columnDefinition = "integer")
    private Long employeId;

    protected AccountEntity() {
    }

    public AccountEntity(String email, String motDePasse, Role role, Long employeId) {
        this.email = email;
        this.motDePasse = motDePasse;
        this.role = role;
        this.employeId = employeId;
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public Long getEmployeId() {
        return employeId;
    }

    public void setEmployeId(Long employeId) {
        this.employeId = employeId;
    }
}
