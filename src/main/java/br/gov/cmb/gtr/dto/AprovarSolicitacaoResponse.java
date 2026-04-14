package br.gov.cmb.gtr.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record AprovarSolicitacaoResponse(
        Long idSolicitacao,
        Long idAcessoEstendido,
        String matricula,
        LocalDate data,
        LocalTime inicio,
        LocalTime fim,
        String status
) {}
