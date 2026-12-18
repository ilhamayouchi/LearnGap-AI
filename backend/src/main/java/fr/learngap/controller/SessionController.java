package fr.learngap.controller;

import fr.learngap.modele.Profil;
import fr.learngap.service.ComptesService;
import jakarta.servlet.http.HttpServletRequest;
import java.sql.SQLException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/session")
class SessionController {
    private static final String IDENTITE = "email";
    record Identifiants(String nom, String email, String motDePasse) {}
    record ErreurSession(String message) {}

    private final ComptesService comptes;

    SessionController(ComptesService comptes) {
        this.comptes = comptes;
    }

    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<ErreurSession> erreurSession(ResponseStatusException erreur) {
        return ResponseEntity.status(erreur.getStatusCode())
                .body(new ErreurSession(erreur.getReason()));
    }

    @GetMapping
    ResponseEntity<Profil> session(HttpServletRequest requete) throws SQLException {
        var session = requete.getSession(false);
        if (session == null || session.getAttribute(IDENTITE) == null) {
            return ResponseEntity.noContent().build();
        }
        var profil = comptes.profil((String) session.getAttribute(IDENTITE));
        return profil == null ? ResponseEntity.noContent().build() : ResponseEntity.ok(profil);
    }

    @PostMapping("/inscription")
    @ResponseStatus(HttpStatus.CREATED)
    Profil inscrire(@RequestBody Identifiants formulaire, HttpServletRequest requete) throws SQLException {
        var profil = comptes.inscrire(formulaire.nom(), formulaire.email(), formulaire.motDePasse());
        return ouvrir(requete, profil);
    }

    @PostMapping("/connexion")
    Profil connecter(@RequestBody Identifiants formulaire, HttpServletRequest requete) throws SQLException {
        var profil = comptes.connecter(formulaire.email(), formulaire.motDePasse());
        return ouvrir(requete, profil);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void fermer(HttpServletRequest requete) {
        var session = requete.getSession(false);
        if (session != null) session.invalidate();
    }

    static String exigerCompte(HttpServletRequest requete) {
        var session = requete.getSession(false);
        if (session != null && session.getAttribute(IDENTITE) instanceof String email) return email;
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Connecte-toi pour accéder à ta progression.");
    }

    private Profil ouvrir(HttpServletRequest requete, Profil profil) {
        fermer(requete);
        requete.getSession().setAttribute(IDENTITE, profil.email());
        return profil;
    }
}
