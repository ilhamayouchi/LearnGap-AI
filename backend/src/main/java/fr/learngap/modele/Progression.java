package fr.learngap.modele;

import java.util.List;

public record Progression(String cours, String titre, String matiere, List<Integer> leconsLues,
                          int totalLecons, boolean quizTermine, Integer scoreQuiz, int pourcentage) {}
