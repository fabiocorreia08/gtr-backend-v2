package br.gov.cmb.gtr.dto;

import java.util.Arrays;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import br.gov.cmb.gtr.model.AcessoEstendido;
import br.gov.cmb.gtr.repository.AcessoEstendidoRepository;
import br.gov.cmb.gtr.service.JanelaAcessoService;
import br.gov.cmb.gtr.service.LogonHoursGeneratorService;
import br.gov.cmb.gtr.service.LogonHoursService;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ExtraHoursApprovedListener {

    private final AcessoEstendidoRepository acessoRepo;
    private final JanelaAcessoService janelaAcessoService;
    private final LogonHoursGeneratorService generator;
    private final LogonHoursService logonHoursService;

    @EventListener
    public void handle(ExtraHoursApprovedEvent event) {

        // 1. Carrega o acesso estendido
        AcessoEstendido acesso = acessoRepo.findById(event.acessoId())
                .orElseThrow(() -> new RuntimeException("Acesso estendido não encontrado"));

        String matricula = acesso.getMatricula();

        // 2. Calcula a nova janela (7–17 + exceção)
        JanelaAcesso janela = janelaAcessoService.calcularJanelaComExcecao(acesso);

        // 3. Gera o logonHours correspondente
        byte[] novoLogonHours = generator.gerarJanela(
                janela.inicio().getHour(),
                janela.fim().getHour()
        );

        // 4. Busca logonHours atual no AD
        byte[] atual = logonHoursService.buscarLogonHours(matricula);

        // 5. Compara
        if (!Arrays.equals(novoLogonHours, atual)) {

            // 6. Atualiza no AD
            logonHoursService.atualizarLogonHours(matricula, novoLogonHours);

            // 7. Auditoria
            System.out.println("LogonHours atualizado para " + matricula +
                    " devido a acesso estendido ID=" + acesso.getId());

        } else {
            System.out.println("Nenhuma alteração necessária para " + matricula);
        }
    }
}