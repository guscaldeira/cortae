package com.cortae.cortae.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class ClienteLinha {
    
    private final Long id;
    private final String nome;
    private final String iniciais;
    private final String telefone;
    private final LocalDateTime ultimaVisita;
    private final long totalVisitas;
    private final BigDecimal valorTotal;
    private final String barbeiroPreferido;
    private final boolean ativo;
}
