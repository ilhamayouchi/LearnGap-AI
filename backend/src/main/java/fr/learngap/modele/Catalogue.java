package fr.learngap.modele;

import java.util.List;
import java.util.Map;

public record Catalogue(Map<String, Competence> competences, List<Cours> cours) {
    public record Competence(String titre, String rappel, List<String> prerequis) {}
    public record Question(String id, String competence, String enonce, List<String> options,
                           int bonneReponse, String explication) {}
    public record Lecon(String titre, String texte) {}
    public record Video(String youtubeId, String titre, String auteur) {}
    public record Cours(String id, String titre, String objectif, String matiere, String chapitre,
                        String niveau, Video video, List<Lecon> lecons, List<Question> questions) {}
}
