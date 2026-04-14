package br.gov.cmb.gtr.infra.logonhours;

import org.springframework.stereotype.Component;

@Component
public class LogonHoursBuilder {

    private boolean diasUteis;
    private int inicio;
    private int fim;

    public LogonHoursBuilder diasUteis() {
        this.diasUteis = true;
        return this;
    }

    public LogonHoursBuilder janela(int inicio, int fim) {
        this.inicio = inicio;
        this.fim = fim;
        return this;
    }

    public byte[] build() {
        byte[] bytes = new byte[21];

        int dIni = diasUteis ? 1 : 0;
        int dFim = diasUteis ? 5 : 6;

        for (int dia = dIni; dia <= dFim; dia++) {
            for (int h = inicio; h < fim; h++) {
                int bit = dia * 24 + h;
                int bIndex = bit / 8;
                int bitInByte = bit % 8;
                bytes[bIndex] |= (byte) (1 << bitInByte);
            }
        }

        reset();
        return bytes;
    }

    private void reset() {
        diasUteis = false;
        inicio = 0;
        fim = 0;
    }
}