package br.gov.cmb.gtr.schedule;

import br.gov.cmb.gtr.service.RotinaBloqueioDesbloqueioService;
import br.gov.cmb.gtr.service.CalendarioService; // opcional, se você tiver
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;

@Slf4j
@Component
@EnableScheduling
@RequiredArgsConstructor
@ConditionalOnProperty(name = "rotina.conta-ad.enabled", havingValue = "true", matchIfMissing = false)
public class RotinaSchedule {

    private final RotinaBloqueioDesbloqueioService rotinaService;
    private final CalendarioService calendarioService; // se não tiver, remova e ajuste o método ehDiaUtil()

    // 07:40, seg a sex, fuso de SP/RJ   
    //@Scheduled(fixedDelay = 100000)
    //@Scheduled(cron = "0 40 7 * * MON-FRI", zone = "America/Sao_Paulo")
    @Scheduled(cron = "0 44 13 * * MON-FRI", zone = "America/Sao_Paulo")
    public void rotinaDesbloqueio() {
        if (!ehDiaUtil()) {
            log.info("[RotinaAD] Desbloqueio pulado: não é dia útil.");
            return;
        }
        log.info("[RotinaAD] Iniciando DESBLOQUEIO (07:40)");
        rotinaService.executarRotinaDesbloqueio();
        log.info("[RotinaAD] Finalizado DESBLOQUEIO");
    }

    // 16:50, seg a sex, fuso de SP/RJ
    //@Scheduled(fixedDelay = 100000)
    //@Scheduled(cron = "0 50 16 * * MON-FRI", zone = "America/Sao_Paulo")
    //@Scheduled(cron = "0 46 13 * * MON-FRI", zone = "America/Sao_Paulo")
    public void rotinaBloqueio() {
        if (!ehDiaUtil()) {
            log.info("[RotinaAD] Bloqueio pulado: não é dia útil.");
            return;
        }
        log.info("[RotinaAD] Iniciando BLOQUEIO (16:50)");
        rotinaService.executarRotinaBloqueio();
        log.info("[RotinaAD] Finalizado BLOQUEIO");
    }

    private boolean ehDiaUtil() {        
        LocalDate hoje = LocalDate.now(ZoneId.of("America/Sao_Paulo"));
        return calendarioService == null || calendarioService.isDiaUtil(hoje);
    }
}