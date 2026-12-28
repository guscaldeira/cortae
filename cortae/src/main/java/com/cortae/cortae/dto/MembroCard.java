package com.cortae.cortae.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class MembroCard {
    
    private final Long id;
    private final String nome;
    private final String iniciais;
    private final String cargo;
    private final String especialidade;
    private final Double avaliacao;
    private final boolean ativo;
}
