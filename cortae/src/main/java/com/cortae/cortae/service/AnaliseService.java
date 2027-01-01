package com.cortae.cortae.service;

import com.cortae.cortae.dto.AnalisePico;
import com.cortae.cortae.model.HorarioFuncionamento;
import com.cortae.cortae.repository.HorarioFuncionamentoRepository;
import com.cortae.cortae.dto.AnaliseBarbeiro;
import com.cortae.cortae.dto.AnaliseDados;
import com.cortae.cortae.dto.AnaliseServico;
import com.cortae.cortae.dto.Periodo;
import com.cortae.cortae.model.Agendamento;
import com.cortae.cortae.model.Equipe;
import com.cortae.cortae.repository.AgendamentoRepository;
import com.cortae.cortae.repository.ClienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.format.DateTimeFormatter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import com.cortae.cortae.dto.AnaliseGrafico;
import java.util.ArrayList;
import java.util.Arrays;

@Service
public class AnaliseService {
    
    private static final int LIMITE_SERVICOS = 5;
    
    private final AgendamentoRepository agendamentoRepository;
    private final ClienteRepository clienteRepository;
    private final HorarioFuncionamentoRepository horarioFuncionamentoRepository;
    private static final List<String> DIAS_DA_SEMANA = List.of("Seg", "Ter", "Qua", "Qui", "Sex", "Sáb", "Dom");

    private static final DateTimeFormatter FORMATO_DIA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");

    public AnaliseService(AgendamentoRepository agendamentoRepository, ClienteRepository clienteRepository, HorarioFuncionamentoRepository horarioFuncionamentoRepository) {
        this.agendamentoRepository = agendamentoRepository;
        this.clienteRepository = clienteRepository;
        this.horarioFuncionamentoRepository = horarioFuncionamentoRepository;
    }

    @Transactional(readOnly = true)
    public AnaliseDados analisar(Long barbeariaId, Periodo periodo) {
        LocalDate hoje = LocalDate.now();
        LocalDate inicio = periodo.inicioDe(hoje);
        LocalDate fim = periodo.somar(inicio, 1);
        LocalDate inicioAnterior = periodo.somar(inicio, -1);
        LocalDate fimAnterior = inicioAnterior.plusDays(ChronoUnit.DAYS.between(inicio, hoje) + 1);
        if (fimAnterior.isAfter(inicio)) {
            fimAnterior = inicio;
        }

        List<Agendamento> atuais = agendamentos(barbeariaId, inicio, fim);
        List<Agendamento> anteriores = agendamentos(barbeariaId, inicioAnterior, fimAnterior);
        List<Agendamento> anterioresCompletos = agendamentos(barbeariaId, inicioAnterior, inicio);
        List<Agendamento> concluidosAtuais = concluidos(atuais);
        List<Agendamento> concluidosAnteriores = concluidos(anteriores);

        BigDecimal faturamento = somar(concluidosAtuais);
        BigDecimal faturamentoAnterior = somar(concluidosAnteriores);
        BigDecimal ticket = media(faturamento, concluidosAtuais.size());
        BigDecimal ticketAnterior = media(faturamentoAnterior, concluidosAnteriores.size());
        long novosClientes = novosClientes(barbeariaId, inicio, fim);
        long novosClientesAnterior = novosClientes(barbeariaId, inicioAnterior, fimAnterior);

        return new AnaliseDados(
                periodo,
                faturamento,
                variacao(faturamento, faturamentoAnterior),
                ticket,
                variacao(ticket, ticketAnterior),
                novosClientes,
                variacao(BigDecimal.valueOf(novosClientes), BigDecimal.valueOf(novosClientesAnterior)),
                servicos(atuais),
                barbeiros(concluidosAtuais),
                grafico(periodo, inicio, hoje, concluidosAtuais, concluidos(anterioresCompletos)),
                pico(barbeariaId, atuais));
    }

    private List<Agendamento> agendamentos(Long barbeariaId, LocalDate inicio, LocalDate fim) {
        return agendamentoRepository.findDoPeriodo(barbeariaId, inicio.atStartOfDay(), fim.atStartOfDay());
    }

    private long novosClientes(Long barbeariaId, LocalDate inicio, LocalDate fim) {
        return clienteRepository.countByBarbeariaIdAndDataCriacaoGreaterThanEqualAndDataCriacaoLessThan(barbeariaId, inicio.atStartOfDay(), fim.atStartOfDay());
    }

    private List<Agendamento> concluidos(List<Agendamento> agendamentos) {
        return agendamentos.stream().filter(a -> a.getStatus() == Agendamento.Status.CONCLUIDO).toList();
    }

