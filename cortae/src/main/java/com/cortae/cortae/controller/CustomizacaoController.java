package com.cortae.cortae.controller;

import com.cortae.cortae.dto.CustomizacaoForm;
import com.cortae.cortae.dto.HorarioDiaForm;
import com.cortae.cortae.exception.NegocioException;
import com.cortae.cortae.model.Barbearia;
import com.cortae.cortae.security.UsuarioDetails;
import com.cortae.cortae.service.BarbeariaService;
import com.cortae.cortae.service.HorarioFuncionamentoService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
public class CustomizacaoController {
    
    private static final List<String> DIAS_SEMANA = List.of("Segunda-feira", "Terça-feira", "Quarta-feira", "Quinta-feira", "Sexta-feira", "Sábado", "Domingo");

    private final BarbeariaService barbeariaService;
    private final HorarioFuncionamentoService horarioService;

    public CustomizacaoController(BarbeariaService barbeariaService, HorarioFuncionamentoService horarioService) {
        this.barbeariaService = barbeariaService;
        this.horarioService = horarioService;
    }

    @GetMapping("/customizacao")
    public String exibir(@AuthenticationPrincipal UsuarioDetails detalhes, Model model) {
        return barbeariaService.buscarPorUsuarioId(detalhes.getUsuario().getId()).map(barbearia -> {
            CustomizacaoForm formulario = new CustomizacaoForm();
            formulario.setNomeBarbearia(barbearia.getNomeBarbearia());
            formulario.setSlogan(barbearia.getSlogan());
            formulario.setHorarios(horariosDoFormulario(barbearia));
            montarPagina(barbearia, model);
            model.addAttribute("customizacaoForm", formulario);
            return "customizacao";}).orElse("redirect:/onboarding/barbearia");
    }

    @PostMapping("/customizacao")
    public String salvar(@AuthenticationPrincipal UsuarioDetails detalhes, @Valid @ModelAttribute("customizacaoForm") CustomizacaoForm formulario, BindingResult bindingResult, RedirectAttributes redirectAttributes, Model model) {

        Optional<Barbearia> encontrada = barbeariaService.buscarPorUsuarioId(detalhes.getUsuario().getId());
        if (encontrada.isEmpty()) {
            return "redirect:/onboarding/barbearia";
        }
        Barbearia barbearia = encontrada.get();

        if (!bindingResult.hasErrors()) {
            try {
                horarioService.salvarSemana(barbearia, formulario.getHorarios());
                barbeariaService.atualizarIdentidade(barbearia, formulario.getNomeBarbearia(), formulario.getSlogan());
                redirectAttributes.addFlashAttribute("sucesso", "Alterações salvas com sucesso.");
                return "redirect:/customizacao";
            } catch (NegocioException e) {
                model.addAttribute("erroHorarios", e.getMessage());
            }
        }

        montarPagina(barbearia, model);
        return "customizacao";
    }

    private void montarPagina(Barbearia barbearia, Model model) {
        model.addAttribute("barbearia", barbearia);
        model.addAttribute("diasSemana", DIAS_SEMANA);
    }

    private List<HorarioDiaForm> horariosDoFormulario(Barbearia barbearia) {
        return horarioService.semanaDe(barbearia).stream().map(horario -> {
            HorarioDiaForm dia = new HorarioDiaForm();
            dia.setAberto(horario.isAberto());
            dia.setAbertura(horario.getAbertura());
            dia.setFechamento(horario.getFechamento());
            return dia;
        }).toList();
    }
}
