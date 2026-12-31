package com.cortae.cortae.controller;

import com.cortae.cortae.dto.AgendaBloco;
import com.cortae.cortae.dto.AgendaColuna;
import com.cortae.cortae.dto.AgendamentoForm;
import com.cortae.cortae.exception.NegocioException;
import com.cortae.cortae.model.Agendamento;
import com.cortae.cortae.model.Barbearia;
import com.cortae.cortae.model.Cliente;
import com.cortae.cortae.model.Equipe;
import com.cortae.cortae.model.Servico;
import com.cortae.cortae.security.UsuarioDetails;
import com.cortae.cortae.service.AgendamentoService;
import com.cortae.cortae.service.BarbeariaService;
import com.cortae.cortae.service.ClienteService;
import com.cortae.cortae.service.EquipeService;
import com.cortae.cortae.service.ServicoService;
import com.cortae.cortae.model.HorarioFuncionamento;
import com.cortae.cortae.service.HorarioFuncionamentoService;


import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.IntStream;
import java.util.Set;
import java.util.stream.Collectors;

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
    private final ClienteService clienteService;
    private final ServicoService servicoService;
    private final HorarioFuncionamentoService horarioService;
    
    public AgendamentoController(AgendamentoService agendamentoService, BarbeariaService barbeariaService, EquipeService equipeService, ClienteService clienteService, ServicoService servicoService, HorarioFuncionamentoService horarioService) {
        this.agendamentoService = agendamentoService;
        this.barbeariaService = barbeariaService;
        this.equipeService = equipeService;
        this.clienteService = clienteService;
        this.servicoService = servicoService;
        this.horarioService = horarioService;
    }

    @GetMapping("/agendamentos")
    public String agenda(@AuthenticationPrincipal UsuarioDetails detalhes, @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data, @RequestParam(required = false) Long barbeiro, @RequestParam(defaultValue = "false") boolean novo, Model model) {

        Optional<Barbearia> barbearia = barbeariaService.buscarPorUsuarioId(detalhes. getUsuario().getId());
        if (barbearia.isEmpty()) {
            return "redirect:/onboarding/barbearia";
        }

        LocalDate dia = (data != null) ? data : LocalDate.now();
        montarPagina(barbearia.get(), dia, barbeiro, model);

        AgendamentoForm formulario = new AgendamentoForm();
        formulario.setData(dia);
        model.addAttribute("agendamentoForm", formulario);
        if (novo) {
            model.addAttribute("abrirModal", true);
        }
        return "agendamentos";
    }

    @PostMapping("/agendamentos")
    public String cadastrar(@AuthenticationPrincipal UsuarioDetails detalhes, @Valid @ModelAttribute("agendamentoForm") AgendamentoForm formulario, BindingResult bindingResult, RedirectAttributes redirectAttributes, Model model) {

        Optional<Barbearia> encontrada = barbeariaService.buscarPorUsuarioId(detalhes.getUsuario().getId());
        if (encontrada.isEmpty()) {
            return "redirect:/onboarding/barbearia";
        }
        Barbearia barbearia = encontrada.get();
        Long barbeariaId = barbearia.getId();

        Cliente cliente = buscarPorId(clientesAtivos(barbeariaId), formulario.getClienteId(), Cliente::getId);
        if (formulario.getClienteId() != null && cliente == null) {
            bindingResult.rejectValue("clienteId", "cliente.invalido", "Selecione um cliente válido.");
        }

        Equipe barbeiro = buscarPorId(barbeirosAtivos(barbeariaId), formulario.getBarbeiroId(), Equipe::getId);
        if (formulario.getBarbeiroId() != null && barbeiro == null) {
            bindingResult.rejectValue("barbeiroId", "barbeiro.invalido", "Selecione um barbeiro válido.");
        }

        Servico servico = buscarPorId(servicoService.listarPorBarbearia(barbeariaId), formulario.getServicoId(), Servico::getId);
        if (formulario.getServicoId() != null && servico == null) {
            bindingResult.rejectValue("servicoId", "servico.invalido", "Selecione um serviço válido.");
        }

        if (!bindingResult.hasErrors()) {
            Agendamento agendamento = new Agendamento();
            agendamento.setCliente(cliente);
            agendamento.setBarbeiro(barbeiro);
            agendamento.setServico(servico);
            agendamento.setBarbearia(barbearia);
            agendamento.setDataHoraInicio(LocalDateTime.of(formulario.getData(), formulario.getHora()));

            try {
                agendamentoService.criarAgendamento(agendamento);
                redirectAttributes.addFlashAttribute("sucesso", "Agendamento criado com sucesso.");
                redirectAttributes.addAttribute("data", formulario.getData().toString());
                return "redirect:/agendamentos";
            } catch (NegocioException e) {
                bindingResult.rejectValue("hora", "horario.indisponivel", e.getMessage());
            }
        }

        LocalDate dia = (formulario.getData() != null) ? formulario.getData() : LocalDate.now();
        montarPagina(barbearia, dia, null, model);
        model.addAttribute("abrirModal", true);
        return "agendamentos";
    }

    @PostMapping("/agendamentos/{id}/concluir")
    public String concluir(@AuthenticationPrincipal UsuarioDetails detalhes, @PathVariable Long id, @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data, @RequestParam(required = false) Long barbeiro, RedirectAttributes redirectAttributes) {

        Optional<Barbearia> barbearia = barbeariaService.buscarPorUsuarioId(detalhes.getUsuario().getId());
        if (barbearia.isEmpty()) {
            return "redirect:/onboarding/barbearia";
        }

        try {
            agendamentoService.concluir(id, barbearia.get().getId());
            redirectAttributes.addFlashAttribute("sucesso", "Atendimento concluído.");
        } catch (NegocioException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }

        if (data != null) {
            redirectAttributes.addAttribute("data", data.toString());
        }
        if (barbeiro != null) {
            redirectAttributes.addAttribute("barbeiro", barbeiro);
        }
        return "redirect:/agendamentos";
    }

    private void montarPagina(Barbearia barbearia, LocalDate dia, Long barbeiro, Model model) {
        Long barbeariaId = barbearia.getId();
        LocalDate hoje = LocalDate.now();

        List<Equipe> barbeiros = barbeirosAtivos(barbeariaId);

        Long barbeiroSelecionado = barbeiros.stream().map(Equipe::getId).filter(id -> id.equals(barbeiro)).findFirst().orElse(null);

        List<Agendamento> agendamentos = agendamentoService.listarDoDia(barbeariaId, dia);

        Set<Long> idsComAgendamento = agendamentos.stream().map(a -> a.getBarbeiro().getId()).collect(Collectors.toSet());

        List<Equipe> barbeirosDaGrade = equipeService.listarPorBarbearia(barbeariaId).stream().filter(e -> e.getStatus() == Equipe.Status.ATIVO || idsComAgendamento.contains(e.getId())).sorted(Comparator.comparing(Equipe::getNome, String.CASE_INSENSITIVE_ORDER)).toList();

        Optional<HorarioFuncionamento> horarioDoDia = horarioService.abertoNoDia(barbeariaId, dia.getDayOfWeek()).filter(h -> h.getAbertura() != null && h.getFechamento() != null);
        int inicioPadrao = horarioDoDia.map(h -> h.getAbertura().getHour()).orElse(HORA_INICIAL_PADRAO);
        int fimPadrao = horarioDoDia.map(h -> h.getFechamento().getHour() + (h.getFechamento().getMinute() > 0 ? 1 : 0)).orElse(HORA_FINAL_PADRAO);

        int horaInicial = Math.min(inicioPadrao, agendamentos.stream().mapToInt(a -> a.getDataHoraInicio().getHour()).min().orElse(inicioPadrao));
        int horaFinal = Math.max(fimPadrao, agendamentos.stream().mapToInt(a -> (minutoDoDia(a.getDataHoraFim(), dia) + 59) / 60).max().orElse(fimPadrao));        

        List<AgendaColuna> colunas = new ArrayList<>();
        for (Equipe b : barbeirosDaGrade) {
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

        boolean semAgendamentos = agendamentos.stream().noneMatch(a -> barbeiroSelecionado == null || a.getBarbeiro().getId().equals(barbeiroSelecionado));

        String titulo = dia.format(TITULO_DIA);

        model.addAttribute("barbearia", barbearia);
        model.addAttribute("barbeiros", barbeiros);
        model.addAttribute("clientes", clientesAtivos(barbeariaId));
        model.addAttribute("servicos", servicoService.listarPorBarbearia(barbeariaId));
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
        model.addAttribute("semAgendamentos", semAgendamentos);
    }

    private List<Equipe> barbeirosAtivos(Long barbeariaId) {
        return equipeService.listarPorBarbearia(barbeariaId).stream().filter(e -> e.getStatus() == Equipe.Status.ATIVO).sorted(Comparator.comparing(Equipe::getNome, String.CASE_INSENSITIVE_ORDER)).toList();
    }

    private List<Cliente> clientesAtivos(Long barbeariaId) {
        return clienteService.listarPorBarbearia(barbeariaId).stream().filter(c -> c.getStatus() == Cliente.Status.ATIVO).sorted(Comparator.comparing(Cliente::getNome, String.CASE_INSENSITIVE_ORDER)).toList();
    }

    private <T> T buscarPorId(List<T> itens, Long id, Function<T, Long> obterId) {
        if (id == null) {
            return null;
        }
        return itens.stream()
                .filter(item -> obterId.apply(item).equals(id))
                .findFirst()
                .orElse(null);
    }

    private AgendaBloco paraBloco(Agendamento a, LocalDate dia, int horaInicial) {
        int inicioMin = minutoDoDia(a.getDataHoraInicio(), dia);
        int fimMin = minutoDoDia(a.getDataHoraFim(), dia);
        String horario = a.getDataHoraInicio().format(HORA) + " – " + a.getDataHoraFim().format(HORA);
        boolean podeConcluir = a.getStatus() != Agendamento.Status.CONCLUIDO && a.getStatus() != Agendamento.Status.CANCELADO && !a.getDataHoraInicio().isAfter(LocalDateTime.now());
        return new AgendaBloco(a.getId(), a.getCliente().getNome(), a.getServico().getNome(), horario, classeDoStatus(a.getStatus()), (inicioMin - horaInicial * 60) * PX_POR_HORA / 60, (fimMin - inicioMin) * PX_POR_HORA / 60, podeConcluir);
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
