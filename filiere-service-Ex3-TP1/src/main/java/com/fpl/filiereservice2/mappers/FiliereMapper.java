package com.fpl.filiereservice2.mappers;
import com.fpl.filiereservice2.dto.RequestFiliereDto;
import com.fpl.filiereservice2.dto.ResponseFiliereDto;
import com.fpl.filiereservice2.entity.Filiere;

import org.springframework.stereotype.Component;

@Component
public class FiliereMapper {

    public Filiere toEntity(RequestFiliereDto dto) {

        Filiere entity = new Filiere();

        updateEntity(entity, dto);

        return entity;
    }

    public void updateEntity(
            Filiere entity,
            RequestFiliereDto dto
    ) {
        entity.setCode(dto.code());
        entity.setLibelle(dto.libelle());
    }

    public ResponseFiliereDto toDto(Filiere entity) {

        return new ResponseFiliereDto(
                entity.getId(),
                entity.getCode(),
                entity.getLibelle()
        );
    }
}