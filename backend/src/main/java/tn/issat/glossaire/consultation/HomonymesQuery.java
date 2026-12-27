package tn.issat.glossaire.consultation;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class HomonymesQuery {
    private final JdbcTemplate jdbc;

    public HomonymesQuery(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    private record Ligne(String id, String nom, String definition, String contexteId,
                         String statut, LocalDateTime creation, LocalDateTime modification) {}

    public List<VueTerme> parNom(String nom) {
        var lignes = jdbc.query("""
            SELECT id, nom, definition, contexte_id, statut, date_creation, date_modification
            FROM terme WHERE LOWER(nom) = LOWER(?) AND statut <> 'OBSOLETE'
            ORDER BY contexte_id
            """, (rs, n) -> new Ligne(rs.getString("id"), rs.getString("nom"),
                rs.getString("definition"), rs.getString("contexte_id"), rs.getString("statut"),
                rs.getTimestamp("date_creation").toLocalDateTime(),
                rs.getTimestamp("date_modification").toLocalDateTime()), nom);
        return lignes.stream().map(l -> new VueTerme(l.id(), l.nom(), l.definition(),
            textes("SELECT texte FROM terme_exemple WHERE terme_id = ? ORDER BY texte", l.id()),
            textes("SELECT texte FROM terme_synonyme WHERE terme_id = ? ORDER BY texte", l.id()),
            l.contexteId(), l.statut(), l.creation(), l.modification())).toList();
    }

    private List<String> textes(String sql, String id) {
        return jdbc.query(sql, (rs, n) -> rs.getString("texte"), java.util.UUID.fromString(id));
    }
}
