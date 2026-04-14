package br.gov.cmb.gtr.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.gov.cmb.gtr.model.Parametro;

public interface ParametroRepository extends JpaRepository<Parametro, Long> {

    Optional<Parametro> findByChave(String chave);

    default Optional<String> findValor(String chave) {
        return findByChave(chave).map(Parametro::getValor);
    }

    default Optional<String> findChave(String chave) {
        return findByChave(chave).map(Parametro::getChave);
    }
}