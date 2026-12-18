package fr.learngap.service;

import fr.learngap.client.DistilBertClient;
import fr.learngap.modele.Diagnostic;
import fr.learngap.modele.Diagnostic.Etape;
import fr.learngap.modele.Diagnostic.Maitrise;
import fr.learngap.modele.Diagnostic.Remediation;
import fr.learngap.modele.ResultatQuiz;
import fr.learngap.modele.ResultatQuiz.EtapeConseillee;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class RecommandationsService {
    private final CatalogueService catalogue;
    private final DistilBertClient client;

    RecommandationsService(CatalogueService catalogue, DistilBertClient client) {
        this.catalogue = catalogue;
        this.client = client;
    }

    public ResultatQuiz proposer(Diagnostic diagnostic, String matiere) {
        Map<String, Etape> etapes = new LinkedHashMap<>();
        for (Remediation lacune : diagnostic.remediations()) {
            for (Etape etape : lacune.parcours()) {
                etapes.putIfAbsent(etape.competence(), etape);
            }
        }
        if (etapes.isEmpty()) {
            for (Maitrise maitrise : diagnostic.maitrises()) {
                var notion = catalogue.competence(maitrise.competence());
                if (notion != null) {
                    etapes.put(maitrise.competence(), new Etape(maitrise.competence(),
                            maitrise.titre(), "Consolider cet acquis", notion.rappel()));
                }
            }
        }
        var recommandations = client.recommander(matiere, List.copyOf(etapes.keySet()));
        var liens = recommandations.orElseGet(Map::of);
        var parcours = etapes.values().stream()
                .map(e -> new EtapeConseillee(e.competence(), e.titre(), e.motif(), e.rappel(),
                        liens.getOrDefault(e.competence(), List.of())))
                .toList();
        return new ResultatQuiz(diagnostic.cours(), diagnostic.titre(), diagnostic.pourcentage(),
                diagnostic.bonnesReponses(), diagnostic.totalQuestions(), diagnostic.maitrises(),
                diagnostic.remediations(), parcours, recommandations.isPresent());
    }
}
