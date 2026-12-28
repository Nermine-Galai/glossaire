package tn.issat.glossaire.contexte.api;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import tn.issat.glossaire.contexte.api.dto.ContexteResponse;
import tn.issat.glossaire.contexte.api.dto.CreerContexteRequest;
import tn.issat.glossaire.contexte.application.ContexteService;

@RestController
@RequestMapping("/api/contextes")
public class ContexteController {

    private final ContexteService service;

    public ContexteController(ContexteService service) {
        this.service = service;
    }

    @GetMapping
    public List<ContexteResponse> lister() {
        return service.lister().stream().map(ContexteResponse::depuis).toList();
    }

    @GetMapping("/{id}")
    public ContexteResponse trouver(@PathVariable String id) {
        return ContexteResponse.depuis(service.trouver(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContexteResponse creer(@RequestBody CreerContexteRequest requete) {
        return ContexteResponse.depuis(service.creer(requete.id(), requete.nom(),
                requete.description(), requete.typeSousDomaine()));
    }
}
