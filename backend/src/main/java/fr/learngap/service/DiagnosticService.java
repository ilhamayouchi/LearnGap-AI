package fr.learngap.service;

import static fr.learngap.modele.Catalogue.*;
import static fr.learngap.modele.Diagnostic.*;

import fr.learngap.modele.Diagnostic;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class DiagnosticService {
    private static final int SEUIL = 75;
    private final CatalogueService catalogue;

    DiagnosticService(CatalogueService catalogue) {
        this.catalogue = catalogue;
    }

    public Diagnostic depuisQuiz(Cours cours, Map<String, Integer> reponses) {
        if (reponses == null || reponses.size() != cours.questions().size()) {
            throw reponsesInvalides();
        }

        Map<String, Integer> total = new LinkedHashMap<>();
        Map<String, Integer> bonnes = new LinkedHashMap<>();
        Map<String, List<String>> corrections = new LinkedHashMap<>();
        for (Question question : cours.questions()) {
            Integer choix = reponses.get(question.id());
            if (choix == null || choix < 0 || choix >= question.options().size()) {
                throw reponsesInvalides();
            }
            String cle = question.competence();
            total.merge(cle, 1, Integer::sum);
            if (choix == question.bonneReponse()) {
                bonnes.merge(cle, 1, Integer::sum);
            } else {
                corrections.computeIfAbsent(cle, k -> new ArrayList<>()).add(question.explication());
            }
        }

        Map<String, Maitrise> scores = new LinkedHashMap<>();
        total.forEach((cle, n) -> scores.put(cle, new Maitrise(cle, competence(cle).titre(),
                pourcentage(bonnes.getOrDefault(cle, 0), n))));

        var remediations = scores.values().stream()
                .filter(score -> score.pourcentage() < SEUIL)
                .sorted(Comparator.comparingInt(Maitrise::pourcentage))
                .map(score -> construireParcours(score, scores, corrections.get(score.competence())))
                .toList();
        int bonnesReponses = bonnes.values().stream().mapToInt(Integer::intValue).sum();
        int nombreQuestions = cours.questions().size();
        return new Diagnostic(cours.id(), cours.titre(), pourcentage(bonnesReponses, nombreQuestions),
                bonnesReponses, nombreQuestions, List.copyOf(scores.values()), remediations);
    }

    private Remediation construireParcours(Maitrise score, Map<String, Maitrise> scores,
                                          List<String> corrections) {
        List<Etape> parcours = new ArrayList<>();
        List<Prerequis> prerequis = new ArrayList<>();
        for (String cle : competence(score.competence()).prerequis()) {
            Maitrise estimee = scores.get(cle);
            Integer pourcentage = estimee == null ? null : estimee.pourcentage();
            String statut = pourcentage == null ? "À vérifier" : pourcentage < SEUIL ? "À revoir" : "Acquis";
            prerequis.add(new Prerequis(cle, competence(cle).titre(), pourcentage, statut));
            if (!statut.equals("Acquis")) {
                parcours.add(etape(cle, pourcentage == null ? "Vérifie ce prérequis" : "Révise ce prérequis"));
            }
        }
        parcours.add(etape(score.competence(), "Retravaille cette notion"));
        return new Remediation(score, corrections, prerequis, parcours);
    }

    private Etape etape(String cle, String motif) {
        Competence notion = competence(cle);
        return new Etape(cle, notion.titre(), motif, notion.rappel());
    }

    private Competence competence(String cle) {
        return catalogue.competence(cle);
    }

    private static int pourcentage(int bonnes, int total) {
        return Math.round(100f * bonnes / total);
    }

    private ResponseStatusException reponsesInvalides() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Choisis une réponse valide pour chaque question.");
    }
}
