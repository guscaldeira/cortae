package com.cortae.cortae.dto;

import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalTime;

@Getter
@Setter
public class HorarioDiaForm {
    
    private boolean aberto;

    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime abertura;

    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime fechamento;
}
