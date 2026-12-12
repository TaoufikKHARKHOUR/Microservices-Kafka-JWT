package com.fpl.filiereservice2.controller;

import com.fpl.filiereservice2.dto.RequestFiliereDto;
import com.fpl.filiereservice2.dto.ResponseFiliereDto;
import com.fpl.filiereservice2.service.FiliereService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/filiere")
public class FiliereControllor {
    private FiliereService filiereservice;

    public FiliereControllor(FiliereService filiereservice) {
        this.filiereservice = filiereservice;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseFiliereDto create(@Valid @RequestBody RequestFiliereDto dto){
        return filiereservice.CreateFiliere(dto);
    }

    @PutMapping("/{id}")
    public ResponseFiliereDto update(@PathVariable Long id, @Valid @RequestBody RequestFiliereDto dto){
        return filiereservice.UpdateFiliere(id, dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id){
        filiereservice.deleteFiliere(id);
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ResponseFiliereDto getById(@PathVariable long id) {
        return filiereservice.FindById(id);
    }

    @GetMapping
    public List<ResponseFiliereDto> getAll(){
        return filiereservice.GetAll();
    }
}