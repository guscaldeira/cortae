package com.cortae.cortae.controller;

import com.cortae.cortae.dto.ServicoForm;
import com.cortae.cortae.dto.ServicoLinha;
import com.cortae.cortae.model.Barbearia;
import com.cortae.cortae.model.Servico;
import com.cortae.cortae.security.UsuarioDetails;
import com.cortae.cortae.service.BarbeariaService;
import com.cortae.cortae.service.ServicoService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Comparator;
import java.util.List;

@Controller
public class ServicoController {
    
    private final ServicoService servicoService;
    private final BarbeariaService barbeariaService;

    public ServicoController(ServicoService servicoService, BarbeariaService barbeariaService) {
        this.servicoService = servicoService;
        this.barbeariaService = barbeariaService;
    }

    @GetMapping("/servicos")
    public String listar(@AuthenticationPrincipal UsuarioDetails detalhes, Model model) {

        return barbeariaService.buscarPorUsuarioId(detalhes.getUsuario().getId()).map(barbearia -> {
            montarPagina(barbearia, model);
            model.addAttribute("servicoForm", new ServicoForm());
            return "servicos";
        }).orElse("redirect:/onboarding/barbearia");
    }

    @PostMapping("/servicos")
    public String cadastrar(@AuthenticationPrincipal UsuarioDetails detalhes, @Valid @ModelAttribute("servicoForm") ServicoForm formulario, BindingResult bindingResult, RedirectAttributes redirectAttributes, Model model) {

        return barbeariaService.buscarPorUsuarioId(detalhes.getUsuario().getId()).map(barbearia -> {

            if (!bindingResult.hasFieldErrors("nome")) {
                boolean jaExiste = servicoService.listarPorBarbearia(barbearia.getId()).stream().anyMatch(servico -> servico.getNome().equalsIgnoreCase(formulario.getNome()));

                if (jaExiste) {
                    bindingResult.rejectValue("nome", "servico.duplicado", "Já existe um serviço com esse nome.");
                }
            }

            if (bindingResult.hasErrors()) {
                montarPagina(barbearia, model);
                model.addAttribute("abrirModal", true);
                return "servicos";
            }

            Servico servico = new Servico();
            servico.setNome(formulario.getNome());
            servico.setPreco(formulario.getPreco());
            servico.setDuracaoMinutos(formulario.getDuracaoMinutos());
            servico.setBarbearia(barbearia);

            servicoService.criarServico(servico);

            redirectAttributes.addFlashAttribute("sucesso", "Serviço cadastrado com sucesso.");
            return "redirect:/servicos";
        }).orElse("redirect:/onboarding/barbearia");
    }

    private void montarPagina(Barbearia barbearia, Model model) {
        List<ServicoLinha> servicos = servicoService.listarPorBarbearia(barbearia.getId()).stream().sorted(Comparator.comparing(Servico::getNome, String.CASE_INSENSITIVE_ORDER)).map(servico -> new ServicoLinha(servico.getId(),servico.getNome(),formatarDuracao(servico.getDuracaoMinutos()),servico.getPreco())).toList();

        model.addAttribute("barbearia", barbearia);
        model.addAttribute("servicos", servicos);
    }

    private String formatarDuracao(Integer minutos) {
        if (minutos == null) {
            return "—";
        }

        int horas = minutos / 60;
        int resto = minutos % 60;

        if (horas == 0) {
            return resto + " min";
        }
        if (resto == 0) {
            return horas + "h";
        }
        return horas + "h " + resto + "min";
    }
}
