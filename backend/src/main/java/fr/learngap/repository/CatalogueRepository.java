package fr.learngap.repository;

import static fr.learngap.modele.Catalogue.*;

import fr.learngap.modele.Catalogue;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Repository;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

@Repository
public class CatalogueRepository {
    private final Base base;
    private final JsonMapper json;

    CatalogueRepository(Base base, JsonMapper json) {
        this.base = base;
        this.json = json;
    }

    public Catalogue charger() throws IOException, SQLException {
        var initial = lireCatalogueInitial(json);
        try (var connexion = base.ouvrir()) {
            return new Catalogue(initial.competences(), lire(connexion, json));
        }
    }

    static Catalogue lireCatalogueInitial(JsonMapper json) throws IOException {
        try (var fichier = new ClassPathResource("data/catalogue.json").getInputStream()) {
            return json.readValue(fichier, Catalogue.class);
        }
    }

    static void initialiser(Connection connexion, JsonMapper json, List<Cours> catalogue) throws SQLException {
        try (var sql = connexion.createStatement()) {
            sql.executeUpdate("""
                    CREATE TABLE cours (
                        id TEXT PRIMARY KEY NOT NULL,
                        titre TEXT NOT NULL,
                        objectif TEXT NOT NULL DEFAULT '',
                        matiere TEXT NOT NULL,
                        chapitre TEXT NOT NULL,
                        niveau TEXT NOT NULL,
                        video_id TEXT,
                        video_titre TEXT,
                        video_auteur TEXT,
                        position INTEGER NOT NULL DEFAULT 0,
                        archive INTEGER NOT NULL DEFAULT 0 CHECK (archive IN (0, 1))
                    )
                    """);
            sql.executeUpdate("""
                    CREATE TABLE lecons (
                        cours_id TEXT NOT NULL REFERENCES cours(id),
                        position INTEGER NOT NULL CHECK (position >= 0),
                        titre TEXT NOT NULL,
                        texte TEXT NOT NULL,
                        PRIMARY KEY (cours_id, position)
                    )
                    """);
            sql.executeUpdate("""
                    CREATE TABLE questions (
                        cours_id TEXT NOT NULL REFERENCES cours(id),
                        id TEXT NOT NULL,
                        position INTEGER NOT NULL CHECK (position >= 0),
                        competence TEXT NOT NULL,
                        enonce TEXT NOT NULL,
                        options TEXT NOT NULL CHECK (json_valid(options) AND json_type(options) = 'array'),
                        bonne_reponse INTEGER NOT NULL CHECK (bonne_reponse >= 0 AND bonne_reponse < json_array_length(options)),
                        explication TEXT NOT NULL,
                        PRIMARY KEY (cours_id, id),
                        UNIQUE (cours_id, position)
                    )
                    """);
        }

        try (var cours = connexion.prepareStatement("""
                    INSERT INTO cours (id, titre, objectif, matiere, chapitre, niveau,
                                       video_id, video_titre, video_auteur, position)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """);
             var lecon = connexion.prepareStatement("""
                    INSERT INTO lecons (cours_id, position, titre, texte) VALUES (?, ?, ?, ?)
                """);
             var question = connexion.prepareStatement("""
                    INSERT INTO questions (cours_id, id, position, competence, enonce, options,
                                           bonne_reponse, explication)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """)) {
            for (int i = 0; i < catalogue.size(); i++) {
                Cours module = catalogue.get(i);
                Video video = module.video();
                cours.setString(1, module.id());
                cours.setString(2, module.titre());
                cours.setString(3, module.objectif());
                cours.setString(4, module.matiere());
                cours.setString(5, module.chapitre());
                cours.setString(6, module.niveau());
                cours.setString(7, video == null ? null : video.youtubeId());
                cours.setString(8, video == null ? null : video.titre());
                cours.setString(9, video == null ? null : video.auteur());
                cours.setInt(10, i);
                cours.executeUpdate();

                for (int j = 0; j < module.lecons().size(); j++) {
                    Lecon contenu = module.lecons().get(j);
                    lecon.setString(1, module.id());
                    lecon.setInt(2, j);
                    lecon.setString(3, contenu.titre());
                    lecon.setString(4, contenu.texte());
                    lecon.addBatch();
                }
                for (int j = 0; j < module.questions().size(); j++) {
                    Question contenu = module.questions().get(j);
                    question.setString(1, module.id());
                    question.setString(2, contenu.id());
                    question.setInt(3, j);
                    question.setString(4, contenu.competence());
                    question.setString(5, contenu.enonce());
                    question.setString(6, json.writeValueAsString(contenu.options()));
                    question.setInt(7, contenu.bonneReponse());
                    question.setString(8, contenu.explication());
                    question.addBatch();
                }
            }
            lecon.executeBatch();
            question.executeBatch();
        }
    }

    private static List<Cours> lire(Connection connexion, JsonMapper json) throws SQLException {
        Map<String, List<Lecon>> lecons = lireLecons(connexion);
        Map<String, List<Question>> questions = lireQuestions(connexion, json);
        List<Cours> cours = new ArrayList<>();
        try (var sql = connexion.createStatement();
             var lignes = sql.executeQuery("SELECT * FROM cours WHERE archive = 0 ORDER BY position, id")) {
            while (lignes.next()) {
                String id = lignes.getString("id");
                String videoId = lignes.getString("video_id");
                Video video = videoId == null ? null
                        : new Video(videoId, lignes.getString("video_titre"), lignes.getString("video_auteur"));
                cours.add(new Cours(id, lignes.getString("titre"), lignes.getString("objectif"),
                        lignes.getString("matiere"), lignes.getString("chapitre"), lignes.getString("niveau"),
                        video, List.copyOf(lecons.getOrDefault(id, List.of())),
                        List.copyOf(questions.getOrDefault(id, List.of()))));
            }
        }
        return List.copyOf(cours);
    }

    private static Map<String, List<Lecon>> lireLecons(Connection connexion) throws SQLException {
        Map<String, List<Lecon>> lecons = new HashMap<>();
        try (var sql = connexion.createStatement();
             var lignes = sql.executeQuery("SELECT cours_id, titre, texte FROM lecons ORDER BY cours_id, position")) {
            while (lignes.next()) {
                lecons.computeIfAbsent(lignes.getString("cours_id"), id -> new ArrayList<>())
                        .add(new Lecon(lignes.getString("titre"), lignes.getString("texte")));
            }
        }
        return lecons;
    }

    private static Map<String, List<Question>> lireQuestions(Connection connexion, JsonMapper json)
            throws SQLException {
        Map<String, List<Question>> questions = new HashMap<>();
        try (var sql = connexion.createStatement();
             var lignes = sql.executeQuery("SELECT * FROM questions ORDER BY cours_id, position")) {
            while (lignes.next()) {
                List<String> options = json.readValue(lignes.getString("options"), new TypeReference<>() {});
                questions.computeIfAbsent(lignes.getString("cours_id"), id -> new ArrayList<>())
                        .add(new Question(lignes.getString("id"), lignes.getString("competence"),
                                lignes.getString("enonce"), options, lignes.getInt("bonne_reponse"),
                                lignes.getString("explication")));
            }
        }
        return questions;
    }
}
