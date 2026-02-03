package br.gov.cmb.gtr.repository;

import java.time.LocalDate;

import org.springframework.data.jpa.repository.JpaRepository;

import br.gov.cmb.gtr.entity.Feriado;

public interface FeriadoRepository extends JpaRepository<Feriado, LocalDate> {
    boolean existsByData(LocalDate data);
}