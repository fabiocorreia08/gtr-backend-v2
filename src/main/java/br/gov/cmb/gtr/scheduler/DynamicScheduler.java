package br.gov.cmb.gtr.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.support.CronTrigger;
import org.springframework.stereotype.Service;

import java.time.ZoneId;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class DynamicScheduler {

    private final TaskScheduler scheduler;

    // Armazena os agendamentos ativos por chave
    private final Map<String, ScheduledFuture<?>> futures = new ConcurrentHashMap<>();
   
    public void schedule(String id, String cron, Runnable task, ZoneId zone) {
        cancel(id); // garante idempotência
        ScheduledFuture<?> future = scheduler.schedule(task, new CronTrigger(cron, zone));
        futures.put(id, future);
        log.info("[DynamicScheduler] agendado id='{}' cron='{}' zone={}", id, cron, zone);
    }
  
    public void reschedule(String id, String cron, Runnable task, ZoneId zone) {
        schedule(id, cron, task, zone);
        // O log já é feito em schedule()
    }

    /**
     * Cancela o job, se existir.
     */
    public void cancel(String id) {
        ScheduledFuture<?> future = futures.remove(id);
        if (future != null) {
            boolean ok = future.cancel(false); // false = não interrompe se já estiver executando
            log.info("[DynamicScheduler] cancelado id='{}' ok={}", id, ok);
        }
    }

    /**
     * (Opcional) Saber se um job está agendado.
     */
    public boolean exists(String id) {
        return futures.containsKey(id);
    }
}