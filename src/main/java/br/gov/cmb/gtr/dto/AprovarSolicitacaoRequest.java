package br.gov.cmb.gtr.dto;

public record AprovarSolicitacaoRequest(
        Long idSolicitacao,
        String aprovador,
        String justificativaAprovacao
) {}