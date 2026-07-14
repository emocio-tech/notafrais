package fr.alderanconseil.notafrais.services;

import fr.alderanconseil.notafrais.bdd.BaseDonnees;
import fr.alderanconseil.notafrais.modeles.Note;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Logique métier des notes de frais : consultation, création et suivi du statut.
 */
@Service
public class ServiceNotes {

    private final BaseDonnees bdd;

    @Value("${notafrais.plafond-repas-eur}")
    private double plafondRepas;

    public ServiceNotes(BaseDonnees bdd) {
        this.bdd = bdd;
    }

    /**
     * Liste les notes selon les filtres optionnels employé, mois et statut.
     */
    public List<Note> listerNotes(Long employeId, String mois, String statut) {
        return bdd.listerNotes(employeId, mois, statut);
    }

    /**
     * Récupère une note par son identifiant, si elle existe.
     */
    public Optional<Note> recupererNote(long noteId) {
        return bdd.recupererNote(noteId);
    }

    /**
     * Enregistre une nouvelle note au statut SOUMISE et renvoie son identifiant.
     */
    public long enregistrerNote(long employeId, String date, String categorie,
                                String libelle, double montantHt) {
        return bdd.enregistrerNote(employeId, date, categorie, libelle, montantHt);
    }

    /**
     * Modifie le statut d'une note.
     */
    public void changerStatutNote(long noteId, String statut) {
        bdd.changerStatutNote(noteId, statut);
    }

    /**
     * Liste les employés (identifiant et nom complet) pour les formulaires.
     */
    public List<Map<String, Object>> listerEmployes() {
        return bdd.listerEmployes();
    }

    /**
     * Indique si une note de restaurant dépasse le plafond de remboursement des repas.
     */
    public boolean depassePlafondRepas(String categorie, double montantHt) {
        return "Restaurant".equals(categorie)
                && ServiceTva.calculerTtc(montantHt, categorie) > plafondRepas;
    }

    /**
     * Récupère le plafond de remboursement des frais de repas (en euros).
     */
    public double recupererPlafondRepas() {
        return plafondRepas;
    }
}
