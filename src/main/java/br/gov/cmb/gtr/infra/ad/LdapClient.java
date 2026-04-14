package br.gov.cmb.gtr.infra.ad;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.support.LdapNameBuilder;
import org.springframework.stereotype.Component;

import javax.naming.Name;

@Slf4j
@Component
@RequiredArgsConstructor
public class LdapClient {

    private final LdapTemplate ldapTemplate;

    public void updateAttribute(String userDn, String attribute, byte[] value) {
        try {
            Name dn = LdapNameBuilder.newInstance(userDn).build();

            ldapTemplate.modifyAttributes(
                    dn,
                    new javax.naming.directory.ModificationItem[]{
                            new javax.naming.directory.ModificationItem(
                                    javax.naming.directory.DirContext.REPLACE_ATTRIBUTE,
                                    new javax.naming.directory.BasicAttribute(attribute, value)
                            )
                    }
            );

        } catch (Exception e) {
            log.error("[LDAP] Erro ao atualizar atributo {} para {}: {}", attribute, userDn, e.getMessage(), e);
            throw new RuntimeException("Erro ao atualizar atributo no AD", e);
        }
    }
}