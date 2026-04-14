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

    public Parametro alterarParametro(String chave, Parametro parametroAtualizado) {

        Parametro parametro = repository.findByChave(chave)
                .orElseThrow(() -> new RuntimeException("Parâmetro não encontrado: " + chave));

        parametro.setValor(parametroAtualizado.getValor());

        return repository.save(parametro);
    }

    public boolean getBoolean(String chave, boolean defaultValue) {
        return repository.findValor(chave)
                .map(Boolean::parseBoolean)
                .orElse(defaultValue);
    }

    public String getString(String chave, String defaultValue) {
        return repository.findValor(chave)
                .orElse(defaultValue);
    }
}

