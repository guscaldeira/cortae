package com.cortae.cortae.controller;

import com.cortae.cortae.dto.Periodo;
import com.cortae.cortae.model.Barbearia;
import com.cortae.cortae.security.UsuarioDetails;
import com.cortae.cortae.service.AnaliseService;
import com.cortae.cortae.service.BarbeariaService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;

@Controller
public class AnaliseController {
    
    private final AnaliseService analiseService;
    private final BarbeariaService barbeariaService;

    public AnaliseController(AnaliseService analiseService, BarbeariaService barbeariaService) {
        this.analiseService = analiseService;
        this.barbeariaService = barbeariaService;
    }

    @GetMapping("/analise")
    public String analise(@AuthenticationPrincipal UsuarioDetails detalhes, @RequestParam(required = false) String periodo, Model model) {
        Optional<Barbearia> barbearia = barbeariaService.buscarPorUsuarioId(detalhes.getUsuario().getId());
        if (barbearia.isEmpty()) {
            return "redirect:/onboarding/barbearia";
        }

        model.addAttribute("barbearia", barbearia.get());
        model.addAttribute("analise", analiseService.analisar(barbearia.get().getId(), Periodo.de(periodo)));
        model.addAttribute("periodos", Periodo.values());
        return "analise";
    }
}
