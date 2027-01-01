package com.cortae.cortae.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@AllArgsConstructor
public class AnaliseGrafico {
    
    private List<String> rotulos;
    private List<BigDecimal> atual;
    private List<BigDecimal> anterior;
    private boolean temDados;
}
