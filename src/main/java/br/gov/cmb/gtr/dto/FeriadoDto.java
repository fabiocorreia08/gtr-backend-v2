package br.gov.cmb.gtr.dto;

import java.time.LocalDate;

public record FeriadoDto(
        LocalDate data,
        String descricao
) {}
