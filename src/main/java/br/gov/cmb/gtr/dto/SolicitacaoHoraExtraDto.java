package br.gov.cmb.gtr.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import br.gov.cmb.gtr.enums.StatusSolicitacaoHoraExtra;

public record SolicitacaoHoraExtraDto(
        Long id,
        String matricula,
        LocalDate data,
        LocalTime inicio,
        LocalTime fim,
        StatusSolicitacaoHoraExtra status,
        String justificativa
) {}