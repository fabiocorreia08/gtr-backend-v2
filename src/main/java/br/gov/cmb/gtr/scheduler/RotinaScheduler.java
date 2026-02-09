package br.gov.cmb.gtr.scheduler;

import br.gov.cmb.gtr.service.CalendarioService;
import br.gov.cmb.gtr.service.RotinaBloqueioDesbloqueioService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "rotina.conta-ad.enabled", havingValue = "true", matchIfMissing = false)
public class RotinaScheduler {

    private final RotinaBloqueioDesbloqueioService rotinaService;
    private final CalendarioService calendarioService;

    @Value("${app.timezone:America/Sao_Paulo}")
    private String timezone;

    /** Disparado pelo Scheduler Dinâmico para DESBLOQUEIO. */
    public void rotinaDesbloqueio() {
        if (!ehDiaUtil()) {
            log.info("[RotinaAD] Desbloqueio pulado: não é dia útil.");
            return;
        }
        log.info("[RotinaAD] Iniciando DESBLOQUEIO");
        try {
            rotinaService.executarRotinaDesbloqueio();
            log.info("[RotinaAD] Finalizado DESBLOQUEIO");
        } catch (Exception e) {
            log.error("[RotinaAD] Erro no DESBLOQUEIO: {}", e.getMessage(), e);
        }
    }

    /** Disparado pelo Scheduler Dinâmico para BLOQUEIO. */
    public void rotinaBloqueio() {
        if (!ehDiaUtil()) {
            log.info("[RotinaAD] Bloqueio pulado: não é dia útil.");
            return;
        }
        log.info("[RotinaAD] Iniciando BLOQUEIO");
        try {
            rotinaService.executarRotinaBloqueio();
            log.info("[RotinaAD] Finalizado BLOQUEIO");
        } catch (Exception e) {
            log.error("[RotinaAD] Erro no BLOQUEIO: {}", e.getMessage(), e);
        }
    }

    /** Valida se hoje é dia útil usando o CalendarioService e o timezone configurado. */
    private boolean ehDiaUtil() {
        LocalDate hoje = LocalDate.now(ZoneId.of(timezone));
        return calendarioService == null || calendarioService.isDiaUtil(hoje);
    }
}
