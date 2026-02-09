package br.gov.cmb.gtr.repository;

import br.gov.cmb.gtr.entity.Parametro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ParametroRepository extends JpaRepository<Parametro, String> {

    // O JpaRepository já traz findById(String chave), save, etc.
    // Se quiser um helper de leitura por chave:
    default Optional<String> findValor(String chave) {
        return findById(chave).map(Parametro::getValor);
    }
}