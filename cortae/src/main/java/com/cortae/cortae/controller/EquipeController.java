package com.cortae.cortae.controller;

import com.cortae.cortae.dto.EquipeForm;
import com.cortae.cortae.dto.MembroCard;
import com.cortae.cortae.model.Barbearia;
import com.cortae.cortae.model.Equipe;
import com.cortae.cortae.security.UsuarioDetails;
import com.cortae.cortae.service.BarbeariaService;
import com.cortae.cortae.service.EquipeService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Comparator;
import java.util.List;

@Controller
public class EquipeController {

    private final EquipeService equipeService;
    private final BarbeariaService barbeariaService;

    public EquipeController(EquipeService equipeService, BarbeariaService barbeariaService) {
        this.equipeService = equipeService;
        this.barbeariaService = barbeariaService;
    }

    @GetMapping("/equipe")
    public String listar(@AuthenticationPrincipal UsuarioDetails detalhes, @RequestParam(defaultValue = "todos") String filtro, Model model) {

        return barbeariaService.buscarPorUsuarioId(detalhes.getUsuario().getId()).map(barbearia -> {
            montarPagina(barbearia, filtro, model);
            model.addAttribute("equipeForm", new EquipeForm());
            return "equipe";
        }).orElse("redirect:/onboarding/barbearia");
    }

    @PostMapping("/equipe")
    public String cadastrar(@AuthenticationPrincipal UsuarioDetails detalhes,
                            @Valid @ModelAttribute("equipeForm") EquipeForm formulario,
                            BindingResult bindingResult,
                            RedirectAttributes redirectAttributes,
                            Model model) {

        return barbeariaService.buscarPorUsuarioId(detalhes.getUsuario().getId()).map(barbearia -> {

            if (bindingResult.hasErrors()) {
                montarPagina(barbearia, "todos", model);
                model.addAttribute("abrirModal", true);
                return "equipe";
            }

            Equipe membro = new Equipe();
            membro.setNome(formulario.getNome().trim());
            membro.setCargo(formulario.getCargo().trim());
            membro.setEspecialidade(vazioParaNulo(formulario.getEspecialidade()));
            membro.setBarbearia(barbearia);

            equipeService.criarMembro(membro);

            redirectAttributes.addFlashAttribute("sucesso", "Membro adicionado com sucesso.");
            return "redirect:/equipe";
        }).orElse("redirect:/onboarding/barbearia");
    }

    private void montarPagina(Barbearia barbearia, String filtro, Model model) {
        List<MembroCard> membros = equipeService.listarPorBarbearia(barbearia.getId()).stream()
                .filter(membro -> combina(membro, filtro))
                .sorted(Comparator.comparing(Equipe::getNome, String.CASE_INSENSITIVE_ORDER))
                .map(this::paraCard)
                .toList();

        model.addAttribute("barbearia", barbearia);
        model.addAttribute("membros", membros);
        model.addAttribute("filtro", filtro);
    }

    private boolean combina(Equipe membro, String filtro) {
        if ("ativos".equals(filtro)) {
            return membro.getStatus() == Equipe.Status.ATIVO;
        }
        if ("inativos".equals(filtro)) {
            return membro.getStatus() == Equipe.Status.INATIVO;
        }
        return true;
    }

    private MembroCard paraCard(Equipe membro) {
        return new MembroCard(
                membro.getId(),
                membro.getNome(),
                iniciais(membro.getNome()),
                membro.getCargo(),
                membro.getEspecialidade(),
                membro.getAvaliacao(),
                membro.getStatus() == Equipe.Status.ATIVO
        );
    }

    private String iniciais(String nome) {
        if (nome == null || nome.isBlank()) {
            return "?";
        }

        String[] partes = nome.trim().split("\\s+");

        if (partes.length == 1) {
            return partes[0].substring(0, Math.min(2, partes[0].length())).toUpperCase();
        }

        return (partes[0].substring(0, 1) + partes[partes.length - 1].substring(0, 1)).toUpperCase();
    }

    private String vazioParaNulo(String valor) {
        return (valor == null || valor.isBlank()) ? null : valor.trim();
    }
}
