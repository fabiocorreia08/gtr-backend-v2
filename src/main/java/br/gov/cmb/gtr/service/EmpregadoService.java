package br.gov.cmb.gtr.service;

import java.util.List;

import org.springframework.stereotype.Service;

import br.gov.cmb.gtr.entity.Empregado;
import br.gov.cmb.gtr.enums.SituacaoEmpregado;
import br.gov.cmb.gtr.repository.EmpregadoRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmpregadoService {

    private final EmpregadoRepository repository;
 
    public List<Empregado> buscarTodos() {
        return repository.findAll();        
    }
    
    public boolean isFerias(String matricula) {
        return repository.existsByMatriculaAndSituacao(matricula, SituacaoEmpregado.Ferias);
    }
    
}