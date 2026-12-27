package com.cortae.cortae.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class BarbeariaForm {
    
    @NotBlank(message = "Informe o nome da barbearia.")
    @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres.")
    private String nomeBarbearia;

    @NotNull(message = "Informe um telefone válido, ex: (71) 99876-5432.")
    @Pattern(regexp = "^(\\(\\d{2}\\)\\s?|\\d{2}\\s?)\\d{4,5}-?\\d{4}$", message = "Informe um telefone válido, ex: (71) 99876-5432.")
    private String telefone;

    @NotNull(message = "Informe um CEP válido, ex: 40000-000.")
    @Pattern(regexp = "^\\d{5}-?\\d{3}$", message = "Informe um CEP válido, ex: 40000-000.")
    private String cep;

    @NotBlank(message = "Informe a rua ou avenida.")
    @Size(max = 120, message = "A rua deve ter no máximo 120 caracteres.")
    private String rua;

    @NotBlank(message = "Informe o número.")
    @Size(max = 20, message = "O número deve ter no máximo 20 caracteres.")
    private String numero;

    @NotBlank(message = "Informe o bairro.")
    @Size(max = 80, message = "O bairro deve ter no máximo 80 caracteres.")
    private String bairro;

    @NotBlank(message = "Informe a cidade.")
    @Size(max = 80, message = "A cidade deve ter no máximo 80 caracteres.")
    private String cidade;

    @NotNull(message = "Informe a UF com 2 letras, ex: BA.")
    @Pattern(regexp = "^[A-Za-z]{2}$", message = "Informe a UF com 2 letras, ex: BA.")
    private String estado;

    @NotBlank(message = "Informe o horário de funcionamento.")
    @Size(max = 120, message = "O horário deve ter no máximo 120 caracteres.")
    private String horarioFuncionamento;

    @Size(max = 250, message = "A descrição deve ter no máximo 250 caracteres.")
    private String descricao;
}
