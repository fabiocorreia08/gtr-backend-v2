package br.gov.cmb.gtr.service;

import java.util.List;

import org.springframework.stereotype.Service;

import br.gov.cmb.gtr.model.Parametro;
import br.gov.cmb.gtr.repository.ParametroRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ParametroService {

    private final ParametroRepository repository;

    public List<Parametro> buscarTodos() {
        return repository.findAll();
    }
    
}

