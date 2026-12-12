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
public class FiliereControllor {
    private FiliereService filiereservice;

    public FiliereControllor(FiliereService filiereservice) {
        this.filiereservice = filiereservice;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseFiliereDto create(@Valid @RequestBody RequestFiliereDto dto){
        return filiereservice.create(dto);
    }

    @PutMapping("/{id}")
    public ResponseFiliereDto update(@PathVariable Long id, @Valid @RequestBody RequestFiliereDto dto){
        return filiereservice.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id){
        filiereservice.delete(id);
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ResponseFiliereDto getById(@PathVariable long id) {
        return filiereservice.byId(id);
    }

    @GetMapping
    public List<ResponseFiliereDto> getAll(){
        return filiereservice.all();
    }
}