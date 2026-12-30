package com.cortae.cortae.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class AgendaColuna {
    
    private final String nome;
    private final String cargo;
    private final List<AgendaBloco> blocos;
}
