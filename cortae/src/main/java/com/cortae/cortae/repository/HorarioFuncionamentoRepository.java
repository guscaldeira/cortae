package com.cortae.cortae.repository;

import com.cortae.cortae.model.HorarioFuncionamento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;

public interface HorarioFuncionamentoRepository extends JpaRepository<HorarioFuncionamento, Long> {

    List<HorarioFuncionamento> findByBarbeariaId(Long barbeariaId);

    Optional<HorarioFuncionamento> findByBarbeariaIdAndDiaSemana(Long barbeariaId, DayOfWeek diaSemana);
    
}
