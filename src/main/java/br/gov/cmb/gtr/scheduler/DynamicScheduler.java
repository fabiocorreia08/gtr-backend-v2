package br.gov.cmb.gtr.scheduler;

import br.gov.cmb.gtr.repository.ParametroRepository;
import br.gov.cmb.gtr.service.RotinaBloqueioDesbloqueioService;
import br.gov.cmb.gtr.service.CalendarioService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.Trigger;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.scheduling.support.CronTrigger;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.concurrent.ScheduledFuture;

@Slf4j
@Component
@Profile("!test")
public class DynamicScheduler {

    @Autowired
    private ThreadPoolTaskScheduler scheduler;

    @Autowired
    private ParametroRepository parametroRepository;

    @Autowired
    private RotinaBloqueioDesbloqueioService rotinaService;

    @Autowired
    private CalendarioService calendarioService;

    private ScheduledFuture<?> desbloqueioFuture;
    private ScheduledFuture<?> bloqueioFuture;

    private static final ZoneId ZONE = ZoneId.of("America/Sao_Paulo");
    private final Object lock = new Object();

    private static final String DEFAULT_CRON_DESBLOQUEIO = "0 40 7 * * MON-FRI";
    private static final String DEFAULT_CRON_BLOQUEIO    = "0 50 16 * * MON-FRI";

    @PostConstruct
    public void iniciarSchedulers() {
        synchronized (lock) {
            if (!schedulerAtivo()) {
                log.warn("[Scheduler] Schedulers DESATIVADOS via banco (SCHEDULER_ATIVO = false)");
                cancelarTarefasSeExistirem();
                return;
            }
            log.info("[Scheduler] Iniciando/agendando tarefas...");
            iniciarDesbloqueio();
            iniciarBloqueio();
        }
    }

    private boolean schedulerAtivo() {
        return parametroRepository.findById("SCHEDULER_ATIVO")
                .map(p -> "true".equalsIgnoreCase(p.getValor()))
                .orElse(false);
    }

    public boolean isAtivo() {
        return schedulerAtivo();
    }

    public void iniciarDesbloqueio() {
        synchronized (lock) {
            if (!schedulerAtivo()) {
                log.warn("[Scheduler] DESBLOQUEIO não iniciado — SCHEDULER_ATIVO = false");
                cancelarSeNaoNulo(desbloqueioFuture, "DESBLOQUEIO");
                return;
            }

            Trigger trigger = buildCronTriggerComFallback("CRON_DESBLOQUEIO", DEFAULT_CRON_DESBLOQUEIO);

            cancelarSeNaoNulo(desbloqueioFuture, "DESBLOQUEIO");
            desbloqueioFuture = scheduler.schedule(() -> {
                if (!ehDiaUtil()) {
                    log.info("[RotinaAD] DESBLOQUEIO ignorado — não é dia útil.");
                    return;
                }
                try {
                    log.info("[RotinaAD] Iniciando DESBLOQUEIO");
                    rotinaService.executarRotinaDesbloqueio();
                    log.info("[RotinaAD] Finalizado DESBLOQUEIO");
                } catch (Exception e) {
                    log.error("[RotinaAD] Erro no DESBLOQUEIO", e);
                }
            }, trigger);

            log.info("[Scheduler] DESBLOQUEIO agendado (timezone={}, cron do banco com fallback)", ZONE);
        }
    }

    public void iniciarBloqueio() {
        synchronized (lock) {
            if (!schedulerAtivo()) {
                log.warn("[Scheduler] BLOQUEIO não iniciado — SCHEDULER_ATIVO = false");
                cancelarSeNaoNulo(bloqueioFuture, "BLOQUEIO");
                return;
            }

            Trigger trigger = buildCronTriggerComFallback("CRON_BLOQUEIO", DEFAULT_CRON_BLOQUEIO);

            cancelarSeNaoNulo(bloqueioFuture, "BLOQUEIO");
            bloqueioFuture = scheduler.schedule(() -> {
                if (!ehDiaUtil()) {
                    log.info("[RotinaAD] BLOQUEIO ignorado — não é dia útil.");
                    return;
                }
                try {
                    log.info("[RotinaAD] Iniciando BLOQUEIO");
                    rotinaService.executarRotinaBloqueio();
                    log.info("[RotinaAD] Finalizado BLOQUEIO");
                } catch (Exception e) {
                    log.error("[RotinaAD] Erro no BLOQUEIO", e);
                }
            }, trigger);

            log.info("[Scheduler] BLOQUEIO agendado (timezone={}, cron do banco com fallback)", ZONE);
        }
    }

    public void atualizarCrons() {
        synchronized (lock) {
            if (!schedulerAtivo()) {
                log.warn("[Scheduler] RELOAD ignorado — SCHEDULER_ATIVO = false. Cancelando tarefas...");
                cancelarTarefasSeExistirem();
                return;
            }
            log.info("[Scheduler] Recarregando crons a partir do banco...");
            iniciarDesbloqueio();
            iniciarBloqueio();
        }
    }

    private void cancelarTarefasSeExistirem() {
        cancelarSeNaoNulo(desbloqueioFuture, "DESBLOQUEIO");
        cancelarSeNaoNulo(bloqueioFuture, "BLOQUEIO");
    }

    private void cancelarSeNaoNulo(ScheduledFuture<?> future, String nome) {
        if (future != null) {
            boolean cancelado = future.cancel(false);
            log.info("[Scheduler] Cancelamento de {}: {}", nome, cancelado ? "OK" : "já cancelado");
        }
    }

    private Trigger buildCronTriggerComFallback(String cronKey, String defaultCron) {
        String cron = parametroRepository.findById(cronKey)
                .map(p -> p.getValor())
                .orElse(defaultCron);

        try {
            return new CronTrigger(cron, ZONE);
        } catch (Exception e) {
            log.error("[Scheduler] Cron inválido para {}='{}'. Usando fallback='{}'. Erro={}",
                    cronKey, cron, defaultCron, e.getMessage());
            return new CronTrigger(defaultCron, ZONE);
        }
    }

    private boolean ehDiaUtil() {
        LocalDate hoje = LocalDate.now(ZONE);
        return calendarioService.isDiaUtil(hoje);
    }
}