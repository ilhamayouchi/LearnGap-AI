package fr.learngap.service;

import fr.learngap.modele.Catalogue;
import fr.learngap.modele.Catalogue.Competence;
import fr.learngap.modele.Catalogue.Cours;
import fr.learngap.repository.CatalogueRepository;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CatalogueService {
    private final Catalogue catalogue;
    private final Map<String, Cours> parId;

    CatalogueService(CatalogueRepository repository) throws IOException, SQLException {
        catalogue = repository.charger();
        parId = catalogue.cours().stream().collect(Collectors.toUnmodifiableMap(Cours::id, Function.identity()));
    }

    public List<Cours> cours() {
        return catalogue.cours();
    }

    public Cours chercher(String id) {
        return parId.get(id);
    }

    public Cours exiger(String id) {
        Cours cours = chercher(id);
        if (cours == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cours inconnu.");
        return cours;
    }

    public Competence competence(String cle) {
        return catalogue.competences().get(cle);
    }
}
