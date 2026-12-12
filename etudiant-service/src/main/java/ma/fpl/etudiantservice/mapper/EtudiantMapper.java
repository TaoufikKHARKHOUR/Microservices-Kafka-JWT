
package ma.fpl.etudiantservice.mapper;

import ma.fpl.etudiantservice.dto.FiliereDto;
import ma.fpl.etudiantservice.dto.RequestEtudiantDto;
import ma.fpl.etudiantservice.dto.ResponseEtudiantDto;
import ma.fpl.etudiantservice.entities.Etudiant;
import ma.fpl.etudiantservice.entities.FiliereSnapshot;

import org.springframework.stereotype.Component;

@Component
public class EtudiantMapper {

    // Transformer Request DTO en entité Etudiant
    public Etudiant toEntity(RequestEtudiantDto dto) {

        Etudiant etudiant = new Etudiant();

        updateEntity(etudiant, dto);

        return etudiant;
    }

    // Mettre à jour une entité existante
    public void updateEntity(
            Etudiant etudiant,
            RequestEtudiantDto dto
    ) {

        etudiant.setNom(dto.nom());
        etudiant.setPrenom(dto.prenom());
        etudiant.setCne(dto.cne());
        etudiant.setFiliereId(dto.filiereId());
    }

    // Transformer FiliereSnapshot en FiliereDto
    public FiliereDto toFiliereDto(FiliereSnapshot snapshot) {

        return new FiliereDto(
                snapshot.getId(),
                snapshot.getCode(),
                snapshot.getLibelle(),
                snapshot.isActive()
        );
    }

    // Construire la réponse complète de l'étudiant
    public ResponseEtudiantDto toDto(
            Etudiant etudiant,
            FiliereSnapshot snapshot
    ) {

        FiliereDto filiereDto = toFiliereDto(snapshot);

        return new ResponseEtudiantDto(
                etudiant.getId(),
                etudiant.getNom(),
                etudiant.getPrenom(),
                etudiant.getCne(),
                filiereDto
        );
    }
}
