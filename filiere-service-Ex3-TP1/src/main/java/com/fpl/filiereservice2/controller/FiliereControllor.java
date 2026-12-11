package com.fpl.filiereservice2.controller;

import com.fpl.filiereservice2.dto.FiliereRequestDto;
import com.fpl.filiereservice2.dto.FiliereResponseDto;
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
    public FiliereResponseDto create(@Valid @RequestBody FiliereRequestDto dto){
        return filiereservice.CreateFiliere(dto);
    }

    @PutMapping("/{id}")
    public FiliereResponseDto update(@PathVariable Long id, @Valid @RequestBody FiliereRequestDto dto){
        return filiereservice.UpdateFiliere(id, dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id){
        filiereservice.deleteFiliere(id);
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public FiliereResponseDto getById(@PathVariable long id) {
        return filiereservice.FindById(id);
    }

    @GetMapping
    public List<FiliereResponseDto> getAll(){
        return filiereservice.GetAll();
    }
}