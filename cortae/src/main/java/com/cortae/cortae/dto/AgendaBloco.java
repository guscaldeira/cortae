package com.cortae.cortae.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AgendaBloco {
    
    private final Long id;
    private final String cliente;
    private final String servico;
    private final String horario;
    private final String classeStatus;
    private final int topoPx;
    private final int alturaPx;
    private final boolean podeConcluir;
}
