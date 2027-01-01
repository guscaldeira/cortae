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
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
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

    @GetMapping("/analise/exportar")
    public ResponseEntity<byte[]> exportar(@AuthenticationPrincipal UsuarioDetails detalhes, @RequestParam(required = false) String periodo) {
        Optional<Barbearia> barbearia = barbeariaService.buscarPorUsuarioId(detalhes.getUsuario().getId());
        if (barbearia.isEmpty()) {
            return ResponseEntity.status(HttpStatus.FOUND).location(URI.create("/onboarding/barbearia")).build();
        }

        Periodo escolhido = Periodo.de(periodo);
        String csv = "\uFEFF" + analiseService.exportarCsv(barbearia.get().getId(), escolhido);
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"relatorio-" + escolhido.getCodigo() + "-" + LocalDate.now() + ".csv\"").contentType(new MediaType("text", "csv", StandardCharsets.UTF_8)).body(csv.getBytes(StandardCharsets.UTF_8));
    }
}
