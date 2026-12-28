package tn.issat.glossaire.contexte.api;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import tn.issat.glossaire.contexte.application.ContexteService;
import tn.issat.glossaire.contexte.domain.Contexte;
import tn.issat.glossaire.contexte.domain.ContexteException;

/** Les adresses web du module contexte (contrat, Partie 1, section 7.1). */
@RestController
@RequestMapping("/api/contextes")
public class ContexteController {

    private ContexteService service;

    public ContexteController(ContexteService service) {
        this.service = service;
    }

    // GET /api/contextes   -> liste des contextes
    @GetMapping
    public List<ContexteDto> lister() {
        List<ContexteDto> reponses = new ArrayList<>();
        for (Contexte contexte : service.lister()) {
            reponses.add(ContexteDto.depuis(contexte));
        }
        return reponses;
    }

    // GET /api/contextes/{id}   -> un contexte
    @GetMapping("/{id}")
    public ContexteDto trouver(@PathVariable String id) {
        Contexte contexte = service.trouver(id);
        return ContexteDto.depuis(contexte);
    }

    // POST /api/contextes   -> creer un contexte, reponse 201
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContexteDto creer(@RequestBody ContexteDto requete) {
        Contexte contexte = service.creer(
                requete.id(),
                requete.nom(),
                requete.description(),
                requete.typeSousDomaine());
        return ContexteDto.depuis(contexte);
    }

    // ----- Gestion des erreurs -----

    // Chaque fois qu'une ContexteException sort d'une methode ci-dessus, Spring appelle cette methode.
    // Elle fabrique le JSON d'erreur du contrat : { "code": "...", "message": "..." }
    @ExceptionHandler(ContexteException.class)
    public ResponseEntity<Map<String, String>> gererErreur(ContexteException erreur) {
        String code = erreur.getCode();

        Map<String, String> corps = new LinkedHashMap<>();
        corps.put("code", code);
        corps.put("message", messagePour(code));

        return ResponseEntity.status(statutPour(code)).body(corps);
    }

    // 400 = donnee invalide, 404 = introuvable, 409 = le code existe deja
    private HttpStatus statutPour(String code) {
        if (code.equals("CODE_CONTEXTE_INVALIDE") || code.equals("CONTEXTE_INVALIDE")) {
            return HttpStatus.BAD_REQUEST;
        }
        if (code.equals("CONTEXTE_INTROUVABLE")) {
            return HttpStatus.NOT_FOUND;
        }
        return HttpStatus.CONFLICT;
    }

    private String messagePour(String code) {
        switch (code) {
            case "CODE_CONTEXTE_INVALIDE":
                return "Le code du contexte doit contenir 2 a 30 lettres minuscules ou tirets.";
            case "CONTEXTE_INVALIDE":
                return "Le nom du contexte doit contenir 2 a 100 caracteres et le type de sous-domaine est obligatoire.";
            case "CONTEXTE_DEJA_EXISTANT":
                return "Un contexte avec ce code existe deja.";
            case "CONTEXTE_INTROUVABLE":
                return "Ce contexte est introuvable.";
            default:
                return "Une erreur est survenue.";
        }
    }
}
