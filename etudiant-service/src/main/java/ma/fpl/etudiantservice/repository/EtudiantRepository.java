
package ma.fpl.etudiantservice.repository;

import ma.fpl.etudiantservice.entities.Etudiant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {

    // Vérifier si un CNE existe déjà
    boolean existsByCne(String cne);

    // Vérifier si un CNE appartient à un autre étudiant
    boolean existsByCneAndIdNot(String cne, Long id);
}
