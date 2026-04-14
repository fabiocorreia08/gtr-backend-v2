package br.gov.cmb.gtr.service;

import java.time.LocalTime;

import org.springframework.stereotype.Service;

import br.gov.cmb.gtr.dto.JanelaAcesso;
import br.gov.cmb.gtr.model.AcessoEstendido;

@Service
public class JanelaAcessoService {

    private static final LocalTime PADRAO_INICIO = LocalTime.of(7, 0);
    private static final LocalTime PADRAO_FIM = LocalTime.of(17, 0);

    public JanelaAcesso calcularJanelaComExcecao(AcessoEstendido acesso) {

        LocalTime inicio = PADRAO_INICIO;
        LocalTime fim = PADRAO_FIM;

        // Se a exceção estende o horário
        if (acesso.getFim().isAfter(fim)) {
            fim = acesso.getFim();
        }

        return new JanelaAcesso(acesso.getData(), inicio, fim);
    }
}