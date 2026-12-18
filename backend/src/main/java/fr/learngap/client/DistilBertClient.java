package fr.learngap.client;

import fr.learngap.modele.ResultatQuiz.Lien;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

@Component
public class DistilBertClient {
    private record Requete(String matiere, List<String> competences) {}

    private final JsonMapper json;
    private final URI adresse;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(1)).build();

    DistilBertClient(JsonMapper json, @Value("${learngap.recommandations.url}") String adresse) {
        this.json = json;
        this.adresse = URI.create(adresse);
    }

    public Optional<Map<String, List<Lien>>> recommander(String matiere, List<String> competences) {
        if (competences.isEmpty()) {
            return Optional.of(Map.of());
        }
        try {
            String corps = json.writeValueAsString(new Requete(matiere, competences));
            var requete = HttpRequest.newBuilder(adresse)
                    .header("Content-Type", "application/json")
                    .timeout(Duration.ofSeconds(3))
                    .POST(HttpRequest.BodyPublishers.ofString(corps))
                    .build();
            var reponse = http.send(requete, HttpResponse.BodyHandlers.ofString());
            if (reponse.statusCode() == 200) {
                return Optional.of(json.readValue(reponse.body(), new TypeReference<>() {}));
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (IOException | JacksonException e) {
            return Optional.empty();
        }
        return Optional.empty();
    }
}
