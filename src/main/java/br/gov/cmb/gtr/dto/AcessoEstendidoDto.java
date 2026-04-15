package br.gov.cmb.gtr.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record AcessoEstendidoDto(
        Long id,
        String matricula,
        LocalDate data,
        LocalTime inicio,
        LocalTime fim
) {}
