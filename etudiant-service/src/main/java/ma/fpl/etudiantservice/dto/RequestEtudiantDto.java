
package ma.fpl.etudiantservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record RequestEtudiantDto(

        @NotBlank(message = "Le nom est obligatoire")
        String nom,

        @NotBlank(message = "Le prénom est obligatoire")
        String prenom,

        @NotBlank(message = "Le CNE est obligatoire")
        String cne,

        @NotNull(message = "L'identifiant de la filière est obligatoire")
        @Positive(message = "L'identifiant de la filière doit être positif")
        Long filiereId

) {
}
