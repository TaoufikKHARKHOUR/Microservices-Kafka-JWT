
package ma.fpl.etudiantservice.service;

import ma.fpl.etudiantservice.dto.RequestEtudiantDto;
import ma.fpl.etudiantservice.dto.ResponseEtudiantDto;

import ma.fpl.etudiantservice.entities.Etudiant;
import ma.fpl.etudiantservice.entities.FiliereSnapshot;

import ma.fpl.etudiantservice.mapper.EtudiantMapper;

import ma.fpl.etudiantservice.repository.EtudiantRepository;
import ma.fpl.etudiantservice.repository.FiliereSnapshotRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class EtudiantService {

    private final EtudiantRepository etudiantRepository;
    private final FiliereSnapshotRepository filiereSnapshotRepository;
    private final EtudiantMapper etudiantMapper;

    public EtudiantService(
            EtudiantRepository etudiantRepository,
            FiliereSnapshotRepository filiereSnapshotRepository,
            EtudiantMapper etudiantMapper
    ) {
        this.etudiantRepository = etudiantRepository;
        this.filiereSnapshotRepository = filiereSnapshotRepository;
        this.etudiantMapper = etudiantMapper;
    }

    // Rechercher un étudiant par ID
    private Etudiant trouverEtudiant(Long id) {

        return etudiantRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Etudiant introuvable : " + id
                        )
                );
    }

    // Rechercher la filière dans la projection locale
    private FiliereSnapshot trouverFiliere(Long filiereId) {

        return filiereSnapshotRepository.findById(filiereId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.CONFLICT,
                                "Filiere non synchronisee : verifier Kafka"
                        )
                );
    }

    // Vérifier que la filière existe et qu'elle est active
    private FiliereSnapshot verifierFiliereActive(Long filiereId) {

        FiliereSnapshot filiere = trouverFiliere(filiereId);

        if (!filiere.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Filiere inactive : inscription interdite"
            );
        }

        return filiere;
    }

    // Créer un étudiant
    @Transactional
    public ResponseEtudiantDto ajouter(RequestEtudiantDto dto) {

        // Vérifier l'unicité du CNE
        if (etudiantRepository.existsByCne(dto.cne())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "CNE deja utilise"
            );
        }

        // Vérifier la filière dans la projection locale
        FiliereSnapshot filiere =
                verifierFiliereActive(dto.filiereId());

        // Transformer le DTO en entité
        Etudiant etudiant = etudiantMapper.toEntity(dto);

        // Enregistrer l'étudiant
        Etudiant enregistre = etudiantRepository.save(etudiant);

        // Retourner la réponse enrichie avec la filière
        return etudiantMapper.toDto(enregistre, filiere);
    }

    // Modifier un étudiant
    @Transactional
    public ResponseEtudiantDto modifier(
            Long id,
            RequestEtudiantDto dto
    ) {

        // Vérifier que l'étudiant existe
        Etudiant etudiant = trouverEtudiant(id);

        // Vérifier que le CNE n'est pas utilisé par un autre étudiant
        if (etudiantRepository.existsByCneAndIdNot(dto.cne(), id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "CNE deja utilise"
            );
        }

        // Vérifier que la nouvelle filière existe et est active
        FiliereSnapshot filiere =
                verifierFiliereActive(dto.filiereId());

        // Modifier l'entité existante
        etudiantMapper.updateEntity(etudiant, dto);

        // Enregistrer les modifications
        Etudiant modifie = etudiantRepository.save(etudiant);

        // Retourner la réponse enrichie
        return etudiantMapper.toDto(modifie, filiere);
    }

    // Supprimer un étudiant
    @Transactional
    public void supprimer(Long id) {

        Etudiant etudiant = trouverEtudiant(id);

        etudiantRepository.delete(etudiant);
    }

    // Consulter un étudiant par ID
    @Transactional(readOnly = true)
    public ResponseEtudiantDto afficherParId(Long id) {

        Etudiant etudiant = trouverEtudiant(id);

        // La projection peut être inactive :
        // on conserve l'historique des anciens étudiants
        FiliereSnapshot filiere =
                trouverFiliere(etudiant.getFiliereId());

        return etudiantMapper.toDto(etudiant, filiere);
    }

    // Consulter tous les étudiants
    @Transactional(readOnly = true)
    public List<ResponseEtudiantDto> afficherToutes() {

        return etudiantRepository.findAll()
                .stream()
                .map(this::convertirEnDto)
                .toList();
    }

    // Construire une réponse enrichie pour chaque étudiant
    private ResponseEtudiantDto convertirEnDto(Etudiant etudiant) {

        FiliereSnapshot filiere =
                trouverFiliere(etudiant.getFiliereId());

        return etudiantMapper.toDto(etudiant, filiere);
    }
}
