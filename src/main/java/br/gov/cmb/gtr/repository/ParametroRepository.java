package br.gov.cmb.gtr.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.gov.cmb.gtr.entity.Parametro;

public interface ParametroRepository extends JpaRepository<Parametro, String> {
}