package com.cortae.cortae.controller;

import com.cortae.cortae.security.UsuarioDetails;
import com.cortae.cortae.service.BarbeariaService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final BarbeariaService barbeariaService;

    public DashboardController(BarbeariaService barbeariaService) {
        this.barbeariaService = barbeariaService;
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UsuarioDetails detalhes, Model model) {
        return barbeariaService.buscarPorUsuarioId(detalhes.getUsuario().getId()).map(barbearia -> {
            model.addAttribute("barbearia", barbearia);
            return "dashboard";
        }).orElse("redirect:/onboarding/barbearia");
    }
    
}
