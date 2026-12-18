package fr.learngap.modele;

import fr.learngap.modele.Diagnostic.Maitrise;
import fr.learngap.modele.Diagnostic.Remediation;
import java.util.List;

public record ResultatQuiz(String cours, String titre, int pourcentage, int bonnesReponses,
                           int totalQuestions, List<Maitrise> maitrises,
                           List<Remediation> remediations, List<EtapeConseillee> parcoursPropose,
                           boolean recommandationsDisponibles) {
    public record Lien(String titre, String description, String fournisseur, String langue, String lien) {}
    public record EtapeConseillee(String competence, String titre, String motif, String rappel, List<Lien> liens) {}
}
