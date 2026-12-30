package com.cortae.cortae.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class CustomizacaoForm {
    
    @NotBlank(message = "Informe o nome da barbearia.")
    @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres.")
    private String nomeBarbearia;

    @Size(max = 150, message = "O slogan deve ter no máximo 150 caracteres.")
    private String slogan;

    @Valid
    private List<HorarioDiaForm> horarios = new ArrayList<>();

    public void setNomeBarbearia(String nomeBarbearia) {
        this.nomeBarbearia = nomeBarbearia == null ? null : nomeBarbearia.trim();
    }

    public void setSlogan(String slogan) {
        this.slogan = slogan == null ? null : slogan.trim();
    }
}
