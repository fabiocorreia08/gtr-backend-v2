package br.gov.cmb.gtr.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "parametro")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Parametro {

    @Id
    private String chave;
    private String valor;
    
}