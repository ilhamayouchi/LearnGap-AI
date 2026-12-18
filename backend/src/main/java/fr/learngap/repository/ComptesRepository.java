package fr.learngap.repository;

import fr.learngap.modele.Profil;
import java.sql.SQLException;
import org.springframework.stereotype.Repository;

@Repository
public class ComptesRepository {
    public record Compte(Profil profil, String sel, String empreinte) {}

    private final Base base;

    ComptesRepository(Base base) {
        this.base = base;
    }

    public boolean ajouter(Compte compte) throws SQLException {
        try (var connexion = base.ouvrir();
             var sql = connexion.prepareStatement("""
                     INSERT INTO comptes (email, nom, sel, empreinte) VALUES (?, ?, ?, ?)
                     ON CONFLICT(email) DO NOTHING
                     """)) {
            sql.setString(1, compte.profil().email());
            sql.setString(2, compte.profil().nom());
            sql.setString(3, compte.sel());
            sql.setString(4, compte.empreinte());
            return sql.executeUpdate() == 1;
        }
    }

    public Compte chercher(String email) throws SQLException {
        try (var connexion = base.ouvrir();
             var sql = connexion.prepareStatement("SELECT nom, sel, empreinte FROM comptes WHERE email = ?")) {
            sql.setString(1, email);
            try (var ligne = sql.executeQuery()) {
                if (!ligne.next()) return null;
                return new Compte(new Profil(ligne.getString("nom"), email), ligne.getString("sel"),
                        ligne.getString("empreinte"));
            }
        }
    }
}
