package com.cortae.cortae.controller;

import com.cortae.cortae.dto.AgendaBloco;
import com.cortae.cortae.dto.AgendaColuna;
import com.cortae.cortae.model.Agendamento;
import com.cortae.cortae.model.Barbearia;
import com.cortae.cortae.model.Equipe;
import com.cortae.cortae.security.UsuarioDetails;
import com.cortae.cortae.service.AgendamentoService;
import com.cortae.cortae.service.BarbeariaService;
import com.cortae.cortae.service.EquipeService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.IntStream;

@Controller
public class AgendamentoController {
    
    private static final int HORA_INICIAL_PADRAO = 8;
    private static final int HORA_FINAL_PADRAO = 20;
    private static final int PX_POR_HORA = 80;
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter TITULO_DIA =
            DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", Locale.forLanguageTag("pt-BR"));

    private final AgendamentoService agendamentoService;
    private final BarbeariaService barbeariaService;
    private final EquipeService equipeService;

    public AgendamentoController(AgendamentoService agendamentoService, BarbeariaService barbeariaService,EquipeService equipeService) {
        this.agendamentoService = agendamentoService;
        this.barbeariaService = barbeariaService;
        this.equipeService = equipeService;
    }

    @GetMapping("/agendamentos")
    public String agenda(@AuthenticationPrincipal UsuarioDetails detalhes,
                         @RequestParam(required = false)
                         @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
                         @RequestParam(required = false) Long barbeiro,
                         Model model) {

        Optional<Barbearia> barbearia = barbeariaService.buscarPorUsuarioId(detalhes.getUsuario().getId());
        if (barbearia.isEmpty()) {
            return "redirect:/onboarding/barbearia";
        }
        Long barbeariaId = barbearia.get().getId();
        model.addAttribute("barbearia", barbearia.get());

        LocalDate hoje = LocalDate.now();
        LocalDate dia = (data != null) ? data : hoje;

        List<Equipe> barbeiros = equipeService.listarPorBarbearia(barbeariaId).stream()
                .filter(e -> e.getStatus() == Equipe.Status.ATIVO)
                .sorted(Comparator.comparing(Equipe::getNome, String.CASE_INSENSITIVE_ORDER))
                .toList();

        Long barbeiroSelecionado = barbeiros.stream()
                .map(Equipe::getId)
                .filter(id -> id.equals(barbeiro))
                .findFirst()
                .orElse(null);

        List<Agendamento> agendamentos = agendamentoService.listarDoDia(barbeariaId, dia);

        int horaInicial = Math.min(HORA_INICIAL_PADRAO, agendamentos.stream()
                .mapToInt(a -> a.getDataHoraInicio().getHour()).min().orElse(HORA_INICIAL_PADRAO));
        int horaFinal = Math.max(HORA_FINAL_PADRAO, agendamentos.stream()
                .mapToInt(a -> (minutoDoDia(a.getDataHoraFim(), dia) + 59) / 60).max().orElse(HORA_FINAL_PADRAO));

        List<AgendaColuna> colunas = new ArrayList<>();
        for (Equipe b : barbeiros) {
            if (barbeiroSelecionado != null && !b.getId().equals(barbeiroSelecionado)) {
                continue;
            }
            List<AgendaBloco> blocos = agendamentos.stream().filter(a -> a.getBarbeiro().getId().equals(b.getId())).sorted(Comparator.comparing(Agendamento::getDataHoraInicio)).map(a -> paraBloco(a, dia, horaInicial)).toList();
            colunas.add(new AgendaColuna(b.getNome(), b.getCargo(), blocos));
        }

        Integer agoraTopoPx = null;
        if (dia.equals(hoje)) {
            LocalTime agora = LocalTime.now();
            int agoraMin = agora.getHour() * 60 + agora.getMinute();
            if (agoraMin >= horaInicial * 60 && agoraMin <= horaFinal * 60) {
                agoraTopoPx = (agoraMin - horaInicial * 60) * PX_POR_HORA / 60;
            }
        }

        String titulo = dia.format(TITULO_DIA);

        model.addAttribute("barbeiros", barbeiros);
        model.addAttribute("barbeiroSelecionado", barbeiroSelecionado);
        model.addAttribute("colunas", colunas);
        model.addAttribute("horas", IntStream.range(horaInicial, horaFinal)
                .mapToObj(h -> String.format("%02d:00", h)).toList());
        model.addAttribute("alturaGradePx", (horaFinal - horaInicial) * PX_POR_HORA);
        model.addAttribute("agoraTopoPx", agoraTopoPx);
        model.addAttribute("dia", dia);
        model.addAttribute("diaAnterior", dia.minusDays(1));
        model.addAttribute("diaSeguinte", dia.plusDays(1));
        model.addAttribute("ehHoje", dia.equals(hoje));
        model.addAttribute("tituloDia", Character.toUpperCase(titulo.charAt(0)) + titulo.substring(1));
        model.addAttribute("semAgendamentos", agendamentos.isEmpty());
        return "agendamentos";
    }

    private AgendaBloco paraBloco(Agendamento a, LocalDate dia, int horaInicial) {
        int inicioMin = minutoDoDia(a.getDataHoraInicio(), dia);
        int fimMin = minutoDoDia(a.getDataHoraFim(), dia);
        String horario = a.getDataHoraInicio().format(HORA) + " – " + a.getDataHoraFim().format(HORA);
        return new AgendaBloco(
                a.getCliente().getNome(),
                a.getServico().getNome(),
                horario,
                classeDoStatus(a.getStatus()),
                (inicioMin - horaInicial * 60) * PX_POR_HORA / 60,
                (fimMin - inicioMin) * PX_POR_HORA / 60);
    }

    private int minutoDoDia(LocalDateTime momento, LocalDate dia) {
        return momento.toLocalDate().isAfter(dia) ? 1440 : momento.getHour() * 60 + momento.getMinute();
    }

    private String classeDoStatus(Agendamento.Status status) {
        return switch (status) {
            case EM_PROGRESSO -> "azul";
            case CONCLUIDO -> "concluido";
            default -> "dourado";
        };
    }

}
