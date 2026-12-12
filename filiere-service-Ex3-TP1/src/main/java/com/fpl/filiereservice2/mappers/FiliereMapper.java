package com.fpl.filiereservice2.mappers;
import com.fpl.filiereservice2.dto.FiliereRequestDto;
import com.fpl.filiereservice2.dto.FiliereResponseDto;
import com.fpl.filiereservice2.entities.Filiere;

import org.springframework.stereotype.Component;

@Component
public class FiliereMapper {

    public Filiere toEntity(FiliereRequestDto dto) {

        Filiere entity = new Filiere();

        updateEntity(entity, dto);

        return entity;
    }

    public void updateEntity(
            Filiere entity,
            FiliereRequestDto dto
    ) {
        entity.setCode(dto.code());
        entity.setLibelle(dto.libelle());
    }

    public FiliereResponseDto toDto(Filiere entity) {

        return new FiliereResponseDto(
                entity.getId(),
                entity.getCode(),
                entity.getLibelle()
        );
    }
}