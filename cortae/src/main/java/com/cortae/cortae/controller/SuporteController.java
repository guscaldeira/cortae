package com.cortae.cortae.controller;

import com.cortae.cortae.model.Barbearia;
import com.cortae.cortae.security.UsuarioDetails;
import com.cortae.cortae.service.BarbeariaService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Optional;

@Controller
public class SuporteController {
    
    private static final String WHATSAPP_LINK = "https://wa.me/5500000000000";
    private static final String EMAIL_CONTATO = "contato@exemplo.com";

    private final BarbeariaService barbeariaService;

    public SuporteController(BarbeariaService barbeariaService) {
        this.barbeariaService = barbeariaService;
    }

    @GetMapping("/ajuda")
    public String suporte(@AuthenticationPrincipal UsuarioDetails usuarioDetails, Model model) {
        Optional<Barbearia> barbearia = barbeariaService.buscarPorUsuarioId(usuarioDetails.getUsuario().getId());
        if (barbearia.isEmpty()) {
            return "redirect:/onboarding/barbearia";
        }
        model.addAttribute("barbearia", barbearia.get());
        model.addAttribute("whatsappLink", WHATSAPP_LINK);
        model.addAttribute("emailContato", EMAIL_CONTATO);
        return "suporte-logado";
    }
}
