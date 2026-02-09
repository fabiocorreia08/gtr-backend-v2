package br.gov.cmb.gtr.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.gov.cmb.gtr.entity.Empregado;
import br.gov.cmb.gtr.enums.SituacaoEmpregado;

public interface EmpregadoRepository extends JpaRepository<Empregado, String> {

    Optional<Empregado> findByMatricula(String matricula);

    boolean existsByMatriculaAndSituacao(String matricula, SituacaoEmpregado situacao);

    /** Retorna as matrículas que estão em FÉRIAS dentre as informadas. */
    @Query("select e.matricula " +
           "from Empregado e " +
           "where e.matricula in :matriculas and e.situacao = :situacao")
    List<String> findMatriculasEmSituacao(@Param("matriculas") Collection<String> matriculas,
                                          @Param("situacao") SituacaoEmpregado situacao);
}