package br.gov.cmb.gtr.service;

import java.util.List;

import org.springframework.stereotype.Service;

import br.gov.cmb.gtr.infra.ldap.LdapAccountClient;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LogonHoursService {

    private final LdapAccountClient ldapClient;
    private final LogonHoursGeneratorService generator;

    // 1. Buscar logonHours atual no AD
    public byte[] buscarLogonHours(String matricula) {
        String dn = ldapClient.buscarDnPorMatricula(matricula);

        if (dn == null) {
            throw new IllegalArgumentException("Usuário não encontrado para matrícula: " + matricula);
        }

        return ldapClient.buscarLogonHours(dn);
    }

    // 2. Atualizar logonHours no AD
    public void atualizarLogonHours(String matricula, byte[] hours) {
        String dn = ldapClient.buscarDnPorMatricula(matricula);

        if (dn == null) {
            throw new IllegalArgumentException("Usuário não encontrado para matrícula: " + matricula);
        }

        ldapClient.atualizarLogonHours(dn, hours);
    }

    // 3. Aplicar janela padrão em uma matrícula
    public void aplicarJanelaPadraoPorMatricula(String matricula) {
        byte[] hours = generator.gerarJanela(7, 17);
        atualizarLogonHours(matricula, hours);
    }

    // 4. Aplicar janela padrão em várias matrículas
    public int aplicarJanelaPadraoTodos(List<String> matriculas) {

        int sucesso = 0;

        for (String matricula : matriculas) {
            try {
                aplicarJanelaPadraoPorMatricula(matricula);
                sucesso++;
            } catch (Exception e) {
                System.err.println("Falha ao aplicar logonHours para " + matricula + ": " + e.getMessage());
            }
        }

        return sucesso;
    }
}