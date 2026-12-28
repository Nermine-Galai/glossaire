package tn.issat.glossaire.consultation;

import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/termes")
@CrossOrigin(origins = "http://localhost:3000")
public class HomonymesController {
    private final HomonymesQuery query;
    public HomonymesController(HomonymesQuery query) { this.query = query; }

    @GetMapping("/homonymes")
    public List<VueTerme> homonymes(@RequestParam String nom) { return query.parNom(nom); }
}
