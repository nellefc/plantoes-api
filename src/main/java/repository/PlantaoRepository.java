package com.plantoes.plantoes_api.repository;

import com.plantoes.plantoes_api.model.Plantao;
import com.plantoes.plantoes_api.model.Turno;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PlantaoRepository extends JpaRepository<Plantao, Long> {

    // Verifica se já existe plantão no mesmo dia e turno
    boolean existsByProfissionalIdAndDataAndTurno(
            Long profissionalId, LocalDate data, Turno turno
    );

    // Verifica se já existe qualquer plantão no mesmo dia
    boolean existsByProfissionalIdAndData(Long profissionalId, LocalDate data);

    // Busca todos os plantões de um período (para a grade semanal)
    @Query("SELECT p FROM Plantao p JOIN FETCH p.profissional " +
            "WHERE p.data >= :inicio AND p.data <= :fim")
    List<Plantao> findByPeriodo(
            @Param("inicio") LocalDate inicio,
            @Param("fim") LocalDate fim
    );

    Optional<Plantao> findByProfissionalIdAndData(Long profissionalId, LocalDate data);

    // Soma as horas alocadas de um profissional em uma semana
    @Query("SELECT COALESCE(SUM(CASE p.turno WHEN 'NOITE' THEN 12 ELSE 6 END), 0) " +
            "FROM Plantao p " +
            "WHERE p.profissional.id = :profissionalId " +
            "AND p.data >= :inicio AND p.data <= :fim")
    int somarHorasSemana(
            @Param("profissionalId") Long profissionalId,
            @Param("inicio") LocalDate inicio,
            @Param("fim") LocalDate fim
    );
}
