package br.gov.cmb.gtr.service;

import java.time.DayOfWeek;
import java.time.LocalDate;

import org.springframework.stereotype.Service;

import br.gov.cmb.gtr.repository.FeriadoRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CalendarioService {
    
    private final FeriadoRepository repository;

    public boolean isFeriado(LocalDate data) {
        return repository.existsByData(data);
    }

    public boolean isFinalDeSemana(LocalDate data) {
        DayOfWeek dia = data.getDayOfWeek();
        return dia == DayOfWeek.SATURDAY || dia == DayOfWeek.SUNDAY;
    }

    public boolean isDiaUtil(LocalDate data) {
        return !isFinalDeSemana(data) && !isFeriado(data);
    }
}