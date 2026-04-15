package br.gov.cmb.gtr.dto;

public record EmpregadoDto(
        String matricula,
        String nome,
        String sigla,
        String lotacao,
        String situacao
) {}