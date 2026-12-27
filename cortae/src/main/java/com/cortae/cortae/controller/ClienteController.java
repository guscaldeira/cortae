package com.cortae.cortae.controller;


import com.cortae.cortae.dto.ClienteLinha;
import com.cortae.cortae.model.Cliente;
import com.cortae.cortae.model.Equipe;
import com.cortae.cortae.security.UsuarioDetails;
import com.cortae.cortae.service.BarbeariaService;
import com.cortae.cortae.service.ClienteService;
import org.springframework.data.domain.Page;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class ClienteController {


    private final ClienteService clienteService;
    private final BarbeariaService barbeariaService;

    public ClienteController(ClienteService clienteService, BarbeariaService barbeariaService) {
        this.clienteService = clienteService;
        this.barbeariaService = barbeariaService;
    }

    @GetMapping("/clientes")
    public String listar(@AuthenticationPrincipal UsuarioDetails detalhes, @RequestParam(defaultValue = "todos") String filtro, @RequestParam(required = false) String busca, @RequestParam(defaultValue = "0") int pagina, Model model) {

        return barbeariaService.buscarPorUsuarioId(detalhes.getUsuario().getId()).map(barbearia -> {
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
                    return "clientes";
                }).orElse("redirect:/onboarding/barbearia");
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
}
