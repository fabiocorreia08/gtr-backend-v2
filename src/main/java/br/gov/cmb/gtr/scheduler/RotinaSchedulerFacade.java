package br.gov.cmb.gtr.scheduler;

import java.time.ZoneId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import br.gov.cmb.gtr.repository.ParametroRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class RotinaSchedulerFacade {

    private final DynamicScheduler dynamic;
    private final RotinaScheduler rotina;
    private final ParametroRepository parametros;

    @Value("${app.timezone:America/Sao_Paulo}")
    private String timezone;

    // (Opcional) Kill switch por propriedade, sem condicionar o bean:
    @Value("${rotina.conta-ad.enabled:true}")
    private boolean featureEnabled; // padrão ligado; em PRD controle pelo banco

    // IDs dos jobs
    public static final String JOB_DESB = "job-desbloqueio";
    public static final String JOB_BLOQ = "job-bloqueio";

    // Chaves no banco
    public static final String KEY_ATIVO      = "SCHEDULER_ATIVO";
    public static final String KEY_CRON_DESB  = "CRON_DESBLOQUEIO";
    public static final String KEY_CRON_BLOQ  = "CRON_BLOQUEIO";

    // Defaults (Spring cron: seg min hora dia mês diaSemana)
    public static final String DEFAULT_CRON_DESB = "0 40 7 * * MON-FRI";
    public static final String DEFAULT_CRON_BLOQ = "0 50 16 * * MON-FRI";

    @PostConstruct
    public void iniciar() {
        if (!featureEnabled) {
            log.info("[Scheduler] Desativado por propriedade (rotina.conta-ad.enabled=false). Nenhum job será agendado.");
            // garante que nada fique agendado caso tenha sido agendado antes
            dynamic.cancel(JOB_DESB);
            dynamic.cancel(JOB_BLOQ);
            return;
        }
        atualizarCrons();
    }

    /**
     * Reagenda os jobs com base nos parâmetros atuais do banco.
     * - Se SCHEDULER_ATIVO=false: cancela ambos.
     * - Se true: (re)agenda com os cron atuais (ou defaults).
     * Idempotente: chamar várias vezes mantém o mesmo estado final.
     */
    public void atualizarCrons() {
        if (!featureEnabled) {
            log.info("[Scheduler] Propriedade global desativada. Cancelando jobs.");
            dynamic.cancel(JOB_DESB);
            dynamic.cancel(JOB_BLOQ);
            return;
        }

        boolean ativo = parametros.findValor(KEY_ATIVO)
                .map(Boolean::parseBoolean)
                .orElse(true); // 👉 agora pode ser 'true' por padrão, já que fora de PRD não há risco

        ZoneId zone = ZoneId.of(timezone);

        if (!ativo) {
            log.info("[Scheduler] Inativo no banco ({}=false). Cancelando jobs.", KEY_ATIVO);
            dynamic.cancel(JOB_DESB);
            dynamic.cancel(JOB_BLOQ);
            return;
        }

        String cronDesb = parametros.findValor(KEY_CRON_DESB).orElse(DEFAULT_CRON_DESB);
        String cronBloq = parametros.findValor(KEY_CRON_BLOQ).orElse(DEFAULT_CRON_BLOQ);

        log.info("[Scheduler] Ativo. Reagendando: DESB='{}' | BLOQ='{}' | zone={}", cronDesb, cronBloq, timezone);

        dynamic.reschedule(JOB_DESB, cronDesb, rotina::rotinaDesbloqueio, zone);
        dynamic.reschedule(JOB_BLOQ, cronBloq,   rotina::rotinaBloqueio,   zone);
    }
}