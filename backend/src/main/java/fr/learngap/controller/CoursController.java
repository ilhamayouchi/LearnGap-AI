package fr.learngap.controller;

import fr.learngap.modele.Catalogue.Lecon;
import fr.learngap.modele.Catalogue.Video;
import fr.learngap.service.CatalogueService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cours")
class CoursController {
    record ResumeCours(String id, String titre, String objectif, String matiere, String chapitre,
                       String niveau, Video video, List<Lecon> lecons, int nombreQuestions) {}
    record QuestionPublique(String id, String enonce, List<String> options) {}

    private final CatalogueService catalogue;

    CoursController(CatalogueService catalogue) {
        this.catalogue = catalogue;
    }

    @GetMapping
    List<ResumeCours> cours() {
        return catalogue.cours().stream()
                .map(c -> new ResumeCours(c.id(), c.titre(), c.objectif(), c.matiere(), c.chapitre(),
                        c.niveau(), c.video(), c.lecons(), c.questions().size()))
                .toList();
    }

    @GetMapping("/{id}/quiz")
    List<QuestionPublique> quiz(@PathVariable String id) {
        return catalogue.exiger(id).questions().stream()
                .map(q -> new QuestionPublique(q.id(), q.enonce(), q.options()))
                .toList();
    }
}
