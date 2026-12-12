package ma.fpl.etudiantservice.event;

import ma.fpl.etudiantservice.entities.FiliereSnapshot;
import ma.fpl.etudiantservice.repository.FiliereSnapshotRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

// Jackson 3 : utilisé par Spring Boot 4
import tools.jackson.databind.json.JsonMapper;

@Component
public class FiliereEventConsumer {

    private static final Logger log =
            LoggerFactory.getLogger(FiliereEventConsumer.class);

    private final FiliereSnapshotRepository repository;
    private final JsonMapper json;

    public FiliereEventConsumer(
            FiliereSnapshotRepository repository,
            JsonMapper json
    ) {
        this.repository = repository;
        this.json = json;
    }

    // Écouter les événements du topic Kafka
    @KafkaListener(
            topics = "faculte.filieres.v1",
            groupId = "etudiant-filiere-projection"
    )
    @Transactional
    public void consume(String message) {

        // 1. Convertir le JSON reçu en objet FiliereEvent
        FiliereEvent event;

        try {
            event = json.readValue(message, FiliereEvent.class);
        } catch (Exception ex) {
            log.error("Impossible de lire l'événement Kafka : {}", message, ex);
            throw new IllegalArgumentException(
                    "Format JSON de FiliereEvent invalide", ex
            );
        }

        // 2. Vérifier l'identifiant de la filière
        if (event == null || event.id() == null) {
            throw new IllegalArgumentException(
                    "Identifiant de filière absent"
            );
        }

        if (event.type() == null || event.type().isBlank()) {
            throw new IllegalArgumentException(
                    "Type d'événement absent"
            );
        }

        // 3. Traiter l'événement selon son type
        switch (event.type()) {

            // Création ou mise à jour de la projection
            case "CREATED", "UPDATED" -> {

                // Rechercher la projection existante
                FiliereSnapshot snapshot = repository
                        .findById(event.id())
                        .orElseGet(FiliereSnapshot::new);

                // Copier les données reçues depuis Kafka
                snapshot.setId(event.id());
                snapshot.setCode(event.code());
                snapshot.setLibelle(event.libelle());
                snapshot.setActive(true);

                // Enregistrer dans la base locale Étudiant
                repository.save(snapshot);
            }

            // Désactiver la filière sans supprimer son historique
            case "DELETED" -> {

                repository.findById(event.id()).ifPresent(snapshot -> {

                    snapshot.setActive(false);

                    repository.save(snapshot);
                });
            }

            // Refuser les types d'événements inconnus
            default -> throw new IllegalArgumentException(
                    "Evenement inconnu : " + event.type()
            );
        }

        log.info(
                "Projection filiere actualisee : {} / {}",
                event.type(),
                event.id()
        );
    }
}
