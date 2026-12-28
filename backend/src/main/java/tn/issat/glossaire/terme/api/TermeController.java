package tn.issat.glossaire.terme.api;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import tn.issat.glossaire.terme.application.TermeService;
import tn.issat.glossaire.terme.domain.DomaineException;
import tn.issat.glossaire.terme.domain.Terme;

/** Les adresses web du module terme (contrat, Partie 1, section 7.1). */
@RestController
@RequestMapping("/api/termes")
public class TermeController {

    private TermeService service;

    public TermeController(TermeService service) {
        this.service = service;
    }

    // GET /api/termes?contexteId=&statut=&q=   -> liste des termes (filtres facultatifs)
    @GetMapping
    public List<TermeResponse> lister(@RequestParam(required = false) String contexteId,
                                      @RequestParam(required = false) String statut,
                                      @RequestParam(required = false) String q) {
        List<Terme> termes = service.listerTermes(contexteId, statut, q);

        List<TermeResponse> reponses = new ArrayList<>();
        for (Terme terme : termes) {
            reponses.add(TermeResponse.depuis(terme));
        }
        return reponses;
    }

    // GET /api/termes/{id}   -> un terme
    @GetMapping("/{id}")
    public TermeResponse trouver(@PathVariable String id) {
        Terme terme = service.trouverTerme(lireId(id));
        return TermeResponse.depuis(terme);
    }

    // POST /api/termes   -> creer un terme (statut PROPOSE), reponse 201
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TermeResponse proposer(@RequestBody TermeRequest requete) {
        Terme terme = service.proposerTerme(
                requete.nom(),
                requete.definition(),
                requete.contexteId(),
                requete.exemples(),
                requete.synonymes());
        return TermeResponse.depuis(terme);
    }

    // PUT /api/termes/{id}   -> modifier definition, exemples, synonymes
    @PutMapping("/{id}")
    public TermeResponse modifier(@PathVariable String id, @RequestBody TermeRequest requete) {
        Terme terme = service.modifierTerme(
                lireId(id),
                requete.definition(),
                requete.exemples(),
                requete.synonymes());
        return TermeResponse.depuis(terme);
    }

    // POST /api/termes/{id}/valider   -> PROPOSE devient VALIDE
    @PostMapping("/{id}/valider")
    public TermeResponse valider(@PathVariable String id) {
        Terme terme = service.validerTerme(lireId(id));
        return TermeResponse.depuis(terme);
    }

    // POST /api/termes/{id}/obsolete   -> PROPOSE ou VALIDE devient OBSOLETE
    @PostMapping("/{id}/obsolete")
    public TermeResponse rendreObsolete(@PathVariable String id) {
        Terme terme = service.rendreObsolete(lireId(id));
        return TermeResponse.depuis(terme);
    }

    // DELETE /api/termes/{id}   -> supprimer (seulement si PROPOSE), reponse 204
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable String id) {
        service.supprimerTerme(lireId(id));
    }

    // ----- Gestion des erreurs -----

    // Chaque fois qu'une DomaineException sort d'une methode ci-dessus, Spring appelle cette methode.
    // Elle fabrique le JSON d'erreur du contrat : { "code": "...", "message": "..." }
    @ExceptionHandler(DomaineException.class)
    public ResponseEntity<Map<String, String>> gererErreur(DomaineException erreur) {
        String code = erreur.getCode();

        Map<String, String> corps = new LinkedHashMap<>();
        corps.put("code", code);
        corps.put("message", messagePour(code));

        return ResponseEntity.status(statutPour(code)).body(corps);
    }

    // 400 = donnee invalide, 404 = introuvable, 409 = action interdite dans l'etat actuel
    private HttpStatus statutPour(String code) {
        if (code.equals("NOM_INVALIDE") || code.equals("DEFINITION_INVALIDE")
                || code.equals("EXEMPLE_INVALIDE") || code.equals("SYNONYME_INVALIDE")) {
            return HttpStatus.BAD_REQUEST;
        }
        if (code.equals("TERME_INTROUVABLE") || code.equals("CONTEXTE_INTROUVABLE")) {
            return HttpStatus.NOT_FOUND;
        }
        return HttpStatus.CONFLICT;
    }

    private String messagePour(String code) {
        switch (code) {
            case "NOM_INVALIDE":
                return "Le nom doit contenir 2 a 50 caracteres : lettres, espaces, tirets ou apostrophes.";
            case "DEFINITION_INVALIDE":
                return "La definition doit contenir 10 a 500 caracteres.";
            case "EXEMPLE_INVALIDE":
                return "Un exemple ne peut pas depasser 300 caracteres.";
            case "SYNONYME_INVALIDE":
                return "Un synonyme ne peut pas depasser 50 caracteres.";
            case "TERME_DEJA_EXISTANT":
                return "Ce terme existe deja dans ce contexte.";
            case "TRANSITION_INTERDITE":
                return "Seul un terme propose peut etre valide.";
            case "EXEMPLE_REQUIS":
                return "Un terme doit avoir au moins un exemple pour etre valide.";
            case "TERME_OBSOLETE":
                return "Un terme obsolete ne peut plus etre modifie ni changer de statut.";
            case "SUPPRESSION_INTERDITE":
                return "Seul un terme propose peut etre supprime.";
            case "TERME_INTROUVABLE":
                return "Ce terme est introuvable.";
            case "CONTEXTE_INTROUVABLE":
                return "Ce contexte est introuvable.";
            default:
                return "Une erreur est survenue.";
        }
    }

    // Transforme le texte de l'adresse en UUID. Si ce n'est pas un UUID, le terme n'existe pas.
    private UUID lireId(String texte) {
        try {
            return UUID.fromString(texte);
        } catch (IllegalArgumentException e) {
            throw new DomaineException("TERME_INTROUVABLE");
        }
    }
}