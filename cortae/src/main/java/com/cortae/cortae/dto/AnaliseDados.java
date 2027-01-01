package com.cortae.cortae.dto;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@AllArgsConstructor
public class AnaliseDados {
    
    private Periodo periodo;
    private BigDecimal faturamento;
    private BigDecimal variacaoFaturamento;
    private BigDecimal ticketMedio;
    private BigDecimal variacaoTicket;
    private long novosClientes;
    private BigDecimal variacaoClientes;
    private List<AnaliseServico> servicos;
    private List<AnaliseBarbeiro> barbeiros;
    private AnaliseGrafico grafico;
    private AnalisePico pico;
}