    private BigDecimal somar(List<Agendamento> agendamentos) {
        return agendamentos.stream().map(Agendamento::getValorCobrado).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal media(BigDecimal total, int quantidade) {
        if (quantidade == 0) {
            return BigDecimal.ZERO;
        }
        return total.divide(BigDecimal.valueOf(quantidade), 2, RoundingMode.HALF_UP);
    }

    private BigDecimal variacao(BigDecimal atual, BigDecimal anterior) {
        if (anterior.signum() == 0) {
            return null;
        }
        return atual.subtract(anterior).multiply(BigDecimal.valueOf(100)).divide(anterior, 1, RoundingMode.HALF_UP);
    }

    private List<AnaliseServico> servicos(List<Agendamento> agendamentos) {
        Map<String, Long> contagem = agendamentos.stream()
                .filter(a -> a.getStatus() != Agendamento.Status.CANCELADO)
                .collect(Collectors.groupingBy(a -> a.getServico().getNome(), Collectors.counting()));
        long maior = contagem.values().stream().mapToLong(Long::longValue).max().orElse(1);
        return contagem.entrySet().stream()
                .sorted(Comparator.comparing((Map.Entry<String, Long> e) -> e.getValue()).reversed().thenComparing(Map.Entry::getKey))
                .limit(LIMITE_SERVICOS)
                .map(e -> new AnaliseServico(e.getKey(), e.getValue(), (int) (e.getValue() * 100 / maior)))
                .toList();
    }

    private List<AnaliseBarbeiro> barbeiros(List<Agendamento> concluidos) {
        Map<Long, List<Agendamento>> porBarbeiro = concluidos.stream()
                .collect(Collectors.groupingBy(a -> a.getBarbeiro().getId()));
        BigDecimal maior = porBarbeiro.values().stream().map(this::somar).max(Comparator.naturalOrder()).orElse(BigDecimal.ZERO);
        return porBarbeiro.values().stream()
                .map(lista -> {
                    Equipe barbeiro = lista.get(0).getBarbeiro();
                    BigDecimal total = somar(lista);
                    int percentual = maior.signum() == 0 ? 0 : total.multiply(BigDecimal.valueOf(100)).divide(maior, 0, RoundingMode.HALF_UP).intValue();
                    return new AnaliseBarbeiro(barbeiro.getNome(), iniciais(barbeiro.getNome()), lista.size(), total, percentual);
                })
                .sorted(Comparator.comparing(AnaliseBarbeiro::getFaturamento).reversed())
                .toList();
    }

    private String iniciais(String nome) {
        String[] partes = nome.trim().split("\\s+");
        String primeira = partes[0].substring(0, 1);
        String ultima = partes.length > 1 ? partes[partes.length - 1].substring(0, 1) : "";
        return (primeira + ultima).toUpperCase();
    }

    private AnaliseGrafico grafico(Periodo periodo, LocalDate inicio, LocalDate hoje, List<Agendamento> atuais, List<Agendamento> anteriores) {
        LocalDate inicioAnterior = periodo.somar(inicio, -1);
        int pontosAtual = periodo.quantidadeDePontos(inicio);
        int pontosAnterior = periodo.quantidadeDePontos(inicioAnterior);
        int pontos = Math.max(pontosAtual, pontosAnterior);
        BigDecimal[] somaAtual = somarPorPonto(periodo, atuais, pontos);
        BigDecimal[] somaAnterior = somarPorPonto(periodo, anteriores, pontos);
        int ultimoPonto = periodo.indice(hoje.atStartOfDay());
        List<BigDecimal> atual = new ArrayList<>();
        List<BigDecimal> anterior = new ArrayList<>();
        boolean temDados = false;
        for (int i = 0; i < pontos; i++) {
            atual.add(i < pontosAtual && i <= ultimoPonto ? somaAtual[i] : null);
            anterior.add(i < pontosAnterior ? somaAnterior[i] : null);
            if (somaAtual[i].signum() > 0 || somaAnterior[i].signum() > 0) {
                temDados = true;
            }
        }
        LocalDate baseDosRotulos = pontosAnterior > pontosAtual ? inicioAnterior : inicio;
        return new AnaliseGrafico(periodo.rotulos(baseDosRotulos), atual, anterior, temDados);
    }

    private BigDecimal[] somarPorPonto(Periodo periodo, List<Agendamento> agendamentos, int pontos) {
        BigDecimal[] soma = new BigDecimal[pontos];
        Arrays.fill(soma, BigDecimal.ZERO);
        for (Agendamento a : agendamentos) {
            int indice = periodo.indice(a.getDataHoraInicio());
            if (indice < pontos) {
                soma[indice] = soma[indice].add(a.getValorCobrado());
            }
        }
        return soma;
    }

    private AnalisePico pico(Long barbeariaId, List<Agendamento> atuais) {
        List<Agendamento> validos = atuais.stream().filter(a -> a.getStatus() != Agendamento.Status.CANCELADO).toList();
        if (validos.isEmpty()) {
            return new AnalisePico(List.of(), List.of(), List.of(), false);
        }
        int primeira = validos.stream().mapToInt(a -> a.getDataHoraInicio().getHour()).min().getAsInt();
        int ultima = validos.stream().mapToInt(a -> a.getDataHoraInicio().getHour()).max().getAsInt();
        for (HorarioFuncionamento h : horarioFuncionamentoRepository.findByBarbeariaId(barbeariaId)) {
            if (h.isAberto() && h.getAbertura() != null && h.getFechamento() != null && h.getFechamento().isAfter(h.getAbertura())) {
                primeira = Math.min(primeira, h.getAbertura().getHour());
                ultima = Math.max(ultima, h.getFechamento().minusMinutes(1).getHour());
            }
        }
        int blocos = (ultima - primeira) / 2 + 1;
        long[][] contagem = new long[7][blocos];
        long maximo = 0;
        for (Agendamento a : validos) {
            int dia = a.getDataHoraInicio().getDayOfWeek().getValue() - 1;
            int bloco = (a.getDataHoraInicio().getHour() - primeira) / 2;
            contagem[dia][bloco]++;
            maximo = Math.max(maximo, contagem[dia][bloco]);
        }
        List<String> horas = new ArrayList<>();
        List<String> faixas = new ArrayList<>();
        for (int b = 0; b < blocos; b++) {
            int inicioBloco = primeira + b * 2;
            horas.add(String.format("%02dh", inicioBloco));
            faixas.add(String.format("%02dh às %02dh", inicioBloco, (inicioBloco + 2) % 24));
        }
        List<AnalisePico.Linha> linhas = new ArrayList<>();
        for (int d = 0; d < 7; d++) {
            List<AnalisePico.Celula> celulas = new ArrayList<>();
            for (int b = 0; b < blocos; b++) {
                long quantidade = contagem[d][b];
                int nivel = quantidade == 0 ? 0 : (int) Math.ceil(quantidade * 4.0 / maximo);
                celulas.add(new AnalisePico.Celula(quantidade, nivel));
            }
            linhas.add(new AnalisePico.Linha(DIAS_DA_SEMANA.get(d), celulas));
        }
        return new AnalisePico(horas, faixas, linhas, true);
    }

    @Transactional(readOnly = true)
    public String exportarCsv(Long barbeariaId, Periodo periodo) {
        LocalDate inicio = periodo.inicioDe(LocalDate.now());
        List<Agendamento> ordenados = agendamentos(barbeariaId, inicio, periodo.somar(inicio, 1)).stream()
                .sorted(Comparator.comparing(Agendamento::getDataHoraInicio))
                .toList();
        StringBuilder csv = new StringBuilder("Data;Hora;Cliente;Serviço;Barbeiro;Status;Valor\r\n");
        for (Agendamento a : ordenados) {
            csv.append(String.join(";",
                    a.getDataHoraInicio().format(FORMATO_DIA),
                    a.getDataHoraInicio().format(FORMATO_HORA),
                    celula(a.getCliente().getNome()),
                    celula(a.getServico().getNome()),
                    celula(a.getBarbeiro().getNome()),
                    rotuloStatus(a.getStatus()),
                    valor(a))).append("\r\n");
        }
        return csv.toString();
    }

    private String celula(String texto) {
        String limpo = texto == null ? "" : texto.replace("\r", " ").replace("\n", " ");
        if (!limpo.isEmpty() && "=+-@\t".indexOf(limpo.charAt(0)) >= 0) {
            limpo = "'" + limpo;
        }
        return "\"" + limpo.replace("\"", "\"\"") + "\"";
    }

    private String valor(Agendamento agendamento) {
        if (agendamento.getStatus() != Agendamento.Status.CONCLUIDO) {
            return "";
        }
        return agendamento.getValorCobrado().setScale(2, RoundingMode.HALF_UP).toPlainString().replace('.', ',');
    }

    private String rotuloStatus(Agendamento.Status status) {
        return switch (status) {
            case PENDENTE -> "Pendente";
            case CONFIRMADO -> "Confirmado";
            case EM_PROGRESSO -> "Em progresso";
            case CONCLUIDO -> "Concluído";
            case CANCELADO -> "Cancelado";
        };
    }
}
