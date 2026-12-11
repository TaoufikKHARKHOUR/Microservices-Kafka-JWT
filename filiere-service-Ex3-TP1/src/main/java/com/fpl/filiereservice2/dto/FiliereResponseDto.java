package com.fpl.filiereservice2.dto;

import jakarta.validation.constraints.NotBlank;

public record FiliereResponseDto(
        Long id,
        String code,
        String libelle
) {

}
