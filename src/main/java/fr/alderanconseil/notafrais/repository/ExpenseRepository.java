package fr.alderanconseil.notafrais.repository;

import fr.alderanconseil.notafrais.model.Expense;
import fr.alderanconseil.notafrais.model.ExpenseStatus;
import fr.alderanconseil.notafrais.util.DateUtils;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Centralise tous les accès à la base SQLite via JdbcTemplate.
 */
@Repository
public class ExpenseRepository {

    private static final String SELECT = """
            SELECT n.id, n.employe_id, e.prenom || ' ' || e.nom AS employe,
                   n.date_note, n.categorie, n.libelle, n.montant_ht, n.statut, n.distance_km
            FROM notes n JOIN employes e ON e.id = n.employe_id
            """;

    private static final RowMapper<Expense> LIGNE = (rs, i) -> {
        double distance = rs.getDouble("distance_km");
        Double distanceKm = rs.wasNull() ? null : distance;
        return new Expense(
                rs.getLong("id"), rs.getLong("employe_id"), rs.getString("employe"),
                rs.getString("date_note"), rs.getString("categorie"), rs.getString("libelle"),
                rs.getDouble("montant_ht"), rs.getString("statut"), distanceKm);
    };

    private final JdbcTemplate jdbc;

    public ExpenseRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * Indique si le schéma a déjà été créé (présence de la table des employés).
     */
    public boolean baseInitialisee() {
        Integer tables = jdbc.queryForObject(
                "SELECT count(*) FROM sqlite_master WHERE type = 'table' AND name = 'employes'",
                Integer.class);
        return tables != null && tables > 0;
    }

    /**
     * Ajoute à une base existante les colonnes apparues après sa création :
     * puissance fiscale des employés et distance des notes (indemnités kilométriques).
     */
    public void migrerSchema() {
        if (!colonneExiste("employes", "puissance_fiscale")) {
            jdbc.execute("ALTER TABLE employes ADD COLUMN puissance_fiscale INTEGER");
        }
        if (!colonneExiste("notes", "distance_km")) {
            jdbc.execute("ALTER TABLE notes ADD COLUMN distance_km REAL");
        }
    }

    private boolean colonneExiste(String table, String colonne) {
        Integer nombre = jdbc.queryForObject(
                "SELECT count(*) FROM pragma_table_info(?) WHERE name = ?", Integer.class, table, colonne);
        return nombre != null && nombre > 0;
    }

    /**
     * Exécute une instruction SQL de création ou de peuplement du schéma.
     */
    public void executerInstruction(String sql) {
        jdbc.execute(sql);
    }

    /**
     * Liste les notes, avec filtres optionnels : identifiant d'employé, mois
     * (format yyyy-MM) et statut.
     */
    public List<Expense> listerNotes(Long employeId, String mois, String statut) {
        StringBuilder sql = new StringBuilder(SELECT + " WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (employeId != null) {
            sql.append(" AND n.employe_id = ?");
            params.add(employeId);
        }
        if (mois != null && !mois.isBlank()) {
            sql.append(" AND n.date_note LIKE ?");
            params.add(mois + "%");
        }
        if (statut != null && !statut.isBlank()) {
            sql.append(" AND n.statut = ?");
            params.add(statut);
        }
        sql.append(" ORDER BY n.date_note DESC, n.id DESC LIMIT 200");
        return jdbc.query(sql.toString(), LIGNE, params.toArray());
    }

    /**
     * Récupère une note par son identifiant, si elle existe.
     */
    public Optional<Expense> recupererNote(long noteId) {
        return jdbc.query(SELECT + " WHERE n.id = ?", LIGNE, noteId).stream().findFirst();
    }

    /**
     * Liste les notes d'un mois donné, tous statuts confondus.
     */
    public List<Expense> listerNotesDuMois(int annee, int mois) {
        return jdbc.query(SELECT + " WHERE n.date_note LIKE ? ORDER BY n.date_note, n.id",
                LIGNE, DateUtils.moisIso(annee, mois) + "%");
    }

    /**
     * Liste les notes d'un employé sur un mois donné, tous statuts confondus.
     */
    public List<Expense> listerNotesEmploye(long employeId, int annee, int mois) {
        return jdbc.query(
                SELECT + " WHERE n.employe_id = ? AND n.date_note LIKE ? ORDER BY n.date_note, n.id",
                LIGNE, employeId, DateUtils.moisIso(annee, mois) + "%");
    }

    /**
     * Indique si un employé existe pour l'identifiant donné.
     */
    public boolean employeExiste(long employeId) {
        Integer nombre = jdbc.queryForObject(
                "SELECT count(*) FROM employes WHERE id = ?", Integer.class, employeId);
        return nombre != null && nombre > 0;
    }

    /**
     * Récupère la puissance fiscale (CV) du véhicule d'un employé, si elle est renseignée.
     */
    public Optional<Integer> recupererPuissanceFiscale(long employeId) {
        return jdbc.query("SELECT puissance_fiscale FROM employes WHERE id = ?",
                        (rs, i) -> {
                            int puissance = rs.getInt("puissance_fiscale");
                            return rs.wasNull() ? null : puissance;
                        }, employeId)
                .stream().filter(Objects::nonNull).findFirst();
    }

    /**
     * Enregistre une nouvelle note au statut SOUMISE et renvoie son identifiant.
     *
     * @param distanceKm distance d'un déplacement en voiture personnelle, ou {@code null}
     */
    public long enregistrerNote(long employeId, String date, String categorie,
                                String libelle, double montantHt, Double distanceKm) {
        KeyHolder cles = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO notes (employe_id, date_note, categorie, libelle, montant_ht, statut, distance_km) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, employeId);
            ps.setString(2, date);
            ps.setString(3, categorie);
            ps.setString(4, libelle);
            ps.setDouble(5, montantHt);
            ps.setString(6, ExpenseStatus.SOUMISE.name());
            ps.setObject(7, distanceKm);
            return ps;
        }, cles);
        return cles.getKey().longValue();
    }

    /**
     * Modifie le statut d'une note.
     */
    public void changerStatutNote(long noteId, String statut) {
        jdbc.update("UPDATE notes SET statut = ? WHERE id = ?", statut, noteId);
    }

    /**
     * Liste l'identifiant, le nom complet et la puissance fiscale (CV, éventuellement
     * nulle) des employés, pour les formulaires.
     */
    public List<Map<String, Object>> listerEmployes() {
        return jdbc.queryForList(
                "SELECT id, prenom || ' ' || nom AS libelle, puissance_fiscale FROM employes ORDER BY libelle");
    }
}
