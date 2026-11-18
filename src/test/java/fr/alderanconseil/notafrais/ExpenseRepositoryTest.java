package fr.alderanconseil.notafrais;

import fr.alderanconseil.notafrais.model.Expense;
import fr.alderanconseil.notafrais.model.ExpenseStatus;
import fr.alderanconseil.notafrais.model.entity.ExpenseEntity;
import fr.alderanconseil.notafrais.repository.ExpenseRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Requêtes de {@link ExpenseRepository} sur les données de démonstration (migration V2).
 */
class ExpenseRepositoryTest extends BaseRepositoryTest {

    @Autowired
    private ExpenseRepository repository;

    private static List<Long> ids(List<Expense> notes) {
        return notes.stream().map(Expense::id).toList();
    }

    @Test
    void listerNotes_filtresCombines() {
        // Préparation : en mars, Camille Lemoine (employé 1) a deux notes validées,
        // le TGV du 02/03 (note 1) et le dîner du 10/03 (note 6)
        long employeId = 1;

        // Action
        List<Expense> notes = repository.listerNotes(employeId, "2026-03", ExpenseStatus.VALIDEE.name());

        // Vérification : de la plus récente à la plus ancienne
        assertEquals(List.of(6L, 1L), ids(notes));
    }

    @Test
    void listerNotes_triParDateDecroissante() {
        // Préparation : en avril, la date ne suit pas l'id (note 17 le 08/04, note 18 le 02/04)
        String mois = "2026-04";

        // Action
        List<Expense> notes = repository.listerNotes(null, mois, null);

        // Vérification : 16 notes, du 28/04 (note 31) au 01/04 (note 16)
        assertEquals(16, notes.size());
        assertEquals(List.of(31L, 30L, 29L), ids(notes.subList(0, 3)));
        assertEquals(List.of(18L, 16L), ids(notes.subList(14, 16)));
    }

    @Test
    void listerNotes_filtresVidesIgnores() {
        // Préparation : un filtre vide ou blanc vaut absence de filtre ; 45 notes en démonstration
        String moisVide = "";
        String statutBlanc = "  ";

        // Action
        List<Expense> notes = repository.listerNotes(null, moisVide, statutBlanc);

        // Vérification
        assertEquals(45, notes.size());
    }

    @Test
    void listerNotes_limiteDeuxCents() {
        // Préparation : 45 notes en démonstration + 160 ajoutées = 205
        for (int i = 0; i < 160; i++) {
            repository.save(new ExpenseEntity(1, "2026-06-01", "Divers", "Note de volume " + i,
                    10.0, ExpenseStatus.SOUMISE.name(), null));
        }
        ecrireEtOublier();

        // Action
        List<Expense> notes = repository.listerNotes(null, null, null);

        // Vérification
        assertEquals(205, repository.count());
        assertEquals(ExpenseRepository.LIMITE_LISTE, notes.size());
    }

    @Test
    void listerNotesDuMois_ordreChronologique() {
        // Préparation : notes d'avril par date croissante : 16 (01/04), 18 (02/04),
        // 19 (06/04), 20 (07/04), 17 (08/04)
        int annee = 2026;
        int mois = 4;

        // Action
        List<Expense> notes = repository.listerNotesDuMois(annee, mois);

        // Vérification
        assertEquals(16, notes.size());
        assertEquals(List.of(16L, 18L, 19L, 20L, 17L), ids(notes.subList(0, 5)));
    }

    @Test
    void listerNotesEmploye_seulementLEmployeEtLeMois() {
        // Préparation : en mars, Camille Lemoine (employé 1) a les notes 1 (02/03) et 6 (10/03)
        long employeId = 1;

        // Action
        List<Expense> notes = repository.listerNotesEmploye(employeId, 2026, 3);

        // Vérification
        assertEquals(List.of(1L, 6L), ids(notes));
        assertTrue(notes.stream().allMatch(note -> "Camille Lemoine".equals(note.employe())));
    }

