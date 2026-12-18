package fr.learngap.controller;

import static fr.learngap.controller.SessionController.exigerCompte;

import fr.learngap.modele.Progression;
import fr.learngap.service.CatalogueService;
import fr.learngap.service.InscriptionsService;
import jakarta.servlet.http.HttpServletRequest;
import java.sql.SQLException;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inscriptions")
class InscriptionsController {
    private final CatalogueService catalogue;
    private final InscriptionsService inscriptions;

    InscriptionsController(CatalogueService catalogue, InscriptionsService inscriptions) {
        this.catalogue = catalogue;
        this.inscriptions = inscriptions;
    }

    @GetMapping
    List<Progression> inscriptions(HttpServletRequest requete) throws SQLException {
        return inscriptions.toutes(exigerCompte(requete));
    }

    @GetMapping("/{id}")
    ResponseEntity<Progression> progression(@PathVariable String id, HttpServletRequest requete)
            throws SQLException {
        var progression = inscriptions.progression(exigerCompte(requete), catalogue.exiger(id));
        return progression == null ? ResponseEntity.noContent().build() : ResponseEntity.ok(progression);
    }

    @PostMapping("/{id}")
    Progression inscrire(@PathVariable String id, HttpServletRequest requete) throws SQLException {
        return inscriptions.inscrire(exigerCompte(requete), catalogue.exiger(id));
    }

    @PutMapping("/{id}/lecons/{numero}")
    Progression terminerLecon(@PathVariable String id, @PathVariable int numero,
                              HttpServletRequest requete) throws SQLException {
        return inscriptions.terminerLecon(exigerCompte(requete), catalogue.exiger(id), numero);
    }
}
