package com.cortae.cortae.repository;

import com.cortae.cortae.model.Cliente;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    List<Cliente> findByBarbeariaId(Long barbeariaId);

    List<Cliente> findByNomeContainingIgnoreCase(String nome);

    Optional<Cliente> findByIdAndBarbeariaId(Long id, Long barbeariaId);

    @Query("""
            SELECT c FROM Cliente c
            WHERE c.barbearia.id = :barbeariaId
              AND (:status IS NULL OR c.status = :status)
              AND (:desde IS NULL OR c.dataCriacao >= :desde)
              AND (:busca IS NULL
                   OR LOWER(c.nome) LIKE LOWER(CONCAT('%', :busca, '%'))
                   OR c.telefone LIKE CONCAT('%', :busca, '%'))
            """)
    Page<Cliente> buscar(@Param("barbeariaId") Long barbeariaId,
                         @Param("status") Cliente.Status status,
                         @Param("desde") LocalDateTime desde,
                         @Param("busca") String busca,
                         Pageable pageable);

    long countByBarbeariaIdAndDataCriacaoGreaterThanEqualAndDataCriacaoLessThan(Long barbeariaId, LocalDateTime inicio, LocalDateTime fim);
}