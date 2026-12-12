package ma.fpl.etudiantservice.event;

import java.time.Instant;

// Contrat identique à celui du service Filière
public record FiliereEvent(
        String type,
        Long id,
        String code,
        String libelle,
        Instant occurredAt
) {
}
