package com.cortae.cortae.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ServicoForm {

    @NotBlank(message = "Informe o nome do serviço.")
    @Size(min = 2, max = 100, message = "O nome deve ter entre 2 e 100 caracteres.")
    private String nome;

    @NotNull(message = "Informe o preço do serviço.")
    @DecimalMin(value = "0.01", message = "O preço deve ser maior que zero.")
    @Digits(integer = 6, fraction = 2, message = "Informe um preço válido, com até 2 casas decimais.")
    private BigDecimal preco;

    @NotNull(message = "Informe a duração em minutos.")
    @Min(value = 5, message = "A duração mínima é de 5 minutos.")
    @Max(value = 480, message = "A duração máxima é de 480 minutos.")
    private Integer duracaoMinutos;

    public void setNome(String nome) {
        this.nome = nome == null ? null : nome.trim();
    }
    
}
