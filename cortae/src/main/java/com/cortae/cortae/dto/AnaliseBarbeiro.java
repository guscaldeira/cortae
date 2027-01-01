package com.cortae.cortae.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class AnaliseBarbeiro {
    
    private String nome;
    private String iniciais;
    private long atendimentos;
    private BigDecimal faturamento;
    private int percentual;
}
