package com.cortae.cortae.dto;

import lombok.Getter;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.IntStream;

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

    public int quantidadeDePontos(LocalDate inicio) {
        return switch (this) {
            case SEMANA -> 7;
            case MES -> inicio.lengthOfMonth();
            case ANO -> 12;
        };
    }

    public int indice(LocalDateTime momento) {
        return switch (this) {
            case SEMANA -> momento.getDayOfWeek().getValue() - 1;
            case MES -> momento.getDayOfMonth() - 1;
            case ANO -> momento.getMonthValue() - 1;
        };
    }

    public List<String> rotulos(LocalDate inicio) {
        return switch (this) {
            case SEMANA -> List.of("Seg", "Ter", "Qua", "Qui", "Sex", "Sáb", "Dom");
            case MES -> IntStream.rangeClosed(1, inicio.lengthOfMonth()).mapToObj(String::valueOf).toList();
            case ANO -> List.of("Jan", "Fev", "Mar", "Abr", "Mai", "Jun", "Jul", "Ago", "Set", "Out", "Nov", "Dez");
        };
    }
}
