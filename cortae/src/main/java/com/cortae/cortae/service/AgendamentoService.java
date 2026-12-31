package com.cortae.cortae.service;

import com.cortae.cortae.model.Agendamento;
import com.cortae.cortae.repository.AgendamentoRepository;
import com.cortae.cortae.exception.NegocioException;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Objects;

@Service
public class AgendamentoService {


    private final AgendamentoRepository agendamentoRepository;

    public AgendamentoService(AgendamentoRepository agendamentoRepository) {
        this.agendamentoRepository = agendamentoRepository;
    }

    public Agendamento criarAgendamento(Agendamento novoAgendamento) {

        int duracaoMinutos = novoAgendamento.getServico().getDuracaoMinutos();
        LocalDateTime inicio = novoAgendamento.getDataHoraInicio();
        if (inicio.isBefore(LocalDateTime.now().withSecond(0).withNano(0))) {
            throw new NegocioException("Não é possível agendar em um horário que já passou.");
        }
        LocalDateTime fim = inicio.plusMinutes(duracaoMinutos);
        novoAgendamento.setDataHoraFim(fim);

        novoAgendamento.setValorCobrado(novoAgendamento.getServico().getPreco());

        validarConflitoDeHorario(novoAgendamento.getBarbeiro().getId(), inicio, fim, null);

        novoAgendamento.setStatus(Agendamento.Status.PENDENTE);

        return agendamentoRepository.save(novoAgendamento);
    }

    private void validarConflitoDeHorario(Long barbeiroId, LocalDateTime novoInicio, LocalDateTime novoFim, Long agendamentoIdIgnorar) {

        List<Agendamento> agendamentosConflitantes = agendamentoRepository
                .findConflitosDeHorario(barbeiroId, novoInicio, novoFim);

        for (Agendamento existente : agendamentosConflitantes) {

            if (agendamentoIdIgnorar != null && existente.getId().equals(agendamentoIdIgnorar)) {
                continue;
            }

            if (existente.getStatus() == Agendamento.Status.CANCELADO) {
                continue;
            }

            throw new NegocioException("Esse barbeiro já possui um agendamento nesse horário.");
        }
    }

    public List<Agendamento> listarPorBarbearia(Long barbeariaId) {
        return agendamentoRepository.findByBarbeariaId(barbeariaId);
    }

    public List<Agendamento> listarPorCliente(Long clienteId) {
        return agendamentoRepository.findByClienteId(clienteId);
    }

    public List<Agendamento> listarDoDia(Long barbeariaId, LocalDate dia) {
        return agendamentoRepository.findByBarbeariaIdAndDataHoraInicioGreaterThanEqualAndDataHoraInicioLessThanAndStatusNot(barbeariaId, dia.atStartOfDay(), dia.plusDays(1).atStartOfDay(),Agendamento.Status.CANCELADO);
    }

    public Optional<Agendamento> buscarPorId(Long id) {
        return agendamentoRepository.findById(id);
    }

    public Agendamento reagendar(Long id, LocalDateTime novoInicio) {
        Agendamento agendamento = agendamentoRepository.findById(id).orElseThrow(() -> new RuntimeException("Agendamento não encontrado."));

        if (agendamento.getStatus() == Agendamento.Status.CONCLUIDO || agendamento.getStatus() == Agendamento.Status.CANCELADO) {
            throw new RuntimeException("Não é possível reagendar um agendamento já " + agendamento.getStatus() + ".");
        }

        int duracaoMinutos = agendamento.getServico().getDuracaoMinutos();
        LocalDateTime novoFim = novoInicio.plusMinutes(duracaoMinutos);

        validarConflitoDeHorario(agendamento.getBarbeiro().getId(), novoInicio, novoFim, id);

        agendamento.setDataHoraInicio(novoInicio);
        agendamento.setDataHoraFim(novoFim);

        return agendamentoRepository.save(agendamento);
    }

    public Agendamento alterarStatus(Long id, Agendamento.Status novoStatus) {
        Agendamento agendamento = agendamentoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Agendamento não encontrado."));

        Agendamento.Status statusAtual = agendamento.getStatus();

        if (statusAtual == Agendamento.Status.CONCLUIDO || statusAtual == Agendamento.Status.CANCELADO) {
            throw new RuntimeException(
                    "Não é possível alterar o status de um agendamento já " + statusAtual + ".");
        }

        agendamento.setStatus(novoStatus);
        return agendamentoRepository.save(agendamento);
    }

    public Agendamento cancelar(Long id) {
        return alterarStatus(id, Agendamento.Status.CANCELADO);
    }

    public void concluir(Long agendamentoId, Long barbeariaId) {
        Agendamento agendamento = agendamentoRepository.findById(agendamentoId)
                .filter(a -> Objects.equals(a.getBarbearia().getId(), barbeariaId))
                .orElseThrow(() -> new NegocioException("Agendamento não encontrado."));

        if (agendamento.getStatus() == Agendamento.Status.CONCLUIDO || agendamento.getStatus() == Agendamento.Status.CANCELADO) {
            throw new NegocioException("Este agendamento não pode ser concluído.");
        }

        if (agendamento.getDataHoraInicio().isAfter(LocalDateTime.now())) {
            throw new NegocioException("Só é possível concluir um agendamento que já começou.");
        }

        agendamento.setStatus(Agendamento.Status.CONCLUIDO);
        agendamentoRepository.save(agendamento);
    }
}
