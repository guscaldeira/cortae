package com.cortae.cortae.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AnaliseServico {
    
    private String nome;
    private long quantidade;
    private int percentual;
}
