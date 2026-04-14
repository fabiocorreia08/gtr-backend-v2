package br.gov.cmb.gtr.model;

import java.time.LocalDate;
import java.time.LocalTime;

import br.gov.cmb.gtr.enums.StatusSolicitacaoHoraExtra;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "SOLICITACAO_HORA_EXTRA")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class SolicitacaoHoraExtra {

	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_SOLICITACAO")
    private Long id;

    @Column(name = "MATRICULA", nullable = false, length = 20)
    private String matricula;

    @Column(name = "DT_DIA", nullable = false)
    private LocalDate data;

    @Column(name = "HR_INICIO", nullable = false)
    private LocalTime inicio;

    @Column(name = "HR_FIM", nullable = false)
    private LocalTime fim;

    @Enumerated(EnumType.STRING)
    @Column(name = "DS_STATUS", nullable = false, length = 20)
    private StatusSolicitacaoHoraExtra status;

    @Column(name = "TX_JUSTIFICATIVA", length = 500)
    private String justificativa;

}
