package com.cortae.cortae.controller;

import com.cortae.cortae.dto.CadastroForm;
import com.cortae.cortae.exception.NegocioException;
import com.cortae.cortae.model.Usuario;
import com.cortae.cortae.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class UsuarioController {
    
    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/cadastro")
    public String mostrarCadastro(Model model) {
        model.addAttribute("cadastroForm", new CadastroForm());
        return "cadastro";
    }

    @PostMapping("/cadastro")
    public String processarCadastro(@Valid @ModelAttribute("cadastroForm") CadastroForm formulario, BindingResult bindingResult, Model model) {

        if (!bindingResult.hasFieldErrors("senha") && !bindingResult.hasFieldErrors("confirmarSenha") && !formulario.getSenha().equals(formulario.getConfirmarSenha())) {
            bindingResult.rejectValue("confirmarSenha", "senhas.diferentes", "As senhas não coincidem.");
        }

        if (bindingResult.hasErrors()) {
            return "cadastro";
        }

        Usuario usuario = new Usuario();
        usuario.setNomeCompleto(formulario.getNomeCompleto());
        usuario.setEmail(formulario.getEmail());
        usuario.setSenha(formulario.getSenha());

        try {
            usuarioService.cadastrarUsuario(usuario);
            return "redirect:/login";
        } catch (NegocioException e) {
            model.addAttribute("erro", e.getMessage());
            return "cadastro";
        }
    }


    @GetMapping("/login")
    public String mostrarLogin() {
        return "login";
    }
}


