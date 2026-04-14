package br.gov.cmb.gtr.model;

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
@Table(name = "PARAMETRO")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Parametro {

	@Id
	@Column(name = "ID_PARAMETRO")
	private Long id;
	@Column(name = "CD_CHAVE")
	private String chave;
	@Column(name = "TX_VALOR")
	private String valor;

}