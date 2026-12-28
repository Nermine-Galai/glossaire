package tn.issat.glossaire.contexte.api;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import tn.issat.glossaire.contexte.api.dto.ErreurContexteResponse;
import tn.issat.glossaire.contexte.domain.ContexteException;

/** Transforme ContexteException en JSON d'erreur { code, message } avec le bon statut HTTP. */
@RestControllerAdvice(basePackages = "tn.issat.glossaire.contexte")
public class GestionnaireErreursContexte {

    private static final Map<String, String> MESSAGES = Map.of(
            "CODE_CONTEXTE_INVALIDE", "Le code du contexte doit contenir 2 a 30 lettres minuscules ou tirets.",
            "CONTEXTE_INVALIDE", "Le nom du contexte doit contenir 2 a 100 caracteres et le type de sous-domaine est obligatoire.",
            "CONTEXTE_DEJA_EXISTANT", "Un contexte avec ce code existe deja.",
            "CONTEXTE_INTROUVABLE", "Ce contexte est introuvable.");

    @ExceptionHandler(ContexteException.class)
    public ResponseEntity<ErreurContexteResponse> gerer(ContexteException erreur) {
        HttpStatus statut = switch (erreur.code()) {
            case "CODE_CONTEXTE_INVALIDE", "CONTEXTE_INVALIDE" -> HttpStatus.BAD_REQUEST;
            case "CONTEXTE_INTROUVABLE" -> HttpStatus.NOT_FOUND;
            default -> HttpStatus.CONFLICT;
        };
        String message = MESSAGES.getOrDefault(erreur.code(), "Une erreur est survenue.");
        return ResponseEntity.status(statut).body(new ErreurContexteResponse(erreur.code(), message));
    }
}
