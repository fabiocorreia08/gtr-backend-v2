package br.gov.cmb.gtr.infra.event;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import br.gov.cmb.gtr.infra.ad.ActiveDirectoryService;
import br.gov.cmb.gtr.infra.logonhours.LogonHoursCalculator;
import br.gov.cmb.gtr.model.AcessoEstendido;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class AcessoEstendidoListener {

    private final LogonHoursCalculator calculator;
    private final ActiveDirectoryService ad;

    @EventListener
    public void onAcessoCriado(AcessoEstendidoCriadoEvent event) {

        AcessoEstendido acesso = event.acesso();

        byte[] logonHours = calculator.gerar(
                acesso.getInicio(),
                acesso.getFim()
        );

        ad.atualizarLogonHours(acesso.getMatricula(), logonHours);
    }
}