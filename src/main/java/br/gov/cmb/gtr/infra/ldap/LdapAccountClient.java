package br.gov.cmb.gtr.infra.ldap;

import java.util.List;

import javax.naming.Name;
import javax.naming.directory.BasicAttribute;
import javax.naming.directory.DirContext;
import javax.naming.directory.ModificationItem;

import org.springframework.ldap.core.DirContextOperations;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.core.support.AbstractContextMapper;
import org.springframework.ldap.filter.AndFilter;
import org.springframework.ldap.filter.EqualsFilter;
import org.springframework.ldap.filter.NotFilter;
import org.springframework.ldap.query.LdapQuery;
import org.springframework.ldap.query.LdapQueryBuilder;
import org.springframework.ldap.query.SearchScope;
import org.springframework.ldap.support.LdapUtils;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class LdapAccountClient {

	private final LdapTemplate ldap;

	private static final AbstractContextMapper<DirContextOperations> CTX = new AbstractContextMapper<>() {
		@Override
		protected DirContextOperations doMapFromContext(DirContextOperations ctx) {
			return ctx;
		}
	};

	// ---------------------------------------------------------
	// 1. Buscar DN por matrícula
	// ---------------------------------------------------------
	public String buscarDnPorMatricula(String matricula) {
		AndFilter filter = new AndFilter();
		filter.and(new EqualsFilter("objectClass", "user"));
		filter.and(new NotFilter(new EqualsFilter("objectClass", "computer")));
		filter.and(new EqualsFilter("physicalDeliveryOfficeName", matricula));

		LdapQuery query = LdapQueryBuilder.query().searchScope(SearchScope.SUBTREE).filter(filter);

		List<DirContextOperations> list = ldap.search(query, CTX);

		if (list.isEmpty()) {
			return null;
		}

		return list.get(0).getDn().toString();
	}

	// ---------------------------------------------------------
	// 2. Buscar logonHours
	// ---------------------------------------------------------
	public byte[] buscarLogonHours(String dn) {
		try {
			DirContextOperations ctx = ldap.lookupContext(dn);
			return ctx.getObjectAttribute("logonHours") != null ? (byte[]) ctx.getObjectAttribute("logonHours")
					: new byte[21]; // se não existir, retorna tudo bloqueado
		} catch (Exception e) {
			throw new RuntimeException("Erro ao buscar logonHours para DN=" + dn, e);
		}
	}

	// ---------------------------------------------------------
	// 3. Atualizar logonHours
	// ---------------------------------------------------------
	public void atualizarLogonHours(String dn, byte[] logonHours) {
		try {
			Name name = LdapUtils.newLdapName(dn);

			ModificationItem[] mods = new ModificationItem[] {
					new ModificationItem(DirContext.REPLACE_ATTRIBUTE, new BasicAttribute("logonHours", logonHours)) };

			ldap.modifyAttributes(name, mods);

		} catch (Exception e) {
			throw new RuntimeException("Erro ao atualizar logonHours para DN=" + dn, e);
		}
	}
}