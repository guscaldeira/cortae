package com.cortae.cortae.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
public class ClienteForm {
    
    @NotBlank(message = "Informe o nome do cliente.")
    @Size(min = 3, max = 100, message = "O nome deve ter entre 3 e 100 caracteres.")
    private String nome;

    @NotNull(message = "Informe um telefone válido, ex: (71) 99876-5432.")
    @Pattern(regexp = "^(\\(\\d{2}\\)\\s?|\\d{2}\\s?)\\d{4,5}-?\\d{4}$", message = "Informe um telefone válido, ex: (71) 99876-5432.")
    private String telefone;

    @Email(message = "Informe um e-mail válido.")
    @Size(max = 150, message = "O e-mail deve ter no máximo 150 caracteres.")
    private String email;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Past(message = "A data de nascimento deve estar no passado.")
    private LocalDate dataNascimento;

    private Long barbeiroPreferidoId;

    private List<Long> servicosIds = new ArrayList<>();

    @Size(max = 500, message = "As observações devem ter no máximo 500 caracteres.")
    private String observacoes;

    public void setNome(String nome) {
        this.nome = nome == null ? null : nome.trim();
    }
}
