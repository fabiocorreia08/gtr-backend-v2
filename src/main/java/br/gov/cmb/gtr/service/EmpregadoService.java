package br.gov.cmb.gtr.service;

import java.util.List;

import org.springframework.stereotype.Service;

import br.gov.cmb.gtr.model.Empregado;
import br.gov.cmb.gtr.repository.EmpregadoRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmpregadoService {

	private final EmpregadoRepository repository;

    public List<Empregado> buscarTodos() {
        return repository.findAll();
    }

    
}