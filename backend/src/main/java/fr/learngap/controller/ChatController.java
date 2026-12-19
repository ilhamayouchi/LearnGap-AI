package fr.learngap.controller;

import static fr.learngap.controller.SessionController.exigerCompte;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE;

import fr.learngap.service.InscriptionsService;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.sql.SQLException;
import java.text.Normalizer;
import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

@RestController
@RequestMapping("/api/chat")
class ChatController {
    record Question(String message) {}
    record Reponse(String reply, List<String> sources) {}

    private final InscriptionsService inscriptions;
    private final JsonMapper json;
    private final URI adresse;
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(1)).build();

    ChatController(InscriptionsService inscriptions, JsonMapper json,
                   @Value("${learngap.chat.url}") String adresse) {
        this.inscriptions = inscriptions;
        this.json = json;
        this.adresse = URI.create(adresse);
    }

    @PostMapping
    Reponse repondre(@RequestBody Question question, HttpServletRequest requete) throws SQLException {
        String email = exigerCompte(requete);
        String message = question.message() == null ? "" : question.message().strip();
        if (message.isEmpty() || message.length() > 2000) {
            throw new ResponseStatusException(BAD_REQUEST, "Écris une question de 1 à 2 000 caractères.");
        }
        String texte = Normalizer.normalize(message.toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        if (texte.contains("mes lacunes") || texte.contains("recommande-moi des cours")) {
            return analyserResultats(email);
        }
        if (texte.equals("genere un quiz")) {
            return new Reponse("Choisis une notion ou un cours. Pour un quiz noté, ouvre Tous les cours "
                    + "et sélectionne le quiz de fin de cours.", List.of());
        }
        try {
            var requetePython = HttpRequest.newBuilder(adresse)
                    .header("Content-Type", "application/json")
                    .timeout(Duration.ofSeconds(16))
                    .POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(Map.of("message", message))))
                    .build();
            var retour = client.send(requetePython, HttpResponse.BodyHandlers.ofString());
            if (retour.statusCode() == 200) {
                return json.readValue(retour.body(), Reponse.class);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (IOException | JacksonException e) {
            throw new ResponseStatusException(SERVICE_UNAVAILABLE, "Chatbot indisponible.");
        }
        throw new ResponseStatusException(SERVICE_UNAVAILABLE, "Chatbot indisponible.");
    }

    private Reponse analyserResultats(String email) throws SQLException {
        var resultats = inscriptions.resultats(email);
        if (resultats.isEmpty()) {
            return new Reponse("Passe un premier quiz pour que je puisse te proposer des notions à revoir.", List.of());
        }
        var lacunes = resultats.stream().flatMap(r -> r.maitrises().stream()
                        .filter(m -> m.pourcentage() < 75)
                        .map(m -> "• " + m.titre() + " — " + m.pourcentage() + " % (" + r.titre() + ")"))
                .distinct().limit(8).toList();
        if (lacunes.isEmpty()) {
            return new Reponse("Les notions de tes derniers quiz atteignent le seuil de maîtrise de 75 %. "
                    + "Retrouve les exercices de consolidation dans Mes résultats.", List.of());
        }
        return new Reponse("**Tes notions à revoir**\n" + String.join("\n", lacunes)
                + "\n\nOuvre Mes résultats pour consulter les parcours et les ressources recommandées.", List.of());
    }
}
