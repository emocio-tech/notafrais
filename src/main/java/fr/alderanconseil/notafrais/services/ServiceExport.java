package fr.alderanconseil.notafrais.services;

import fr.alderanconseil.notafrais.modeles.Notes;
import fr.alderanconseil.notafrais.modeles.Statut;
import org.springframework.stereotype.Service;

import java.util.Locale;

/**
 * Génération de l'export CSV mensuel des notes de frais validées.
 */
@Service
public class ServiceExport {

    private static final String ENTETE = "id;date;employe;categorie;libelle;montant_ht;tva;ttc";

    private final Notes notes;

    public ServiceExport(Notes notes) {
        this.notes = notes;
    }

    /**
     * Construit le CSV des notes validées d'un mois donné (séparateur point-virgule).
     */
    public String exportMensuel(int annee, int mois) {
        StringBuilder csv = new StringBuilder(ENTETE).append('\n');
        for (Notes.Note note : notes.notesDuMois(annee, mois)) {
            if (!Statut.VALIDEE.name().equals(note.statut())) {
                continue;
            }
            double ttc = ServiceTva.calculeTtc(note.montantHt(), note.categorie());
            double tva = Math.round((ttc - note.montantHt()) * 100) / 100.0;
            csv.append(note.id()).append(';')
                    .append(note.date()).append(';')
                    .append(note.employe()).append(';')
                    .append(note.categorie()).append(';')
                    .append(note.libelle()).append(';')
                    .append(String.format(Locale.ROOT, "%.2f", note.montantHt())).append(';')
                    .append(String.format(Locale.ROOT, "%.2f", tva)).append(';')
                    .append(String.format(Locale.ROOT, "%.2f", ttc)).append('\n');
        }
        return csv.toString();
    }
}
