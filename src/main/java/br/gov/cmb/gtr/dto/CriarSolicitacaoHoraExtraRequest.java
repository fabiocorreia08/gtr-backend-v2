package br.gov.cmb.gtr.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record CriarSolicitacaoHoraExtraRequest(
        String matricula,
        LocalDate data,
        LocalTime inicio,
        LocalTime fim,
        String justificativa
) {}
