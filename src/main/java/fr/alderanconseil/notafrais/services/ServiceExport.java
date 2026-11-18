package fr.alderanconseil.notafrais.services;

import fr.alderanconseil.notafrais.bdd.BaseDonnees;
import fr.alderanconseil.notafrais.modeles.Note;
import fr.alderanconseil.notafrais.modeles.Statut;
import org.springframework.stereotype.Service;

import java.util.Locale;

/**
 * Génération de l'export CSV mensuel des notes de frais validées.
 */
@Service
public class ServiceExport {

    /** distance_km n'est renseignée que pour les indemnités kilométriques. */
    private static final String ENTETE = "id;date;employe;categorie;libelle;montant_ht;tva;ttc;distance_km";

    private final BaseDonnees bdd;

    public ServiceExport(BaseDonnees bdd) {
        this.bdd = bdd;
    }

    /**
     * Génère le CSV des notes validées d'un mois donné (séparateur point-virgule).
     */
    public String genererExportMensuel(int annee, int mois) {
        StringBuilder csv = new StringBuilder(ENTETE).append('\n');
        for (Note note : bdd.listerNotesDuMois(annee, mois)) {
            if (!Statut.VALIDEE.name().equals(note.statut())) {
                continue;
            }
            double ttc = ServiceTva.calculerTtc(note);
            double tva = Math.round((ttc - note.montantHt()) * 100) / 100.0;
            csv.append(note.id()).append(';')
                    .append(note.date()).append(';')
                    .append(note.employe()).append(';')
                    .append(note.categorie()).append(';')
                    .append(note.libelle()).append(';')
                    .append(String.format(Locale.ROOT, "%.2f", note.montantHt())).append(';')
                    .append(String.format(Locale.ROOT, "%.2f", tva)).append(';')
                    .append(String.format(Locale.ROOT, "%.2f", ttc)).append(';')
                    .append(note.estIndemniteKm() ? String.format(Locale.ROOT, "%.1f", note.distanceKm()) : "")
                    .append('\n');
        }
        return csv.toString();
    }
}
