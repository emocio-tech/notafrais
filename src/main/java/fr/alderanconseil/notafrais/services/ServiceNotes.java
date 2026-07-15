package fr.alderanconseil.notafrais.services;

import fr.alderanconseil.notafrais.bdd.BaseDonnees;
import fr.alderanconseil.notafrais.erreurs.CategorieInvalide;
import fr.alderanconseil.notafrais.erreurs.NoteIntrouvable;
import fr.alderanconseil.notafrais.erreurs.PlafondDepasse;
import fr.alderanconseil.notafrais.modeles.Note;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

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
     * Récupère une note par son identifiant.
     *
     * @throws NoteIntrouvable si aucune note ne porte cet identifiant
     */
    public Note recupererNote(long noteId) {
        return bdd.recupererNote(noteId)
                .orElseThrow(() -> new NoteIntrouvable("Note " + noteId + " introuvable."));
    }

    /**
     * Enregistre une nouvelle note au statut SOUMISE et renvoie son identifiant.
     *
     * @throws CategorieInvalide si la catégorie n'est pas reconnue
     * @throws PlafondDepasse si une note de repas dépasse le plafond autorisé
     */
    public long enregistrerNote(long employeId, String date, String categorie,
                                String libelle, double montantHt) {
        if (!ServiceTva.estCategorieConnue(categorie)) {
            throw new CategorieInvalide("Catégorie inconnue : " + categorie + ".");
        }
        if (depassePlafondRepas(categorie, montantHt)) {
            throw new PlafondDepasse(String.format(java.util.Locale.FRENCH,
                    "Le montant dépasse le plafond repas (%.2f €).", plafondRepas));
        }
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
