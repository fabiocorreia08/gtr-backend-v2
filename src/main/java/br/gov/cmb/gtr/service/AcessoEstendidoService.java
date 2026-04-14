package br.gov.cmb.gtr.service;

import org.springframework.stereotype.Service;

import br.gov.cmb.gtr.model.AcessoEstendido;
import br.gov.cmb.gtr.model.SolicitacaoHoraExtra;
import br.gov.cmb.gtr.repository.AcessoEstendidoRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AcessoEstendidoService {

    private final AcessoEstendidoRepository repository;

    public AcessoEstendido criarAcessoEstendido(SolicitacaoHoraExtra s) {

        AcessoEstendido acesso = new AcessoEstendido();
        acesso.setMatricula(s.getMatricula());
        acesso.setData(s.getData());
        acesso.setInicio(s.getInicio());
        acesso.setFim(s.getFim());
        acesso.setExpirado(false);
        acesso.setIdSolicitacaoOrigem(s.getId());

        return repository.save(acesso);
    }
}