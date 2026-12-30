package com.cortae.cortae.service;

import com.cortae.cortae.dto.HorarioDiaForm;
import com.cortae.cortae.exception.NegocioException;
import com.cortae.cortae.model.Barbearia;
import com.cortae.cortae.model.HorarioFuncionamento;
import com.cortae.cortae.repository.HorarioFuncionamentoRepository;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class HorarioFuncionamentoService {
    
    private static final LocalTime ABERTURA_PADRAO = LocalTime.of(9, 0);
    private static final LocalTime FECHAMENTO_PADRAO = LocalTime.of(18, 0);

    private final HorarioFuncionamentoRepository horarioRepository;

    public HorarioFuncionamentoService(HorarioFuncionamentoRepository horarioRepository) {
        this.horarioRepository = horarioRepository;
    }

    public List<HorarioFuncionamento> semanaDe(Barbearia barbearia) {
        Map<DayOfWeek, HorarioFuncionamento> salvos = horarioRepository.findByBarbeariaId(barbearia.getId()).stream().collect(Collectors.toMap(HorarioFuncionamento::getDiaSemana, Function.identity()));

        return Arrays.stream(DayOfWeek.values()).map(dia -> salvos.getOrDefault(dia, padrao(barbearia, dia))).toList();
    }

    public void salvarSemana(Barbearia barbearia, List<HorarioDiaForm> dias) {
        if (dias == null || dias.size() != 7) {
            throw new NegocioException("Horário de funcionamento inválido.");
        }

        for (HorarioDiaForm dia : dias) {
            if (dia.isAberto() && (dia.getAbertura() == null || dia.getFechamento() == null
                    || !dia.getAbertura().isBefore(dia.getFechamento()))) {
                throw new NegocioException("Horário de funcionamento inválido.");
            }
        }

        List<HorarioFuncionamento> semana = semanaDe(barbearia);
        for (int i = 0; i < semana.size(); i++) {
            HorarioFuncionamento horario = semana.get(i);
            HorarioDiaForm dia = dias.get(i);

            horario.setAberto(dia.isAberto());
            if (dia.isAberto()) {
                horario.setAbertura(dia.getAbertura());
                horario.setFechamento(dia.getFechamento());
            }
        }

        horarioRepository.saveAll(semana);
    }

    public Optional<HorarioFuncionamento> abertoNoDia(Long barbeariaId, DayOfWeek dia) {
        return horarioRepository.findByBarbeariaIdAndDiaSemana(barbeariaId, dia).filter(HorarioFuncionamento::isAberto);
    }

    private HorarioFuncionamento padrao(Barbearia barbearia, DayOfWeek dia) {
        HorarioFuncionamento horario = new HorarioFuncionamento();
        horario.setBarbearia(barbearia);
        horario.setDiaSemana(dia);
        horario.setAberto(dia != DayOfWeek.SUNDAY);
        horario.setAbertura(ABERTURA_PADRAO);
        horario.setFechamento(FECHAMENTO_PADRAO);
        return horario;
    }
}
