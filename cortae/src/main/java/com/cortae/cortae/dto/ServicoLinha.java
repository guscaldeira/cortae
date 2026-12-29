package com.cortae.cortae.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class ServicoLinha {
    
    private final Long id;
    private final String nome;
    private final String duracao;
    private final BigDecimal preco;
}
