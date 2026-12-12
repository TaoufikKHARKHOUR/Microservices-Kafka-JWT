
package com.fpl.filiereservice2.controller;

import com.fpl.filiereservice2.dto.RequestFiliereDto;
import com.fpl.filiereservice2.dto.ResponseFiliereDto;
import com.fpl.filiereservice2.service.FiliereService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/filieres")
public class FiliereController {

    private final FiliereService service;

    public FiliereController(FiliereService service) {
        this.service = service;
    }

    // Récupérer toutes les filières
    @GetMapping
    public List<ResponseFiliereDto> all() {
        return service.all();
    }

    // Récupérer une filière par ID
    @GetMapping("/{id}")
    public ResponseFiliereDto byId(@PathVariable Long id) {
        return service.byId(id);
    }

    // Créer une filière
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseFiliereDto create(
            @Valid @RequestBody RequestFiliereDto dto
    ) {
        return service.create(dto);
    }

    // Modifier une filière
    @PutMapping("/{id}")
    public ResponseFiliereDto update(
            @PathVariable Long id,
            @Valid @RequestBody RequestFiliereDto dto
    ) {
        return service.update(id, dto);
    }

    // Supprimer une filière
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
