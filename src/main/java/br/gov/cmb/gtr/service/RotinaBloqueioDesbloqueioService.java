package br.gov.cmb.gtr.service;

import br.gov.cmb.gtr.entity.Empregado;
import br.gov.cmb.gtr.dto.ContaADDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RotinaBloqueioDesbloqueioService {

    private final EmpregadoService empregadoService;
    private final ContaADService contaADService;

    @Value("${rotina.conta-ad.chunk-size:50}")
    private int chunkSize;

    @Value("${rotina.conta-ad.max-usuarios:0}")
    private int maxUsuarios; // 0 = sem limite

    @Value("${rotina.conta-ad.apenas-dia-util:true}")
    private boolean apenasDiaUtil; // (apenas para log/telemetria aqui)

    public void executarRotinaDesbloqueio() {
        processarEmLote(false);
    }

    public void executarRotinaBloqueio() {
        processarEmLote(true);
    }

    private void processarEmLote(boolean bloquear) {
        long t0 = System.currentTimeMillis();

        // 1) Busca empregados e extrai as “matrículas” (que estão no physicalDeliveryOfficeName no AD)
        List<Empregado> empregados = empregadoService.buscarTodos();
        List<String> matriculas = normalizarMatriculas(
                empregados.stream()
                        .map(this::extrairMatricula)
                        .filter(Objects::nonNull)
                        .toList()
        );

        if (matriculas.isEmpty()) {
            log.warn("[RotinaAD] Nenhuma matrícula encontrada para {}.", bloquear ? "BLOQUEIO" : "DESBLOQUEIO");
            return;
        }

        // Aplica limite de segurança, se configurado
        if (maxUsuarios > 0 && matriculas.size() > maxUsuarios) {
            log.warn("[RotinaAD] Total de usuários ({}) excede o limite configurado ({}). A rotina será limitada.",
                    matriculas.size(), maxUsuarios);
            matriculas = matriculas.subList(0, maxUsuarios);
        }

        // 2) Processa em chunks e chama ContaADService
        List<ContaADDTO> atualizadas = new ArrayList<>();
        for (int i = 0; i < matriculas.size(); i += chunkSize) {
            List<String> chunk = matriculas.subList(i, Math.min(i + chunkSize, matriculas.size()));
            try {
                List<ContaADDTO> resp = bloquear
                        ? contaADService.bloquearPorMatriculasOffice(chunk)
                        : contaADService.desbloquearPorMatriculasOffice(chunk);

                atualizadas.addAll(resp);

                log.info("[RotinaAD] Chunk {}/{}: {} contas {}.",
                        (i / chunkSize) + 1,
                        (int) Math.ceil((double) matriculas.size() / chunkSize),
                        resp.size(),
                        (bloquear ? "bloqueadas" : "desbloqueadas"));
            } catch (Exception e) {                
                log.error("[RotinaAD] Falha no chunk ({} itens) durante {}: {}",
                        chunk.size(),
                        (bloquear ? "bloqueio" : "desbloqueio"),
                        e.getMessage(), e);
            }
        }

        long ms = System.currentTimeMillis() - t0;
        log.info("[RotinaAD] {} concluído: {} processadas em {} ms (apenasDiaUtil={}).",
                (bloquear ? "BLOQUEIO" : "DESBLOQUEIO"),
                atualizadas.size(),
                ms,
                apenasDiaUtil);
    }
    
    private String extrairMatricula(Empregado e) {        
        return e.getMatricula();
    }

    private static List<String> normalizarMatriculas(List<String> ins) {
        return ins.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .distinct()
                .collect(Collectors.toCollection(ArrayList::new));
    }
}