package com.cortae.cortae.controller;

import com.cortae.cortae.dto.BarbeariaForm;
import com.cortae.cortae.model.Barbearia;
import com.cortae.cortae.security.UsuarioDetails;
import com.cortae.cortae.service.BarbeariaService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class OnboardingController {

    private final BarbeariaService barbeariaService;

    public OnboardingController(BarbeariaService barbeariaService) {
        this.barbeariaService = barbeariaService;
    }

    @GetMapping("/pos-login")
    public String posLogin(@AuthenticationPrincipal UsuarioDetails detalhes) {
        if (usuarioTemBarbearia(detalhes)) {
            return "redirect:/dashboard";
        }
        return "redirect:/onboarding/barbearia";
    }

    @GetMapping("/onboarding/barbearia")
    public String mostrarFormulario(@AuthenticationPrincipal UsuarioDetails detalhes, Model model) {
        if (usuarioTemBarbearia(detalhes)) {
            return "redirect:/dashboard";
        }
        model.addAttribute("barbeariaForm", new BarbeariaForm());
        return "onboarding-barbearia";
    }

    @PostMapping("/onboarding/barbearia")
    public String processarFormulario(@AuthenticationPrincipal UsuarioDetails detalhes, @Valid @ModelAttribute("barbeariaForm") BarbeariaForm formulario, BindingResult bindingResult, Model model) {

        if (bindingResult.hasErrors()) {
            return "onboarding-barbearia";
        }

        Barbearia nova = new Barbearia();
        nova.setNomeBarbearia(formulario.getNomeBarbearia());
        nova.setTelefone(formulario.getTelefone());
        nova.setCep(formulario.getCep());
        nova.setRua(formulario.getRua());
        nova.setNumero(formulario.getNumero());
        nova.setBairro(formulario.getBairro());
        nova.setCidade(formulario.getCidade());
        nova.setEstado(formulario.getEstado().toUpperCase());
        nova.setHorarioFuncionamento(formulario.getHorarioFuncionamento());
        nova.setDescricao(formulario.getDescricao());

        nova.setUsuario(detalhes.getUsuario());

        try {
            barbeariaService.criarBarbearia(nova);
            return "redirect:/dashboard";
        } catch (RuntimeException e) {
            model.addAttribute("erro", e.getMessage());
            return "onboarding-barbearia";
        }
    }

    private boolean usuarioTemBarbearia(UsuarioDetails detalhes) {
        return barbeariaService.buscarPorUsuarioId(detalhes.getUsuario().getId()).isPresent();
    }
}
