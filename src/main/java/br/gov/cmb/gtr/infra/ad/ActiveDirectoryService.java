package br.gov.cmb.gtr.infra.ad;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ActiveDirectoryService {

    private final LdapClient ldap; // seu componente de conexão LDAP (injeção)

    /**
     * Atualiza o atributo logonHours de um usuário no Active Directory.
     */
    public void atualizarLogonHours(String matricula, byte[] logonHours) {
        try {
            log.info("[AD] Atualizando logonHours para {}...", matricula);

            ldap.updateAttribute(
                    "sAMAccountName=" + matricula,
                    "logonHours",
                    logonHours
            );

            log.info("[AD] logonHours atualizado com sucesso para {}", matricula);

        } catch (Exception e) {
            log.error("[AD] Erro ao atualizar logonHours para {}: {}", matricula, e.getMessage(), e);
            throw new RuntimeException("Falha ao atualizar logonHours no AD", e);
        }
    }
}