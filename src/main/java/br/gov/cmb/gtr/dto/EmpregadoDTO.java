package br.gov.cmb.gtr.dto;

import br.gov.cmb.gtr.enums.SituacaoEmpregado;

public record EmpregadoDTO(String matricula, SituacaoEmpregado situacao) {
}
