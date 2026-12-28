package tn.issat.glossaire.consultation;

import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/evenements")
@CrossOrigin(origins = "http://localhost:3000")
public class EvenementsController {
    private final EvenementsQuery query;
    public EvenementsController(EvenementsQuery query) { this.query = query; }

    @GetMapping
    public List<VueEvenement> lister(@RequestParam(required = false) UUID termeId) {
        return query.lister(termeId);
    }
}
