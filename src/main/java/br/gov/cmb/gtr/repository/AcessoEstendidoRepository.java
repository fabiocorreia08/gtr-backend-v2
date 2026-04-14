package br.gov.cmb.gtr.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import br.gov.cmb.gtr.model.AcessoEstendido;

@Repository
public interface AcessoEstendidoRepository extends JpaRepository<AcessoEstendido, Long> {

    List<AcessoEstendido> findByMatricula(String matricula);
    List<AcessoEstendido> findByData(LocalDate data);
    List<AcessoEstendido> findByExpiradoFalse();
    List<AcessoEstendido> findByExpiradoTrue();
    List<AcessoEstendido> findByMatriculaAndData(String matricula, LocalDate data);

}