package com.fpl.filiereservice2.mappers;

import com.fpl.filiereservice2.dto.FiliereRequestDto;
import com.fpl.filiereservice2.dto.FiliereResponseDto;
import com.fpl.filiereservice2.entities.Filiere;
import org.springframework.stereotype.Component;

@Component
public class FiliereMapper {
    public Filiere ToEntity(FiliereRequestDto dto){
        Filiere entity = new Filiere();
        entity.setCode(dto.code());
        entity.setLibelle(dto.libelle());
        return entity;
    }

    public FiliereResponseDto ToDto(Filiere filiere){
        return new FiliereResponseDto(filiere.getId(), filiere.getCode(), filiere.getLibelle());
    }
}
