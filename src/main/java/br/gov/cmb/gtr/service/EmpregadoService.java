package br.gov.cmb.gtr.service;

import br.gov.cmb.gtr.entity.Empregado;
import br.gov.cmb.gtr.enums.SituacaoEmpregado;
import br.gov.cmb.gtr.repository.EmpregadoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EmpregadoService {

    private final EmpregadoRepository repository;

    /** Tamanho do lote para a cláusula IN (...) nas consultas em lote. */
    @Value("${rotina.conta-ad.batch-in-size:1000}")
    private int inBatchSize;

    public List<Empregado> buscarTodos() {
        return repository.findAll();
    }

    public boolean isFerias(String matricula) {
        return repository.existsByMatriculaAndSituacao(matricula, SituacaoEmpregado.Ferias);
    }

    /**
     * Evita N+1 queries: retorna as matrículas (subset da entrada) que estão em FÉRIAS.
     * Realiza a consulta em lotes (IN (...) chunkado).
     */
    public Set<String> buscarMatriculasEmFerias(Collection<String> matriculas) {
        if (matriculas == null || matriculas.isEmpty()) return Set.of();

        // Normaliza (trim, distinct, remove blanks)
        List<String> all = matriculas.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .distinct()
                .collect(Collectors.toList());

        Set<String> result = new HashSet<>();
        for (int i = 0; i < all.size(); i += inBatchSize) {
            List<String> slice = all.subList(i, Math.min(i + inBatchSize, all.size()));
            List<String> ferias = repository.findMatriculasEmSituacao(slice, SituacaoEmpregado.Ferias);
            result.addAll(ferias);
        }
        return result;
    }
}