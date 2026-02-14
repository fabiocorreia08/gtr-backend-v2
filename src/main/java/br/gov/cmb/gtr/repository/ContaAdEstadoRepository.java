package br.gov.cmb.gtr.repository;

import br.gov.cmb.gtr.entity.ContaAdEstado;
import br.gov.cmb.gtr.enums.StatusContaAd;
import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ContaAdEstadoRepository extends JpaRepository<ContaAdEstado, Long> {

    /** Shadow table é 1:1 por matrícula, então esta é a busca mais comum. */
    Optional<ContaAdEstado> findByMatricula(String matricula);

    /** Útil para carregar vários de uma vez e montar mapas em memória. */
    List<ContaAdEstado> findByMatriculaIn(Collection<String> matriculas);

    /** Caso precise localizar pelo username (sAMAccountName). */
    Optional<ContaAdEstado> findByUsername(String username);

    /** Métrica simples para dashboards/health-check. */
    long countByStatus(StatusContaAd status);

    /**
     * Pesquisa paginada (para telas): filtra por matrícula (like) e/ou status.
     * - Passe null para qualquer filtro que não queira aplicar.
     */
    @Query("""
           select e
             from ContaAdEstado e
            where (:matricula is null or e.matricula like concat('%', :matricula, '%'))
              and (:status    is null or e.status = :status)
           """)
    Page<ContaAdEstado> search(
            @Param("matricula") String matricula,
            @Param("status") StatusContaAd status,
            Pageable pageable
    );

    /**
     * (Opcional) Atualização em lote do status.
     * Use apenas se tiver um caso específico de ajuste massivo; para o fluxo normal,
     * prefira o upsert item-a-item no service.
     *
     * ATENÇÃO:
     *  - Este método ignora o ciclo de vida do JPA (não dispara eventos em entidades gerenciadas).
     *  - Execute sob transação e considere limpar o contexto de persistência depois (clear).
     */
    @Modifying(clearAutomatically = false, flushAutomatically = false)
    @Query("""
           update ContaAdEstado e
              set e.status = :status,
                  e.statusAtualizadoEm = :at
            where e.matricula in :matriculas
           """)
    int bulkUpdateStatus(
            @Param("matriculas") Collection<String> matriculas,
            @Param("status") StatusContaAd status,
            @Param("at") OffsetDateTime at
    );
}