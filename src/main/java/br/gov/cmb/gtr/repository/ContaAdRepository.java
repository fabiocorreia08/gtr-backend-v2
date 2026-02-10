package br.gov.cmb.gtr.repository;

import static org.springframework.ldap.query.LdapQueryBuilder.query;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.query.LdapQuery;
import org.springframework.stereotype.Repository;

import br.gov.cmb.gtr.entity.ContaAd;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class ContaAdRepository {

    private final LdapTemplate ldapTemplate;

    public Optional<ContaAd> findByPhysicalDeliveryOfficeName(String matricula) {
        LdapQuery q = query().where("physicalDeliveryOfficeName").is(matricula);
        var list = ldapTemplate.find(q, ContaAd.class);
        return list.stream().findFirst();
    }

    /** Busca em lote (em chunks) para reduzir idas e voltas ao LDAP. */
    public Map<String, ContaAd> findByPhysicalDeliveryOfficeNameIn(Collection<String> matriculas, int chunkSize) {
        if (matriculas == null || matriculas.isEmpty()) return Map.of();
        List<String> all = new ArrayList<>(new LinkedHashSet<>(matriculas));
        Map<String, ContaAd> result = new HashMap<>();
        for (int i = 0; i < all.size(); i += chunkSize) {
            var slice = all.subList(i, Math.min(i + chunkSize, all.size()));
            // Estratégia simples: N consultas individuais. Se precisar, dá para montar um filtro OR grande,
            // mas muitos diretórios limitam tamanho do filtro; por isso, loteie.
            slice.forEach(m -> findByPhysicalDeliveryOfficeName(m).ifPresent(ad -> result.put(m, ad)));
        }
        return result;
    }
}