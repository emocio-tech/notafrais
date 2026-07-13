package fr.alderanconseil.notafrais.modeles;

import fr.alderanconseil.notafrais.utils.Dates;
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
import java.util.Optional;

/**
 * Accès aux données des notes de frais (SQLite via JdbcTemplate).
 */
@Repository
public class Notes {

    public record Note(long id, long employeId, String employe, String date, String categorie,
                       String libelle, double montantHt, String statut) {
    }

    private static final String SELECT = """
            SELECT n.id, n.employe_id, e.prenom || ' ' || e.nom AS employe,
                   n.date_note, n.categorie, n.libelle, n.montant_ht, n.statut
            FROM notes n JOIN employes e ON e.id = n.employe_id
            """;

    private static final RowMapper<Note> LIGNE = (rs, i) -> new Note(
            rs.getLong("id"), rs.getLong("employe_id"), rs.getString("employe"),
            rs.getString("date_note"), rs.getString("categorie"), rs.getString("libelle"),
            rs.getDouble("montant_ht"), rs.getString("statut"));

    private final JdbcTemplate jdbc;

    public Notes(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * Liste les notes, avec filtres optionnels : id employé, mois (format yyyy-MM), statut.
     */
    public List<Note> lister(Long employeId, String mois, String statut) {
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

    public Optional<Note> parId(long id) {
        return jdbc.query(SELECT + " WHERE n.id = ?", LIGNE, id).stream().findFirst();
    }

    /**
     * Notes d'un mois donné, tous statuts confondus.
     */
    public List<Note> notesDuMois(int annee, int mois) {
        return jdbc.query(SELECT + " WHERE n.date_note LIKE ? ORDER BY n.date_note, n.id",
                LIGNE, Dates.moisIso(annee, mois) + "%");
    }

    public List<Note> getNotesByEmploye(long employeId) {
        return jdbc.query(SELECT + " WHERE n.employe_id = ? ORDER BY n.date_note DESC", LIGNE, employeId);
    }

    // TODO gérer les devises (demande de Karim 2023)
    public long creer(long employeId, String date, String categorie, String libelle, double montantHt) {
        KeyHolder cles = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO notes (employe_id, date_note, categorie, libelle, montant_ht, statut) "
                            + "VALUES (?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, employeId);
            ps.setString(2, date);
            ps.setString(3, categorie);
            ps.setString(4, libelle);
            ps.setDouble(5, montantHt);
            ps.setString(6, Statut.SOUMISE.name());
            return ps;
        }, cles);
        return cles.getKey().longValue();
    }

    public void changerStatut(long id, String statut) {
        jdbc.update("UPDATE notes SET statut = ? WHERE id = ?", statut, id);
    }

    /**
     * Id et nom complet des employés, pour les formulaires.
     */
    public List<Map<String, Object>> employes() {
        return jdbc.queryForList("SELECT id, prenom || ' ' || nom AS libelle FROM employes ORDER BY libelle");
    }
}
