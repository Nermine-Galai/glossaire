package tn.issat.glossaire.terme.infrastructure;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import tn.issat.glossaire.terme.domain.ContexteGateway;
import tn.issat.glossaire.terme.domain.ContexteId;

/** Anticorruption Layer : lit la table contexte du contrat, sans utiliser le code du module contexte. */
@Component
public class ContexteGatewayJdbc implements ContexteGateway {

    private JdbcTemplate jdbc;

    public ContexteGatewayJdbc(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public boolean existe(ContexteId contexteId) {
        Integer nombre = jdbc.queryForObject(
                "SELECT COUNT(*) FROM contexte WHERE id = ?",
                Integer.class,
                contexteId.valeur());
        return nombre != null && nombre > 0;
    }
}