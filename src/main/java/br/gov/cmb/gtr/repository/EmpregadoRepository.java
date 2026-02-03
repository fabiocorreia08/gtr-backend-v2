package br.gov.cmb.gtr.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.gov.cmb.gtr.entity.Empregado;
import br.gov.cmb.gtr.enums.SituacaoEmpregado;

public interface EmpregadoRepository extends JpaRepository<Empregado, String> {
	
    Optional<Empregado> findByMatricula(String matricula);
    boolean existsByMatriculaAndSituacao(String matricula, SituacaoEmpregado situacao);
    
}
