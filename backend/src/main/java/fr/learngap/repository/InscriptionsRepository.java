package fr.learngap.repository;

import fr.learngap.modele.Diagnostic;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Repository;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

@Repository
public class InscriptionsRepository {
    public record Inscription(String cours, List<Integer> leconsLues, Diagnostic resultat) {}

    private final Base base;
    private final JsonMapper json;

    InscriptionsRepository(Base base, JsonMapper json) {
        this.base = base;
        this.json = json;
    }

    public void inscrire(String email, String cours) throws SQLException {
        try (var connexion = base.ouvrir();
             var sql = connexion.prepareStatement("""
                     INSERT INTO inscriptions (email, cours_id) VALUES (?, ?)
                     ON CONFLICT(email, cours_id) DO NOTHING
                     """)) {
            sql.setString(1, email);
            sql.setString(2, cours);
            sql.executeUpdate();
        }
    }

    public Inscription chercher(String email, String cours) throws SQLException {
        try (var connexion = base.ouvrir();
             var sql = connexion.prepareStatement("""
                     SELECT cours_id, lecons_lues, resultat_quiz FROM inscriptions
                     WHERE email = ? AND cours_id = ?
                     """)) {
            sql.setString(1, email);
            sql.setString(2, cours);
            try (var ligne = sql.executeQuery()) {
                return ligne.next() ? lire(ligne) : null;
            }
        }
    }

    public List<Inscription> toutes(String email) throws SQLException {
        List<Inscription> inscriptions = new ArrayList<>();
        try (var connexion = base.ouvrir();
             var sql = connexion.prepareStatement("""
                     SELECT cours_id, lecons_lues, resultat_quiz FROM inscriptions
                     WHERE email = ? ORDER BY inscrit_le DESC, cours_id
                     """)) {
            sql.setString(1, email);
            try (var lignes = sql.executeQuery()) {
                while (lignes.next()) inscriptions.add(lire(lignes));
            }
        }
        return inscriptions;
    }

    public boolean marquerLeconLue(String email, String cours, int numero) throws SQLException {
        try (var connexion = base.ouvrir();
             var sql = connexion.prepareStatement("""
                     UPDATE inscriptions SET lecons_lues = CASE
                         WHEN EXISTS (SELECT 1 FROM json_each(lecons_lues) WHERE value = ?)
                         THEN lecons_lues ELSE json_insert(lecons_lues, '$[#]', ?) END
                     WHERE email = ? AND cours_id = ?
                     """)) {
            sql.setInt(1, numero);
            sql.setInt(2, numero);
            sql.setString(3, email);
            sql.setString(4, cours);
            return sql.executeUpdate() == 1;
        }
    }

    public boolean enregistrerResultat(String email, Diagnostic resultat) throws SQLException {
        try (var connexion = base.ouvrir();
             var sql = connexion.prepareStatement("""
                     UPDATE inscriptions SET resultat_quiz = ? WHERE email = ? AND cours_id = ?
                     """)) {
            sql.setString(1, json.writeValueAsString(resultat));
            sql.setString(2, email);
            sql.setString(3, resultat.cours());
            return sql.executeUpdate() == 1;
        }
    }

    private Inscription lire(ResultSet ligne) throws SQLException {
        List<Integer> lues = json.readValue(ligne.getString("lecons_lues"), new TypeReference<>() {});
        String resultat = ligne.getString("resultat_quiz");
        return new Inscription(ligne.getString("cours_id"), lues,
                resultat == null ? null : json.readValue(resultat, Diagnostic.class));
    }
}
