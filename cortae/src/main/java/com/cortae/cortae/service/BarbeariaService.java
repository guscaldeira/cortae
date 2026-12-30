package com.cortae.cortae.service;

import com.cortae.cortae.dto.HorarioDiaForm;
import com.cortae.cortae.model.Barbearia;
import com.cortae.cortae.repository.BarbeariaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class BarbeariaService {

    private final BarbeariaRepository barbeariaRepository;
    private final HorarioFuncionamentoService horarioService;

    public BarbeariaService(BarbeariaRepository barbeariaRepository, HorarioFuncionamentoService horarioService) {
        this.barbeariaRepository = barbeariaRepository;
        this.horarioService = horarioService;
    }

    public Barbearia criarBarbearia(Barbearia novaBarbearia) {

        Long usuarioId = novaBarbearia.getUsuario().getId();

        Optional<Barbearia> barbeariaExistente = barbeariaRepository.findByUsuarioId(usuarioId);

        if (barbeariaExistente.isPresent()) {
            throw new RuntimeException("Esse usuário já possui uma barbearia cadastrada.");
        }

        return barbeariaRepository.save(novaBarbearia);
    }

    public Optional<Barbearia> buscarPorUsuarioId(Long usuarioId) {
        return barbeariaRepository.findByUsuarioId(usuarioId);
    }

    public Optional<Barbearia> buscarPorId (Long id) {
        return barbeariaRepository.findById(id);
    }

    public Barbearia atualizarBarbearia(Long id, Barbearia dadosAtualizados) {

        Barbearia barbearia = barbeariaRepository.findById(id).orElseThrow(() -> new RuntimeException("Barbearia não encontrada."));

        barbearia.setNomeBarbearia(dadosAtualizados.getNomeBarbearia());
        barbearia.setTelefone(dadosAtualizados.getTelefone());
        barbearia.setHorarioFuncionamento(dadosAtualizados.getHorarioFuncionamento());
        barbearia.setDescricao(dadosAtualizados.getDescricao());
        barbearia.setCnpj(dadosAtualizados.getCnpj());
        barbearia.setCep(dadosAtualizados.getCep());
        barbearia.setRua(dadosAtualizados.getRua());
        barbearia.setNumero(dadosAtualizados.getNumero());
        barbearia.setBairro(dadosAtualizados.getBairro());
        barbearia.setCidade(dadosAtualizados.getCidade());
        barbearia.setEstado(dadosAtualizados.getEstado());
        barbearia.setLogoUrl(dadosAtualizados.getLogoUrl());
        barbearia.setTema(dadosAtualizados.getTema());

        return barbeariaRepository.save(barbearia);
    }

    public Barbearia atualizarIdentidade(Barbearia barbearia, String nome, String slogan) {
        barbearia.setNomeBarbearia(nome);
        barbearia.setSlogan(slogan == null || slogan.isBlank() ? null : slogan);
        return barbeariaRepository.save(barbearia);
    }

    @Transactional
    public void salvarCustomizacao(Barbearia barbearia, String nome, String slogan, List<HorarioDiaForm> horarios) {
        horarioService.salvarSemana(barbearia, horarios);
        atualizarIdentidade(barbearia, nome, slogan);
    }
}
