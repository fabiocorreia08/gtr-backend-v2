package br.gov.cmb.gtr.entity;

import org.hibernate.annotations.Immutable;

import br.gov.cmb.gtr.enums.SituacaoEmpregado;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "vw_empregado")
@Immutable
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Empregado {

    @Id
    @Column(name = "matricula")
    private String matricula;
    
    private String nome;
    private String sigla;
    private String lotacao;

    @Enumerated(EnumType.STRING)
    @Column(name = "situacao")
    private SituacaoEmpregado situacao;
    
}