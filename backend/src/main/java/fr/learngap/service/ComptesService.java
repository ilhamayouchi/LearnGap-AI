package fr.learngap.service;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.UNAUTHORIZED;

import fr.learngap.modele.Profil;
import fr.learngap.repository.ComptesRepository;
import fr.learngap.repository.ComptesRepository.Compte;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.util.Base64;
import java.util.Locale;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ComptesService {
    private static final SecureRandom RANDOM = new SecureRandom();
    private final ComptesRepository comptes;

    ComptesService(ComptesRepository comptes) {
        this.comptes = comptes;
    }

    public Profil inscrire(String nom, String email, String motDePasse) throws SQLException {
        email = normaliser(email);
        nom = nom == null ? "" : nom.strip();
        if (nom.isEmpty() || nom.length() > 80 || email.length() > 150
                || !email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")
                || motDePasse == null || motDePasse.length() < 8 || motDePasse.length() > 128) {
            throw new ResponseStatusException(BAD_REQUEST,
                    "Indique ton nom, un e-mail valide et un mot de passe de 8 à 128 caractères.");
        }

        byte[] sel = new byte[16];
        RANDOM.nextBytes(sel);
        Profil profil = new Profil(nom, email);
        Compte compte = new Compte(profil, encoder(sel), encoder(hacher(motDePasse, sel)));
        if (!comptes.ajouter(compte)) {
            throw new ResponseStatusException(CONFLICT,
                    "Cette adresse e-mail est déjà inscrite. Utilise le lien « Se connecter ».");
        }
        return profil;
    }

    public Profil connecter(String email, String motDePasse) throws SQLException {
        if (motDePasse == null || motDePasse.length() > 128) throw identifiantsInvalides();
        Compte compte = comptes.chercher(normaliser(email));
        if (compte == null || !MessageDigest.isEqual(decoder(compte.empreinte()),
                hacher(motDePasse, decoder(compte.sel())))) {
            throw identifiantsInvalides();
        }
        return compte.profil();
    }

    public Profil profil(String email) throws SQLException {
        Compte compte = comptes.chercher(email);
        return compte == null ? null : compte.profil();
    }

    private static ResponseStatusException identifiantsInvalides() {
        return new ResponseStatusException(UNAUTHORIZED, "E-mail ou mot de passe incorrect.");
    }

    private static String normaliser(String email) {
        return email == null ? "" : email.strip().toLowerCase(Locale.ROOT);
    }

    private static byte[] hacher(String motDePasse, byte[] sel) {
        var spec = new PBEKeySpec(motDePasse.toCharArray(), sel, 600_000, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        } finally {
            spec.clearPassword();
        }
    }

    private static String encoder(byte[] bytes) {
        return Base64.getEncoder().encodeToString(bytes);
    }

    private static byte[] decoder(String texte) {
        return Base64.getDecoder().decode(texte);
    }
}
