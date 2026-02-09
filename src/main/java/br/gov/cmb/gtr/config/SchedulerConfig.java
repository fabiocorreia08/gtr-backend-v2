package br.gov.cmb.gtr.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

@Configuration
public class SchedulerConfig {

    @Bean
    public ThreadPoolTaskScheduler taskScheduler() {
        ThreadPoolTaskScheduler t = new ThreadPoolTaskScheduler();
        t.setPoolSize(2); // ajuste conforme a carga (2 é suficiente para 2 jobs/dia)
        t.setThreadNamePrefix("gtr-scheduler-");
        t.setRemoveOnCancelPolicy(true); // libera recursos quando cancelamos/agendas novamente
        t.setWaitForTasksToCompleteOnShutdown(true);
        t.setAwaitTerminationSeconds(15);
        // Se preferir SLF4J aqui, injete um logger ou use um Handler dedicado
        t.setErrorHandler(ex -> System.err.println("[Scheduler] Erro não tratado em tarefa agendada: " + ex));
        return t;
    }
}