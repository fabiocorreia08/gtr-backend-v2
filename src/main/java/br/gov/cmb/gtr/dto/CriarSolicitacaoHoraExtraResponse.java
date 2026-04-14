package br.gov.cmb.gtr.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record CriarSolicitacaoHoraExtraResponse(
        Long id,
        String matricula,
        LocalDate data,
        LocalTime inicio,
        LocalTime fim,
        String status
) {}