    @Test
    void recupererNote_nomCompletEtDistance() {
        // Préparation : la note 15 est l'indemnité kilométrique d'Adam Faure, 52,40 € pour 78,8 km
        long noteId = 15;

        // Action
        Expense note = repository.recupererNote(noteId).orElseThrow();

        // Vérification
        assertEquals("Adam Faure", note.employe());
        assertEquals(7, note.employeId());
        assertEquals("2026-03-26", note.date());
        assertEquals(52.40, note.montantHt(), 0.001);
        assertEquals(78.8, note.distanceKm(), 0.001);
        assertEquals(ExpenseStatus.VALIDEE.name(), note.statut());
    }

    @Test
    void recupererNote_noteInconnue() {
        // Préparation
        long idInconnu = 9999;

        // Action
        Optional<Expense> note = repository.recupererNote(idInconnu);

        // Vérification
        assertTrue(note.isEmpty());
    }

    @Test
    void enregistrerNote_statutSoumiseSansDistance() {
        // Préparation
        long employeId = 3;
        double montantHt = 42.00;

        // Action
        long id = repository.enregistrerNote(employeId, "2026-05-29", "Transport",
                "Taxi aeroport retour", montantHt, null);
        ecrireEtOublier();

        // Vérification
        Expense note = repository.recupererNote(id).orElseThrow();
        assertTrue(id > 45, "l'id est attribué après ceux des données de démonstration");
        assertEquals("Nathan Girard", note.employe());
        assertEquals(montantHt, note.montantHt(), 0.001);
        assertEquals(ExpenseStatus.SOUMISE.name(), note.statut());
        assertNull(note.distanceKm());
    }

    @Test
    void enregistrerNote_avecDistance() {
        // Préparation : déplacement de 100 km de Camille Lemoine (5 CV) : 0,636 € x 100 km = 63,60 €
        double distanceKm = 100;

        // Action
        long id = repository.enregistrerNote(1, "2026-05-15", "Transport",
                "Visite client Massy en voiture", 63.60, distanceKm);
        ecrireEtOublier();

        // Vérification
        Expense note = repository.recupererNote(id).orElseThrow();
        assertEquals(distanceKm, note.distanceKm(), 0.001);
        assertTrue(note.estIndemniteKm());
    }

    @Test
    void changerStatutNote_noteSoumise() {
        // Préparation : la note 2 est au statut SOUMISE
        long noteId = 2;

        // Action
        repository.changerStatutNote(noteId, ExpenseStatus.VALIDEE.name());

        // Vérification
        assertEquals(ExpenseStatus.VALIDEE.name(), repository.recupererNote(noteId).orElseThrow().statut());
    }

    @Test
    void countByStatut_notesRefusees() {
        // Préparation : notes refusées en démonstration : 5, 12, 21, 28, 37 et 44
        String statut = ExpenseStatus.REFUSEE.name();

        // Action
        long nombre = repository.countByStatut(statut);

        // Vérification
        assertEquals(6, nombre);
    }

    @Test
    void listerNotes_auteursVisibles() {
        // Préparation : notes de Camille Lemoine (1) et de Nathan Girard (3) en mars : 1, 3, 6 et 11
        List<Long> auteurs = List.of(1L, 3L);

        // Action
        List<Expense> notes = repository.listerNotes(null, "2026-03", null, auteurs);

        // Vérification
        assertEquals(List.of(1L, 3L, 6L, 11L), ids(notes).stream().sorted().toList());
    }

    @Test
    void listerNotes_aucunAuteurVisible() {
        // Action et vérification : un compte sans fiche employé ne voit rien
        assertTrue(repository.listerNotes(null, null, null, List.of()).isEmpty());
    }

    @Test
    void countByEmployeIdInAndStatut_notesAValider() {
        // Préparation : notes SOUMISE de l'équipe de Léa Fontaine (2, 6 et 8) : 2, 7, 29, 39 et 45
        List<Long> equipe = List.of(2L, 6L, 8L);

        // Action
        long nombre = repository.countByEmployeIdInAndStatut(equipe, ExpenseStatus.SOUMISE.name());

        // Vérification
        assertEquals(5, nombre);
    }
}
