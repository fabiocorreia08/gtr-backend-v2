package br.gov.cmb.gtr.service;

import br.gov.cmb.gtr.dto.ContaADDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.ldap.core.DirContextOperations;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.core.support.AbstractContextMapper;
import org.springframework.ldap.filter.AndFilter;
import org.springframework.ldap.filter.EqualsFilter;
import org.springframework.ldap.filter.NotFilter;
import org.springframework.ldap.filter.OrFilter;
import org.springframework.ldap.query.LdapQuery;
import org.springframework.ldap.query.LdapQueryBuilder;
import org.springframework.ldap.query.SearchScope;
import org.springframework.stereotype.Service;

import javax.naming.Name;
import java.util.*;
import java.util.function.IntUnaryOperator;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ContaADService {

    private final LdapTemplate ldapTemplate;

    // Bit "conta desabilitada" no AD
    private static final int UF_ACCOUNTDISABLE = 0x0002;

    // Tamanho do chunk para montar OR filters grandes (evita filtros gigantes)
    private static final int OR_BATCH_SIZE = 50;

    /** BLOQUEAR (desabilitar) várias contas por lista de matrículas (physicalDeliveryOfficeName). */
    public List<ContaADDTO> bloquearPorMatriculasOffice(List<String> matriculas) {
        return alterarEmLotePorMatriculasOffice(matriculas, true);
    }

    /** DESBLOQUEAR (habilitar) várias contas por lista de matrículas (physicalDeliveryOfficeName). */
    public List<ContaADDTO> desbloquearPorMatriculasOffice(List<String> matriculas) {
        return alterarEmLotePorMatriculasOffice(matriculas, false);
    }

    // ============================
    // Núcleo do lote (com OR filter e toggle de bit)
    // ============================

    private List<ContaADDTO> alterarEmLotePorMatriculasOffice(List<String> matriculas, boolean bloquear) {
        // 1) Normaliza: trim, remove nulos/vazios, remove duplicados mantendo ordem
        LinkedHashSet<String> norm = normalizarMatriculas(matriculas);
        if (norm.isEmpty()) return List.of();

        List<ContaADDTO> atualizadas = new ArrayList<>();
        List<String> list = new ArrayList<>(norm);

        // 2) Processa em chunks para montar OR filter (evita filtros enormes)
        for (int i = 0; i < list.size(); i += OR_BATCH_SIZE) {
            List<String> chunk = list.subList(i, Math.min(i + OR_BATCH_SIZE, list.size()));

            // (objectClass=user) AND NOT(objectClass=computer) AND (office=mat1 OR office=mat2 OR ...)
            AndFilter base = new AndFilter();
            base.and(new EqualsFilter("objectClass", "user"));
            base.and(new NotFilter(new EqualsFilter("objectClass", "computer")));

            OrFilter or = new OrFilter();
            for (String m : chunk) {
                or.or(new EqualsFilter("physicalDeliveryOfficeName", m));
            }
            base.and(or);

            LdapQuery query = LdapQueryBuilder.query()
                    .searchScope(SearchScope.SUBTREE)
                    .filter(base);

            // 3) Busca contextos (para pegar DN e atributos)
            List<DirContextOperations> ctxs = ldapTemplate.search(query, CTX_MAPPER);
            if (ctxs.isEmpty()) continue;

            // 4) Aplica read-modify-write do bit ACCOUNTDISABLE
            for (DirContextOperations ctx : ctxs) {
                aplicarToggleNoUac(ctx.getDn(), bloquear ? this::disableBits : this::enableBits);

                // Recarrega o contexto depois de gravar para retornar o estado atual
                DirContextOperations refreshed = ldapTemplate.lookupContext(ctx.getDn());
                atualizadas.add(mapToDto(refreshed));
            }
        }

        return atualizadas;
    }

    // ============================
    // Helpers
    // ============================

    /** Mapper que devolve o próprio contexto (para ler DN e atributos). */
    private static final AbstractContextMapper<DirContextOperations> CTX_MAPPER =
            new AbstractContextMapper<DirContextOperations>() {
                @Override
                protected DirContextOperations doMapFromContext(DirContextOperations ctx) {
                    return ctx;
                }
            };

    /** Liga apenas o bit ACCOUNTDISABLE, preservando os demais. */
    private int disableBits(int atual) { return (atual | UF_ACCOUNTDISABLE); }

    /** Desliga apenas o bit ACCOUNTDISABLE, preservando os demais. */
    private int enableBits (int atual) { return (atual & ~UF_ACCOUNTDISABLE); }

    /** Aplica a função no UAC e grava no AD (read-modify-write). */
    private int aplicarToggleNoUac(Name dn, IntUnaryOperator updater) {
        DirContextOperations ctx = ldapTemplate.lookupContext(dn);
        int atual = parseIntSafe(ctx.getStringAttribute("userAccountControl"));
        int novo  = updater.applyAsInt(atual);
        ctx.setAttributeValue("userAccountControl", String.valueOf(novo));  // gravar como Integer
        ldapTemplate.modifyAttributes(ctx);
        return novo;
    }

    private static LinkedHashSet<String> normalizarMatriculas(List<String> ins) {
        if (ins == null) return new LinkedHashSet<>();
        return ins.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private static int parseIntSafe(String s) {
        try { return (s == null || s.isBlank()) ? 0 : Integer.parseInt(s); }
        catch (NumberFormatException e) { return 0; }
    }

    private static String firstNonBlank(String... vals) {
        for (String v : vals) if (v != null && !v.isBlank()) return v;
        return null;
    }

    private static ContaADDTO mapToDto(DirContextOperations ctx) {
        String fullName   = firstNonBlank(ctx.getStringAttribute("cn"), ctx.getStringAttribute("displayName"));
        String uacStr     = String.valueOf(parseIntSafe(ctx.getStringAttribute("userAccountControl")));
        String office     = ctx.getStringAttribute("physicalDeliveryOfficeName");
        String desc       = ctx.getStringAttribute("description");
        String sam        = ctx.getStringAttribute("sAMAccountName");
        return new ContaADDTO(fullName, uacStr, office, desc, sam);
    }
}