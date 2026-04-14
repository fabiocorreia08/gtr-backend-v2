package br.gov.cmb.gtr.service;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import br.gov.cmb.gtr.dto.AprovarSolicitacaoRequest;
import br.gov.cmb.gtr.dto.AprovarSolicitacaoResponse;
import br.gov.cmb.gtr.dto.ExtraHoursApprovedEvent;
import br.gov.cmb.gtr.enums.StatusSolicitacaoHoraExtra;
import br.gov.cmb.gtr.model.AcessoEstendido;
import br.gov.cmb.gtr.model.SolicitacaoHoraExtra;
import br.gov.cmb.gtr.repository.AcessoEstendidoRepository;
import br.gov.cmb.gtr.repository.SolicitacaoHoraExtraRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AprovacaoHoraExtraService {

    private final SolicitacaoHoraExtraRepository solicitacaoRepo;
    private final AcessoEstendidoRepository acessoRepo;
    private final ApplicationEventPublisher publisher;

    public AprovarSolicitacaoResponse aprovar(AprovarSolicitacaoRequest req) {

        // 1. Carrega solicitação
        SolicitacaoHoraExtra sol = solicitacaoRepo.findById(req.idSolicitacao())
                .orElseThrow(() -> new RuntimeException("Solicitação não encontrada"));

        // 2. Valida status
        if (sol.getStatus() != StatusSolicitacaoHoraExtra.CRIADA) {
            throw new RuntimeException("Solicitação não está pendente");
        }

        // 3. Atualiza status
        sol.setStatus(StatusSolicitacaoHoraExtra.APROVADA);
        solicitacaoRepo.save(sol);

        // 4. Cria Acesso Estendido
        AcessoEstendido acesso = new AcessoEstendido();
        acesso.setMatricula(sol.getMatricula());
        acesso.setData(sol.getData());
        acesso.setInicio(sol.getInicio());
        acesso.setFim(sol.getFim());
        acesso.setExpirado(false);
        acesso.setIdSolicitacaoOrigem(sol.getId());

        acessoRepo.save(acesso);

        // 5. Dispara evento
        publisher.publishEvent(new ExtraHoursApprovedEvent(acesso.getId()));

        // 6. Retorno
        return new AprovarSolicitacaoResponse(
                sol.getId(),
                acesso.getId(),
                sol.getMatricula(),
                sol.getData(),
                sol.getInicio(),
                sol.getFim(),
                sol.getStatus().name()
        );
    }
}