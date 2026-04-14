package br.gov.cmb.gtr.model;

import java.time.LocalDate;

import org.hibernate.annotations.Immutable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "VW_FERIADO")
@Immutable
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Feriado {
	
	@Id
	@Column(name = "DT_FERIADO")
	private LocalDate data;
	@Column(name = "DS_FERIADO")
	private String descricao;

}
