package br.gov.cmb.gtr.service;

import java.time.LocalDate;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import br.gov.cmb.gtr.dto.CriarSolicitacaoHoraExtraRequest;
import br.gov.cmb.gtr.dto.CriarSolicitacaoHoraExtraResponse;
import br.gov.cmb.gtr.enums.StatusSolicitacaoHoraExtra;
import br.gov.cmb.gtr.infra.event.AcessoEstendidoCriadoEvent;
import br.gov.cmb.gtr.model.AcessoEstendido;
import br.gov.cmb.gtr.model.SolicitacaoHoraExtra;
import br.gov.cmb.gtr.repository.SolicitacaoHoraExtraRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SolicitacaoHoraExtraService {

    private final SolicitacaoHoraExtraRepository solicitacaoHoraExtraRepository;
    private final AcessoEstendidoService acessos;
    private final ApplicationEventPublisher publisher;
    
    public CriarSolicitacaoHoraExtraResponse criar(CriarSolicitacaoHoraExtraRequest req) {

        SolicitacaoHoraExtra s = new SolicitacaoHoraExtra();
        s.setMatricula(req.matricula());
        s.setData(req.data());
        s.setInicio(req.inicio());
        s.setFim(req.fim());
        s.setJustificativa(req.justificativa());
        s.setStatus(StatusSolicitacaoHoraExtra.CRIADA);

        SolicitacaoHoraExtra salvo = solicitacaoHoraExtraRepository.save(s);

        return new CriarSolicitacaoHoraExtraResponse(
                salvo.getId(),
                salvo.getMatricula(),
                salvo.getData(),
                salvo.getInicio(),
                salvo.getFim(),
                salvo.getStatus().name()
        );
    }


    public SolicitacaoHoraExtra aprovar(Long idSolicitacao) {

        SolicitacaoHoraExtra s = solicitacaoHoraExtraRepository.findById(idSolicitacao)
                .orElseThrow(() -> new RuntimeException("Solicitação não encontrada"));

        if (!s.getStatus().equals("PENDENTE")) {
            throw new RuntimeException("Solicitação não está pendente");
        }
                
        solicitacaoHoraExtraRepository.save(s);

        AcessoEstendido acesso = acessos.criarAcessoEstendido(s);

        publisher.publishEvent(new AcessoEstendidoCriadoEvent(acesso));

        return s;
    }
}