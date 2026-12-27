package com.cortae.cortae.service;

import com.cortae.cortae.model.Agendamento;
import com.cortae.cortae.model.Cliente;
import com.cortae.cortae.repository.AgendamentoRepository;
import com.cortae.cortae.repository.ClienteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final AgendamentoRepository agendamentoRepository;

    public ClienteService(ClienteRepository clienteRepository, AgendamentoRepository agendamentoRepository) {
        this.clienteRepository = clienteRepository;
        this.agendamentoRepository = agendamentoRepository;
    }

    public Cliente criarCliente(Cliente novoCliente) {

        return clienteRepository.save(novoCliente);
    }

    public List<Cliente> listarPorBarbearia(Long barbeariaId) {

        return clienteRepository.findByBarbeariaId(barbeariaId);
    }

    public List<Cliente> buscarPorNome(String nome) {

        return clienteRepository.findByNomeContainingIgnoreCase(nome);
    }

    public Optional<Cliente> buscarPorId(Long id) {

        return clienteRepository.findById(id);
    }

    public Page<Cliente> buscar(Long barbeariaId, String filtro, String busca, int pagina) {

        Cliente.Status status = null;
        LocalDateTime desde = null;

        if ("ativos".equals(filtro)) {
            status = Cliente.Status.ATIVO;
        } else if ("inativos".equals(filtro)) {
            status = Cliente.Status.INATIVO;
        } else if ("novos".equals(filtro)) {
            desde = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        }

        String termo = (busca == null || busca.isBlank()) ? null : busca.trim();

        Page<Cliente> resultado = clienteRepository.buscar(barbeariaId, status, desde, termo, paginaDe(pagina));

        if (resultado.getTotalPages() > 0 && pagina >= resultado.getTotalPages()) {
            resultado = clienteRepository.buscar(barbeariaId, status, desde, termo, paginaDe(resultado.getTotalPages() - 1));
        }

        return resultado;
    }

    private Pageable paginaDe(int numero) {
        return PageRequest.of(Math.max(numero, 0), 7, Sort.by("nome").ascending());
    }

    public Optional<Cliente> buscarPorIdDaBarbearia(Long id, Long barbeariaId) {

        return clienteRepository.findByIdAndBarbeariaId(id, barbeariaId);
    }

    public Cliente atualizarCliente(Long id, Cliente dadosatualizados) {
        Cliente cliente = clienteRepository.findById(id).orElseThrow(() -> new RuntimeException("Cliente não encontrado."));

        cliente.setNome(dadosatualizados.getNome());
        cliente.setTelefone(dadosatualizados.getTelefone());
        cliente.setEmail(dadosatualizados.getEmail());
        cliente.setDataNascimento(dadosatualizados.getDataNascimento());
        cliente.setObservacoes(dadosatualizados.getObservacoes());

        return clienteRepository.save(cliente);
    }

    public long calcularTotalVisitas(Long clienteId) {

        List<Agendamento> agendamentos = agendamentoRepository.findByClienteId(clienteId);

        return agendamentos.stream().filter(a -> a.getStatus() == Agendamento.Status.CONCLUIDO).count();
    }

    public BigDecimal calcularValorTotalGasto(Long clienteId) {

        List<Agendamento> agendamentos = agendamentoRepository.findByClienteId(clienteId);

        return agendamentos.stream().filter(a -> a.getStatus() == Agendamento.Status.CONCLUIDO).map(Agendamento::getValorCobrado).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Optional<LocalDateTime> buscarUltimaVisita(Long clienteId) {

        List<Agendamento> agendamentos = agendamentoRepository.findByClienteId(clienteId);

        return agendamentos.stream().filter(a -> a.getStatus() == Agendamento.Status.CONCLUIDO).map(Agendamento::getDataHoraInicio).max(Comparator.naturalOrder());
    }
}