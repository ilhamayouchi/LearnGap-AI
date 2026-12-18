package fr.learngap.repository;

import fr.learngap.modele.Diagnostic;
import fr.learngap.modele.Profil;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

@Component
class Base {
    record AncienCompte(Profil profil, String sel, String empreinte,
                        Map<String, Diagnostic> resultats) {}

    private final String url;

    Base(JsonMapper json, @Value("${learngap.base}") String emplacement,
         @Value("${learngap.comptes-anciens}") String ancienFichier)
            throws ClassNotFoundException, IOException, SQLException {
        Class.forName("org.sqlite.JDBC");
        Path fichier = Path.of(emplacement).toAbsolutePath().normalize();
        Files.createDirectories(fichier.getParent());
        url = "jdbc:sqlite:" + fichier;
        initialiser(json, Path.of(ancienFichier));
    }

    Connection ouvrir() throws SQLException {
        Connection connexion = DriverManager.getConnection(url);
        try (var sql = connexion.createStatement()) {
            sql.execute("PRAGMA foreign_keys = ON");
            sql.execute("PRAGMA busy_timeout = 5000");
            return connexion;
        } catch (SQLException e) {
            connexion.close();
            throw e;
        }
    }

    private void initialiser(JsonMapper json, Path ancienFichier) throws SQLException, IOException {
        try (var connexion = ouvrir(); var sql = connexion.createStatement()) {
            int version;
            try (var lignes = sql.executeQuery("PRAGMA user_version")) {
                lignes.next();
                version = lignes.getInt(1);
            }
            if (version == 2) return;
            if (version < 0 || version > 2) throw new SQLException("Version SQLite LearnGap inconnue : " + version);

            connexion.setAutoCommit(false);
            sql.executeUpdate("""
                CREATE TABLE IF NOT EXISTS comptes (
                    email TEXT PRIMARY KEY NOT NULL,
                    nom TEXT NOT NULL,
                    sel TEXT NOT NULL,
                    empreinte TEXT NOT NULL
                )
                """);
            CatalogueRepository.initialiser(connexion, json, CatalogueRepository.lireCatalogueInitial(json).cours());
            if (version == 1) {
                sql.executeUpdate("ALTER TABLE inscriptions RENAME TO inscriptions_v1");
            }
            sql.executeUpdate("""
                CREATE TABLE inscriptions (
                    email TEXT NOT NULL REFERENCES comptes(email),
                    cours_id TEXT NOT NULL REFERENCES cours(id),
                    inscrit_le TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    lecons_lues TEXT NOT NULL DEFAULT '[]',
                    resultat_quiz TEXT,
                    PRIMARY KEY (email, cours_id)
                )
                """);
            if (version == 1) {
                sql.executeUpdate("""
                    INSERT OR IGNORE INTO cours (id, titre, matiere, chapitre, niveau, archive)
                    SELECT cours_id, COALESCE(json_extract(resultat_quiz, '$.titre'), cours_id),
                           'Archives', 'Archives', '', 1
                    FROM inscriptions_v1
                    """);
                sql.executeUpdate("""
                    INSERT INTO inscriptions (email, cours_id, inscrit_le, lecons_lues, resultat_quiz)
                    SELECT email, cours_id, inscrit_le, lecons_lues, resultat_quiz FROM inscriptions_v1
                    """);
                sql.executeUpdate("DROP TABLE inscriptions_v1");
            } else if (Files.isRegularFile(ancienFichier)) {
                importer(connexion, json, ancienFichier);
            }
            sql.execute("PRAGMA user_version = 2");
            connexion.commit();
        }
    }

    private static void importer(Connection connexion, JsonMapper json, Path ancienFichier)
            throws IOException, SQLException {
        Map<String, AncienCompte> anciens = json.readValue(ancienFichier.toFile(), new TypeReference<>() {});
        try (var compte = connexion.prepareStatement("""
                    INSERT OR IGNORE INTO comptes (email, nom, sel, empreinte) VALUES (?, ?, ?, ?)
                """);
             var coursArchive = connexion.prepareStatement("""
                    INSERT OR IGNORE INTO cours (id, titre, matiere, chapitre, niveau, archive)
                    VALUES (?, ?, 'Archives', 'Archives', '', 1)
                """);
             var resultat = connexion.prepareStatement("""
                    INSERT OR IGNORE INTO inscriptions (email, cours_id, resultat_quiz) VALUES (?, ?, ?)
                """)) {
            for (var ancien : anciens.values()) {
                String email = ancien.profil().email();
                compte.setString(1, email);
                compte.setString(2, ancien.profil().nom());
                compte.setString(3, ancien.sel());
                compte.setString(4, ancien.empreinte());
                compte.executeUpdate();
                for (Diagnostic diagnostic : ancien.resultats().values()) {
                    coursArchive.setString(1, diagnostic.cours());
                    coursArchive.setString(2, diagnostic.titre());
                    coursArchive.executeUpdate();
                    resultat.setString(1, email);
                    resultat.setString(2, diagnostic.cours());
                    resultat.setString(3, json.writeValueAsString(diagnostic));
                    resultat.executeUpdate();
                }
            }
        }
    }
}
