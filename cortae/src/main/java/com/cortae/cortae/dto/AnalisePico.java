package com.cortae.cortae.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class AnalisePico {
    
    private List<String> horas;
    private List<String> faixas;
    private List<Linha> linhas;
    private boolean temDados;

    @Getter
    @AllArgsConstructor
    public static class Linha {
        private String rotulo;
        private List<Celula> celulas;
    }

    @Getter
    @AllArgsConstructor
    public static class Celula {
        private long quantidade;
        private int nivel;
    }
}
