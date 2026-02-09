package br.gov.cmb.gtr.controller;

import br.gov.cmb.gtr.scheduler.DynamicScheduler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@Profile("!h2")
@Slf4j
@RestController
@RequiredArgsConstructor
public class SchedulerController {

    private final DynamicScheduler scheduler;

    @PostMapping("/scheduler/reload")
    public ResponseEntity<String> reload() {
        log.warn("[SchedulerController] Requisição para RELOAD recebida");

        try {
            if (!scheduler.isAtivo()) {
                // Controlado somente pelo banco
                return ResponseEntity.status(503).body("Schedulers desativados via banco (SCHEDULER_ATIVO=false).");
            }
            scheduler.atualizarCrons();
            return ResponseEntity.ok("Schedulers recarregados com sucesso!");
        } catch (Exception e) {
            log.error("[SchedulerController] Erro ao recarregar schedulers", e);
            return ResponseEntity.internalServerError().body("Erro ao recarregar schedulers.");
        }
    }
}