package br.gov.cmb.gtr.service;

import br.gov.cmb.gtr.entity.ContaAdAuditoria;
import br.gov.cmb.gtr.repository.ContaAdAuditoriaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuditoriaService {

    private final ContaAdAuditoriaRepository repo;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrar(ContaAdAuditoria aud) {
        repo.save(aud);
    }
}
