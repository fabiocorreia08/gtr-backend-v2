package br.gov.cmb.gtr.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record JanelaAcesso(LocalDate data, LocalTime inicio, LocalTime fim) {}