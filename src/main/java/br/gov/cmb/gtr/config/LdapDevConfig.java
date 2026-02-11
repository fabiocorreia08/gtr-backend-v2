package br.gov.cmb.gtr.config;

import com.unboundid.ldap.listener.InMemoryDirectoryServer;
import com.unboundid.ldap.listener.InMemoryDirectoryServerConfig;
import com.unboundid.ldap.listener.InMemoryListenerConfig;
import com.unboundid.ldif.LDIFReader;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile({"dev", "hlg"})
public class LdapDevConfig {

    @Value("${gtr.ldap.ldif}") // ex.: "/dev-directory.ldif" (no resources)
    private String ldif;

    @Bean(destroyMethod = "shutDown")
    InMemoryDirectoryServer ldapDevServer() throws Exception {
        String baseDn = "DC=casadamoeda,DC=gov,DC=br";

        InMemoryDirectoryServerConfig cfg = new InMemoryDirectoryServerConfig(baseDn);
        cfg.setSchema(null); // relaxa o schema para facilitar testes

        // Overload simples, sem nulls
        cfg.setListenerConfigs(
            InMemoryListenerConfig.createLDAPConfig("default", 1389)
        );

        InMemoryDirectoryServer server = new InMemoryDirectoryServer(cfg);
        server.startListening();

        try (var is = getClass().getResourceAsStream(ldif)) {
            if (is == null) {
                throw new IllegalStateException("LDIF não encontrado no classpath em: " + ldif);
            }
            server.importFromLDIF(true, new LDIFReader(is));
        }

        // Checagem rápida para saber se o LDIF “pegou”
        var result = server.search(baseDn, com.unboundid.ldap.sdk.SearchScope.SUB, "(objectClass=*)", "dn");
        System.out.println("[LDAP-DEV] Porta=" + server.getListenPort() + " BaseDN=" + baseDn +
                " Entradas=" + result.getEntryCount());

        return server;
    }
}