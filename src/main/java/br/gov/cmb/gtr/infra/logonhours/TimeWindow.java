package br.gov.cmb.gtr.infra.logonhours;

import lombok.Getter;

@Getter
public class TimeWindow {

    private final int inicio;   // hora inicial (0–23)
    private final int fim;      // hora final (0–23)

    public TimeWindow(int inicio, int fim) {
        if (inicio < 0 || inicio > 23) {
            throw new IllegalArgumentException("Hora inicial inválida: " + inicio);
        }
        if (fim < 0 || fim > 23) {
            throw new IllegalArgumentException("Hora final inválida: " + fim);
        }
        if (fim < inicio) {
            throw new IllegalArgumentException("Hora final não pode ser menor que a inicial");
        }

        this.inicio = inicio;
        this.fim = fim;
    }

    public boolean contem(int hora) {
        return hora >= inicio && hora <= fim;
    }
}