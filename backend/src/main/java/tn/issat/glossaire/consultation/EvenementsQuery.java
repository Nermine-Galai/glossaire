package tn.issat.glossaire.consultation;

import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class EvenementsQuery {
    private final JdbcTemplate jdbc;
    public EvenementsQuery(JdbcTemplate jdbc) { this.jdbc = jdbc; }
    private final RowMapper<VueEvenement> mapper = (rs, n) -> new VueEvenement(
        rs.getString("id"), rs.getString("type"), rs.getString("terme_id"),
        rs.getTimestamp("date").toLocalDateTime());

    public List<VueEvenement> lister(UUID termeId) {
        String sql = "SELECT id, type, terme_id, date FROM evenement_domaine ";
        if (termeId == null) return jdbc.query(sql + "ORDER BY date DESC, id DESC", mapper);
        return jdbc.query(sql + "WHERE terme_id = ? ORDER BY date DESC, id DESC", mapper, termeId);
    }
}
