package br.gov.cmb.gtr.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import br.gov.cmb.gtr.enums.StatusSolicitacaoHoraExtra;
import br.gov.cmb.gtr.model.SolicitacaoHoraExtra;

@Repository
public interface SolicitacaoHoraExtraRepository extends JpaRepository<SolicitacaoHoraExtra, Long> {

	List<SolicitacaoHoraExtra> findByMatricula(String matricula);
	List<SolicitacaoHoraExtra> findByStatus(StatusSolicitacaoHoraExtra status);
	List<SolicitacaoHoraExtra> findByData(LocalDate data);
	List<SolicitacaoHoraExtra> findByMatriculaAndData(String matricula, LocalDate data);
	
}
