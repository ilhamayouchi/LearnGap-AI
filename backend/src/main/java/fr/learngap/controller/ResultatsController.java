package fr.learngap.controller;

import static fr.learngap.controller.SessionController.exigerCompte;

import fr.learngap.modele.ResultatQuiz;
import fr.learngap.service.CatalogueService;
import fr.learngap.service.DiagnosticService;
import fr.learngap.service.InscriptionsService;
import fr.learngap.service.RecommandationsService;
import jakarta.servlet.http.HttpServletRequest;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
class ResultatsController {
    record Reponses(Map<String, Integer> reponses) {}

    private final CatalogueService catalogue;
    private final DiagnosticService diagnostic;
    private final InscriptionsService inscriptions;
    private final RecommandationsService recommandations;

    ResultatsController(CatalogueService catalogue, DiagnosticService diagnostic,
                        InscriptionsService inscriptions, RecommandationsService recommandations) {
        this.catalogue = catalogue;
        this.diagnostic = diagnostic;
        this.inscriptions = inscriptions;
        this.recommandations = recommandations;
    }

    @PostMapping("/cours/{id}/diagnostic")
    ResultatQuiz corriger(@PathVariable String id, @RequestBody Reponses corps,
                          HttpServletRequest requete) throws SQLException {
        String email = exigerCompte(requete);
        var cours = catalogue.exiger(id);
        var resultat = diagnostic.depuisQuiz(cours, corps.reponses());
        inscriptions.enregistrerResultat(email, resultat);
        return recommandations.proposer(resultat, cours.matiere());
    }

    @GetMapping("/resultats")
    List<ResultatQuiz> resultats(HttpServletRequest requete) throws SQLException {
        return inscriptions.resultats(exigerCompte(requete)).stream()
                .map(r -> {
                    var cours = catalogue.chercher(r.cours());
                    return recommandations.proposer(r, cours == null ? "" : cours.matiere());
                })
                .toList();
    }
}
