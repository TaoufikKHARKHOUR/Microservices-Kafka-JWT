package com.fpl.filiereservice2.service;

import com.fpl.filiereservice2.dto.FiliereRequestDto;
import com.fpl.filiereservice2.dto.FiliereResponseDto;
import com.fpl.filiereservice2.entities.Filiere;
import com.fpl.filiereservice2.mappers.FiliereMapper;
import com.fpl.filiereservice2.repository.FiliereRepository;
import org.apache.coyote.Response;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class FiliereService {
    private final FiliereRepository filiereRepository;
    private final FiliereMapper filiereMapper;

    public FiliereService(FiliereRepository filiereRepository, FiliereMapper filiereMapper) {
        this.filiereRepository = filiereRepository;
        this.filiereMapper = filiereMapper;
    }

    public FiliereResponseDto CreateFiliere(FiliereRequestDto filiereRequestDto) {
        Filiere filiere = filiereMapper.ToEntity(filiereRequestDto);
        Filiere filiereSaved = filiereRepository.save(filiere);
        return filiereMapper.ToDto(filiereSaved);
    }
    private Filiere getById(Long id){
        return filiereRepository.findById(id).orElseThrow(()->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "filiere non trouvée: "+ id)
        );

    }
    public FiliereResponseDto UpdateFiliere(Long id, FiliereRequestDto filiereRequestDto){
        Filiere filiere = getById(id);
        Filiere filiereEntity = filiereMapper.ToEntity(filiereRequestDto);
        filiere.setCode(filiereEntity.getCode());
        filiere.setLibelle(filiereEntity.getLibelle());
        Filiere filiereSaved = filiereRepository.save(filiere);
        return filiereMapper.ToDto(filiereSaved);

    }

    public void deleteFiliere(Long id) {
        Filiere filiere = getById(id);
        filiereRepository.delete(filiere);
    }

    public FiliereResponseDto FindById(Long id) {
        Filiere filiere = getById(id);
        return filiereMapper.ToDto(filiere);
    }

    public List<FiliereResponseDto> GetAll() {
        return filiereRepository.findAll().stream().map(filiereMapper::ToDto).toList();
    }
}

