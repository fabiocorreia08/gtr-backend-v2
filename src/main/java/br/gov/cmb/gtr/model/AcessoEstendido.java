package br.gov.cmb.gtr.model;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
@Table(name = "ACESSO_ESTENDIDO")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class AcessoEstendido {

	    @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    @Column(name = "ID_ACESSO")
	    private Long id;

	    @Column(name = "MATRICULA", nullable = false, length = 20)
	    private String matricula;

	    @Column(name = "DT_DIA", nullable = false)
	    private LocalDate data;

	    @Column(name = "HR_INICIO", nullable = false)
	    private LocalTime inicio;

	    @Column(name = "HR_FIM", nullable = false)
	    private LocalTime fim;

	    @Column(name = "FL_EXPIRADO", nullable = false)
	    private boolean expirado = false;
	    
	    @Column(name = "ID_SOLICITACAO")
	    private Long idSolicitacaoOrigem;
	

}
