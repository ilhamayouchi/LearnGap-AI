package fr.learngap.modele;

import java.util.List;

public record Diagnostic(String cours, String titre, int pourcentage, int bonnesReponses,
                         int totalQuestions, List<Maitrise> maitrises, List<Remediation> remediations) {
    public record Maitrise(String competence, String titre, int pourcentage) {}
    public record Prerequis(String competence, String titre, Integer pourcentage, String statut) {}
    public record Etape(String competence, String titre, String motif, String rappel) {}
    public record Remediation(Maitrise maitrise, List<String> corrections, List<Prerequis> prerequis,
                              List<Etape> parcours) {}
}
