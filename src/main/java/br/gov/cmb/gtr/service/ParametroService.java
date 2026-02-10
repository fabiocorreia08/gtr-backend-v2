package br.gov.cmb.gtr.service;

import br.gov.cmb.gtr.repository.ParametroRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ParametroService {

    private final ParametroRepository repo;

    public boolean getBoolean(String chave, boolean defaultValue) {
        return repo.findValor(chave).map(Boolean::parseBoolean).orElse(defaultValue);
    }

    public String getString(String chave, String defaultValue) {
        return repo.findValor(chave).orElse(defaultValue);
    }
}

