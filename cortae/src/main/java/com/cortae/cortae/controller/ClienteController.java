package com.cortae.cortae.controller;


import com.cortae.cortae.dto.ClienteForm;
import com.cortae.cortae.dto.ClienteLinha;
import com.cortae.cortae.model.Barbearia;
import com.cortae.cortae.model.Cliente;
import com.cortae.cortae.model.Equipe;
import com.cortae.cortae.model.Servico;
import com.cortae.cortae.security.UsuarioDetails;
import com.cortae.cortae.service.BarbeariaService;
import com.cortae.cortae.service.ClienteService;
import com.cortae.cortae.service.EquipeService;
import com.cortae.cortae.service.ServicoService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
public class ClienteController {

    private final ClienteService clienteService;
    private final BarbeariaService barbeariaService;
    private final EquipeService equipeService;
    private final ServicoService servicoService;

    public ClienteController(ClienteService clienteService, BarbeariaService barbeariaService,
                             EquipeService equipeService, ServicoService servicoService) {
        this.clienteService = clienteService;
        this.barbeariaService = barbeariaService;
        this.equipeService = equipeService;
        this.servicoService = servicoService;
    }

    @GetMapping("/clientes")
    public String listar(@AuthenticationPrincipal UsuarioDetails detalhes, @RequestParam(defaultValue = "todos") String filtro, @RequestParam(required = false) String busca, @RequestParam(defaultValue = "0") int pagina, Model model) {

        return barbeariaService.buscarPorUsuarioId(detalhes.getUsuario().getId()).map(barbearia -> {
            montarPagina(barbearia, filtro, busca, pagina, model);
            model.addAttribute("clienteForm", new ClienteForm());
            return "clientes";
        }).orElse("redirect:/onboarding/barbearia");
    }

    @PostMapping("/clientes")
    public String cadastrar(@AuthenticationPrincipal UsuarioDetails detalhes, @Valid @ModelAttribute("clienteForm") ClienteForm formulario, BindingResult bindingResult, RedirectAttributes redirectAttributes, Model model) {

        return barbeariaService.buscarPorUsuarioId(detalhes.getUsuario().getId()).map(barbearia -> {

            List<Equipe> barbeiros = barbeirosAtivos(barbearia.getId());
            List<Servico> servicos = servicoService.listarPorBarbearia(barbearia.getId());

            Equipe barbeiroPreferido = null;
            if (formulario.getBarbeiroPreferidoId() != null) {
                barbeiroPreferido = barbeiros.stream()
                        .filter(b -> b.getId().equals(formulario.getBarbeiroPreferidoId()))
                        .findFirst()
                        .orElse(null);

                if (barbeiroPreferido == null) {
                    bindingResult.rejectValue("barbeiroPreferidoId", "barbeiro.invalido", "Selecione um barbeiro válido.");
                }
            }

            List<Long> idsInformados = formulario.getServicosIds() == null ? List.<Long>of() : formulario.getServicosIds();
            Set<Long> idsPedidos = new HashSet<>(idsInformados);
            Set<Servico> escolhidos = servicos.stream()
                    .filter(s -> idsPedidos.contains(s.getId()))
                    .collect(Collectors.toSet());

            if (escolhidos.size() != idsPedidos.size()) {
                bindingResult.rejectValue("servicosIds", "servicos.invalidos", "Selecione apenas serviços da lista.");
            }

            if (bindingResult.hasErrors()) {
                montarPagina(barbearia, "todos", null, 0, model);
                model.addAttribute("abrirModal", true);
                return "clientes";
            }

            Cliente cliente = new Cliente();
            cliente.setNome(formulario.getNome().trim());
            cliente.setTelefone(formulario.getTelefone());
            cliente.setEmail(vazioParaNulo(formulario.getEmail()));
            cliente.setDataNascimento(formulario.getDataNascimento());
            cliente.setObservacoes(vazioParaNulo(formulario.getObservacoes()));
            cliente.setBarbeiroPreferido(barbeiroPreferido);
            cliente.setServicos(escolhidos);
            cliente.setBarbearia(barbearia);

            clienteService.criarCliente(cliente);

            redirectAttributes.addFlashAttribute("sucesso", "Cliente cadastrado com sucesso.");
            return "redirect:/clientes";
        }).orElse("redirect:/onboarding/barbearia");
    }

    private void montarPagina(Barbearia barbearia, String filtro, String busca, int pagina, Model model) {
        Page<Cliente> resultado = clienteService.buscar(barbearia.getId(), filtro, busca, pagina);

        List<ClienteLinha> linhas = resultado.getContent().stream().map(this::paraLinha).toList();

        long inicio = resultado.getTotalElements() == 0
                ? 0
                : (long) resultado.getNumber() * resultado.getSize() + 1;
        long fim = inicio == 0 ? 0 : inicio + resultado.getNumberOfElements() - 1;

        model.addAttribute("barbearia", barbearia);
        model.addAttribute("linhas", linhas);
        model.addAttribute("filtro", filtro);
        model.addAttribute("busca", busca);
        model.addAttribute("paginaAtual", resultado.getNumber());
        model.addAttribute("totalPaginas", resultado.getTotalPages());
        model.addAttribute("totalClientes", resultado.getTotalElements());
        model.addAttribute("inicio", inicio);
        model.addAttribute("fim", fim);
        model.addAttribute("barbeiros", barbeirosAtivos(barbearia.getId()));
        model.addAttribute("servicos", servicoService.listarPorBarbearia(barbearia.getId()));
    }

    private List<Equipe> barbeirosAtivos(Long barbeariaId) {

        return equipeService.listarPorBarbearia(barbeariaId).stream().filter(b -> b.getStatus() == Equipe.Status.ATIVO).toList();
    }

    private ClienteLinha paraLinha(Cliente cliente) {
        Equipe barbeiro = cliente.getBarbeiroPreferido();

        return new ClienteLinha(
                cliente.getId(),
                cliente.getNome(),
                iniciais(cliente.getNome()),
                cliente.getTelefone(),
                clienteService.buscarUltimaVisita(cliente.getId()).orElse(null),
                clienteService.calcularTotalVisitas(cliente.getId()),
                clienteService.calcularValorTotalGasto(cliente.getId()),
                barbeiro != null ? barbeiro.getNome() : null,
                cliente.getStatus() == Cliente.Status.ATIVO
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
