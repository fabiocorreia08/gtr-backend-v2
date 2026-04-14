package br.gov.cmb.gtr.scheduler;

import java.time.LocalDate;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import br.gov.cmb.gtr.model.AcessoEstendido;
import br.gov.cmb.gtr.repository.AcessoEstendidoRepository;
import br.gov.cmb.gtr.service.LogonHoursGeneratorService;
import br.gov.cmb.gtr.service.LogonHoursService;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class AcessoEstendidoScheduler {

    private final AcessoEstendidoRepository acessoRepo;
    private final LogonHoursService logonHoursService;
    private final LogonHoursGeneratorService generator;

    @Scheduled(cron = "0 50 18 * * *") // executa todo dia à meia-noite
    public void resetarAcessosExpirados() {

        LocalDate hoje = LocalDate.now();
        LocalDate ontem = hoje.minusDays(1);

        // 1. Busca acessos estendidos ainda ativos
        List<AcessoEstendido> acessos = acessoRepo.findByExpiradoFalse();

        for (AcessoEstendido acesso : acessos) {

            // 2. Se o acesso era para ontem, ele expirou
            if (acesso.getData().isEqual(ontem)) {

                String matricula = acesso.getMatricula();

                // 3. Gera janela padrão 7–17
                byte[] padrao = generator.gerarJanela(7, 17);

                // 4. Atualiza no AD
                logonHoursService.atualizarLogonHours(matricula, padrao);

                // 5. Marca como expirado
                acesso.setExpirado(true);
                acessoRepo.save(acesso);

                System.out.println("Acesso estendido expirado para " + matricula);
            }
        }
    }
}