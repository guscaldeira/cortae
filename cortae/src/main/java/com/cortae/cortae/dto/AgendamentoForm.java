package com.cortae.cortae.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
public class AgendamentoForm {
    
    @NotNull(message = "Selecione um cliente.")
    private Long clienteId;

    @NotNull(message = "Selecione um barbeiro.")
    private Long barbeiroId;

    @NotNull(message = "Selecione um serviço.")
    private Long servicoId;

    @NotNull(message = "Informe a data.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate data;

    @NotNull(message = "Informe o horário.")
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime hora;
}
