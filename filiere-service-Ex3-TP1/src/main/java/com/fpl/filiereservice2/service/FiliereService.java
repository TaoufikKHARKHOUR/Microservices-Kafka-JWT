package com.fpl.filiereservice2.service;

import com.fpl.filiereservice2.dto.RequestFiliereDto;
import com.fpl.filiereservice2.dto.ResponseFiliereDto;
import com.fpl.filiereservice2.entity.Filiere;
import com.fpl.filiereservice2.mappers.FiliereMapper;
import com.fpl.filiereservice2.repository.FiliereRepository;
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

    public ResponseFiliereDto CreateFiliere(RequestFiliereDto requestFiliereDto) {
        Filiere filiere = filiereMapper.toEntity(requestFiliereDto);
        Filiere filiereSaved = filiereRepository.save(filiere);
        return filiereMapper.toDto(filiereSaved);
    }
    private Filiere getById(Long id){
        return filiereRepository.findById(id).orElseThrow(()->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "filiere non trouvée: "+ id)
        );

    }
    public ResponseFiliereDto UpdateFiliere(Long id, RequestFiliereDto requestFiliereDto){
        Filiere filiere = getById(id);
        Filiere filiereEntity = filiereMapper.toEntity(requestFiliereDto);
        filiere.setCode(filiereEntity.getCode());
        filiere.setLibelle(filiereEntity.getLibelle());
        Filiere filiereSaved = filiereRepository.save(filiere);
        return filiereMapper.toDto(filiereSaved);

    }

    public void deleteFiliere(Long id) {
        Filiere filiere = getById(id);
        filiereRepository.delete(filiere);
    }

    public ResponseFiliereDto FindById(Long id) {
        Filiere filiere = getById(id);
        return filiereMapper.toDto(filiere);
    }

    public List<ResponseFiliereDto> GetAll() {
        return filiereRepository.findAll().stream().map(filiereMapper::toDto).toList();
    }
}

