package com.fpl.filiereservice2.service;

import com.fpl.filiereservice2.dto.RequestFiliereDto;
import com.fpl.filiereservice2.dto.ResponseFiliereDto;
import com.fpl.filiereservice2.entity.Filiere;
import com.fpl.filiereservice2.event.FiliereEvent;
import com.fpl.filiereservice2.mappers.FiliereMapper;
import com.fpl.filiereservice2.repository.FiliereRepository;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@Service
public class FiliereService {

    private final FiliereRepository filiereRepository;
    private final FiliereMapper filiereMapper;
    private final ApplicationEventPublisher events;

    public FiliereService(
            FiliereRepository filiereRepository,
            FiliereMapper filiereMapper,
            ApplicationEventPublisher events
    ) {
        this.filiereRepository = filiereRepository;
        this.filiereMapper = filiereMapper;
        this.events = events;
    }

    // Récupérer toutes les filières
    @Transactional(readOnly = true)
    public List<ResponseFiliereDto> all() {

        return filiereRepository.findAll()
                .stream()
                .map(filiereMapper::toDto)
                .toList();
    }

    // Rechercher une filière par ID
    @Transactional(readOnly = true)
    public ResponseFiliereDto byId(Long id) {

        Filiere filiere = find(id);

        return filiereMapper.toDto(filiere);
    }

    // Créer une filière
    @Transactional
    public ResponseFiliereDto create(RequestFiliereDto dto) {

        // Vérifier si le code existe déjà
        if (filiereRepository.existsByCode(dto.code())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Code deja utilise"
            );
        }

        Filiere filiere = filiereRepository.save(
                filiereMapper.toEntity(dto)
        );

        // Publier l'événement CREATED
        events.publishEvent(event("CREATED", filiere));

        return filiereMapper.toDto(filiere);
    }

    // Modifier une filière
    @Transactional
    public ResponseFiliereDto update(Long id, RequestFiliereDto dto) {

        Filiere filiere = find(id);

        // Vérifier si le code est utilisé par une autre filière
        if (filiereRepository.existsByCodeAndIdNot(dto.code(), id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Code deja utilise"
            );
        }

        // Mettre à jour l'entité existante
        filiereMapper.updateEntity(filiere, dto);

        Filiere updated = filiereRepository.save(filiere);

        // Publier l'événement UPDATED
        events.publishEvent(event("UPDATED", updated));

        return filiereMapper.toDto(updated);
    }

    // Supprimer une filière
    @Transactional
    public void delete(Long id) {

        Filiere filiere = find(id);

        filiereRepository.delete(filiere);

        // Publier l'événement DELETED
        events.publishEvent(event("DELETED", filiere));
    }

    // Recherche interne par ID
    private Filiere find(Long id) {

        return filiereRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Filiere absente"
                        )
                );
    }

    // Construire un événement métier
    private FiliereEvent event(String type, Filiere filiere) {

        return new FiliereEvent(
                type,
                filiere.getId(),
                filiere.getCode(),
                filiere.getLibelle(),
                Instant.now()
        );
    }
}