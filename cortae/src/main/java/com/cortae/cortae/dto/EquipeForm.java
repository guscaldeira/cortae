package com.cortae.cortae.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class EquipeForm {
    
    @NotBlank(message = "Informe o nome do membro.")
    @Size(min = 3, max = 100, message = "O nome deve ter entre 3 e 100 caracteres.")
    private String nome;

    @NotBlank(message = "Informe o cargo.")
    @Size(max = 100, message = "O cargo deve ter no máximo 100 caracteres.")
    private String cargo;

    @Size(max = 150, message = "A especialidade deve ter no máximo 150 caracteres.")
    private String especialidade;

    public void setNome(String nome) {
        this.nome = nome == null ? null : nome.trim();
    }

    public void setCargo(String cargo) {
        this.cargo = cargo == null ? null : cargo.trim();
    }

    public void setEspecialidade(String especialidade) {
        this.especialidade = especialidade == null ? null : especialidade.trim();
    }
}
