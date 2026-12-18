package fr.learngap.service;

import fr.learngap.modele.Catalogue.Cours;
import fr.learngap.modele.Diagnostic;
import fr.learngap.modele.Progression;
import fr.learngap.repository.InscriptionsRepository;
import fr.learngap.repository.InscriptionsRepository.Inscription;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class InscriptionsService {
    private final InscriptionsRepository inscriptions;
    private final CatalogueService catalogue;

    InscriptionsService(InscriptionsRepository inscriptions, CatalogueService catalogue) {
        this.inscriptions = inscriptions;
        this.catalogue = catalogue;
    }

    public Progression inscrire(String email, Cours cours) throws SQLException {
        inscriptions.inscrire(email, cours.id());
        return progression(email, cours);
    }

    public Progression progression(String email, Cours cours) throws SQLException {
        Inscription inscription = inscriptions.chercher(email, cours.id());
        return inscription == null ? null : calculer(cours, inscription);
    }

    public List<Progression> toutes(String email) throws SQLException {
        List<Progression> progressions = new ArrayList<>();
        for (Inscription inscription : inscriptions.toutes(email)) {
            Cours cours = catalogue.chercher(inscription.cours());
            if (cours != null) progressions.add(calculer(cours, inscription));
        }
        return progressions;
    }

    public Progression terminerLecon(String email, Cours cours, int numero) throws SQLException {
        if (numero < 0 || numero >= cours.lecons().size()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Leçon introuvable.");
        }
        verifierInscription(inscriptions.marquerLeconLue(email, cours.id(), numero));
        return progression(email, cours);
    }

    public void enregistrerResultat(String email, Diagnostic resultat) throws SQLException {
        verifierInscription(inscriptions.enregistrerResultat(email, resultat));
    }

    public List<Diagnostic> resultats(String email) throws SQLException {
        return inscriptions.toutes(email).stream().map(Inscription::resultat)
                .filter(Objects::nonNull).toList();
    }

    private static Progression calculer(Cours cours, Inscription inscription) {
        int total = cours.lecons().size();
        List<Integer> lues = inscription.leconsLues().stream()
                .filter(i -> i >= 0 && i < total).distinct().sorted().toList();
        Integer score = inscription.resultat() == null ? null : inscription.resultat().pourcentage();
        boolean quizTermine = score != null;
        int terminees = lues.size() + (quizTermine ? 1 : 0);
        int pourcentage = Math.round(100f * terminees / (total + 1));
        return new Progression(cours.id(), cours.titre(), cours.matiere(), lues, total,
                quizTermine, score, pourcentage);
    }

    private static void verifierInscription(boolean inscrite) {
        if (!inscrite) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Inscris-toi au cours pour suivre ta progression.");
        }
    }
}
