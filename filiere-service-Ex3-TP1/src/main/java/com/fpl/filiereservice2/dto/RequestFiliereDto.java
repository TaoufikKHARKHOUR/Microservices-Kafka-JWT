package com.fpl.filiereservice2.dto;

import jakarta.validation.constraints.NotBlank;

public record RequestFiliereDto(
        @NotBlank(message="Code ne peux pas être vide")
        String code,
        @NotBlank(message="Libelle ne peux pas être vide")
        String libelle
) {

}
