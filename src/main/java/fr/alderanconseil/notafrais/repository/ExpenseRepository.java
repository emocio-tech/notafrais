package fr.alderanconseil.notafrais.repository;

import fr.alderanconseil.notafrais.model.Expense;
import fr.alderanconseil.notafrais.model.ExpenseStatus;
import fr.alderanconseil.notafrais.model.entity.ExpenseEntity;
import fr.alderanconseil.notafrais.util.DateUtils;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Accès aux notes de frais (table {@code notes}).
 *
 * <p>Les requêtes renvoient des {@link ExpenseEntity} chargées avec leur employé ;
 * les méthodes par défaut les convertissent en {@link Expense}, le modèle de lecture
 * utilisé par les services, les controllers et les templates.
 */
public interface ExpenseRepository extends JpaRepository<ExpenseEntity, Long> {

    /** Nombre maximal de notes renvoyées par {@link #listerNotes}. */
    int LIMITE_LISTE = 200;

    /**
     * Recherche les notes selon des filtres optionnels ({@code null} : pas de filtre),
     * des plus récentes aux plus anciennes.
     *
     * @param prefixeMois motif {@code LIKE} sur la date, par exemple {@code 2026-03%}
     * @param tous        {@code true} pour ignorer {@code employeIds}
     * @param employeIds  auteurs autorisés quand {@code tous} vaut {@code false} (liste non vide)
     */
    @EntityGraph(attributePaths = "employe")
    @Query("""
            select n from ExpenseEntity n
            where (:employeId is null or n.employeId = :employeId)
              and (:prefixeMois is null or n.dateNote like :prefixeMois)
              and (:statut is null or n.statut = :statut)
              and (:tous = true or n.employeId in :employeIds)
            order by n.dateNote desc, n.id desc
            """)
    List<ExpenseEntity> rechercher(Long employeId, String prefixeMois, String statut,
                                   boolean tous, Collection<Long> employeIds, Limit limite);

    /**
     * Notes dont la date commence par le préfixe donné (un mois {@code yyyy-MM}), dans l'ordre chronologique.
     */
    @EntityGraph(attributePaths = "employe")
    List<ExpenseEntity> findByDateNoteStartingWithOrderByDateNoteAscIdAsc(String prefixeDate);

    /**
     * Notes d'un employé dont la date commence par le préfixe donné, dans l'ordre chronologique.
     */
    @EntityGraph(attributePaths = "employe")
    List<ExpenseEntity> findByEmployeIdAndDateNoteStartingWithOrderByDateNoteAscIdAsc(Long employeId, String prefixeDate);

    /**
     * Note par identifiant, chargée avec son employé.
     */
    @EntityGraph(attributePaths = "employe")
    Optional<ExpenseEntity> findWithEmployeById(Long id);

    /**
     * Nombre de notes à un statut donné.
     */
    long countByStatut(String statut);

    /**
     * Nombre de notes à un statut donné parmi celles des auteurs donnés.
     */
    long countByEmployeIdInAndStatut(Collection<Long> employeIds, String statut);

    /**
     * Modifie le statut d'une note (sans effet si elle n'existe pas).
     */
    @Transactional
    @Modifying(clearAutomatically = true)
    @Query("update ExpenseEntity n set n.statut = :statut where n.id = :noteId")
    void changerStatutNote(long noteId, String statut);

    /**
     * Liste les notes, avec filtres optionnels : identifiant d'employé, mois
     * (format yyyy-MM) et statut. Au plus {@value #LIMITE_LISTE} notes.
     */
    default List<Expense> listerNotes(Long employeId, String mois, String statut) {
        return listerNotes(employeId, mois, statut, null);
    }

    /**
     * Liste les notes comme {@link #listerNotes(Long, String, String)}, restreintes aux auteurs
     * visibles par l'utilisateur.
     *
     * @param auteursVisibles identifiants des employés dont les notes sont visibles,
     *                        ou {@code null} pour toutes les notes
     */
    default List<Expense> listerNotes(Long employeId, String mois, String statut, Collection<Long> auteursVisibles) {
        if (auteursVisibles != null && auteursVisibles.isEmpty()) {
            return List.of();
        }
        String prefixeMois = estVide(mois) ? null : mois + "%";
        boolean tous = auteursVisibles == null;
        return versModele(rechercher(employeId, prefixeMois, estVide(statut) ? null : statut,
                tous, tous ? List.of(-1L) : auteursVisibles, Limit.of(LIMITE_LISTE)));
    }

    /**
     * Récupère une note par son identifiant, si elle existe.
     */
    default Optional<Expense> recupererNote(long noteId) {
        return findWithEmployeById(noteId).map(ExpenseEntity::toExpense);
    }

    /**
     * Liste les notes d'un mois donné, tous statuts confondus.
     */
    default List<Expense> listerNotesDuMois(int annee, int mois) {
        return versModele(findByDateNoteStartingWithOrderByDateNoteAscIdAsc(DateUtils.moisIso(annee, mois)));
    }

    /**
     * Liste les notes d'un employé sur un mois donné, tous statuts confondus.
     */
    default List<Expense> listerNotesEmploye(long employeId, int annee, int mois) {
        return versModele(findByEmployeIdAndDateNoteStartingWithOrderByDateNoteAscIdAsc(
                employeId, DateUtils.moisIso(annee, mois)));
    }

    /**
     * Enregistre une nouvelle note au statut SOUMISE et renvoie son identifiant.
     *
     * @param distanceKm distance d'un déplacement en voiture personnelle, ou {@code null}
     */
    default long enregistrerNote(long employeId, String date, String categorie,
                                 String libelle, double montantHt, Double distanceKm) {
        return save(new ExpenseEntity(employeId, date, categorie, libelle, montantHt,
                ExpenseStatus.SOUMISE.name(), distanceKm)).getId();
    }

    private static List<Expense> versModele(List<ExpenseEntity> notes) {
        return notes.stream().map(ExpenseEntity::toExpense).toList();
    }

    private static boolean estVide(String valeur) {
        return valeur == null || valeur.isBlank();
    }
}
