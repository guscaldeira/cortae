package com.cortae.cortae.dto;

import lombok.Getter;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

@Getter
public enum Periodo {
    SEMANA("semana", "Semana"),
    MES("mes", "Mês"),
    ANO("ano", "Ano");

    private final String codigo;
    private final String rotulo;

    Periodo(String codigo, String rotulo) {
        this.codigo = codigo;
        this.rotulo = rotulo;
    }

    public static Periodo de(String codigo) {
        for (Periodo periodo : values()) {
            if (periodo.codigo.equals(codigo)) {
                return periodo;
            }
        }
        return MES;
    }

    public LocalDate inicioDe(LocalDate dia) {
        return switch (this) {
            case SEMANA -> dia.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            case MES -> dia.withDayOfMonth(1);
            case ANO -> dia.withDayOfYear(1);
        };
    }

    public LocalDate somar(LocalDate dia, int quantidade) {
        return switch (this) {
            case SEMANA -> dia.plusWeeks(quantidade);
            case MES -> dia.plusMonths(quantidade);
            case ANO -> dia.plusYears(quantidade);
        };
    }
}
