package br.gov.cmb.gtr.model;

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
@Table(name = "VW_EMPREGADO")
@Immutable
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Empregado {

    @Id
    @Column(name = "CD_MATRICULA")
    private String matricula;
    
    @Column(name = "NM_EMPREGADO")
    private String nome;
    @Column(name = "TX_SIGLA")
    private String sigla;
    @Column(name = "TX_LOTACAO")
    private String lotacao;
    @Column(name = "TX_SITUACAO")
    private String situacao;
    
}