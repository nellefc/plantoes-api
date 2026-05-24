package com.plantoes.plantoes_api.service;

import com.plantoes.plantoes_api.dto.DTOs.*;
import com.plantoes.plantoes_api.exception.RegraDeNegocioException;
import com.plantoes.plantoes_api.model.Plantao;
import com.plantoes.plantoes_api.model.Profissional;
import com.plantoes.plantoes_api.model.Turno;
import com.plantoes.plantoes_api.repository.PlantaoRepository;
import com.plantoes.plantoes_api.repository.ProfissionalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PlantaoService {

    private final PlantaoRepository plantaoRepository;
    private final ProfissionalRepository profissionalRepository;

    public PlantaoResponse criar(PlantaoRequest request) {
        Profissional profissional = profissionalRepository.findById(request.getProfissionalId())
                .orElseThrow(() -> new NoSuchElementException(
                        "Profissional não encontrado: " + request.getProfissionalId()
                ));

        // Regra 1: não pode ter dois plantões no mesmo dia e turno
        validarConflitoDeTurno(request.getProfissionalId(), request.getData(), request.getTurno());

        // Regra 2: não pode ultrapassar a carga horária semanal
        validarCargaHoraria(profissional, request.getData(), request.getTurno());

        Plantao plantao = Plantao.builder()
                .profissional(profissional)
                .data(request.getData())
                .turno(request.getTurno())
                .build();

        return toResponse(plantaoRepository.save(plantao));
    }

    public void excluir(Long id) {
        if (!plantaoRepository.existsById(id)) {
            throw new NoSuchElementException("Plantão não encontrado: " + id);
        }
        plantaoRepository.deleteById(id);
    }

    public void excluirPorData(Long profissionalId, LocalDate data) {
        Plantao plantao = plantaoRepository.findByProfissionalIdAndData(profissionalId, data)
                .orElseThrow(() -> new NoSuchElementException(
                        "Plantão não encontrado para o profissional " + profissionalId + " na data " + data
                ));
        plantaoRepository.deleteById(plantao.getId());
    }

    public EscalaSemanalResponse listarEscalaSemanal(LocalDate dataInicio) {
        LocalDate inicio = dataInicio.with(DayOfWeek.MONDAY);
        LocalDate fim = inicio.plusDays(6);

        List<Plantao> plantoes = plantaoRepository.findByPeriodo(inicio, fim);
        List<Profissional> profissionais = profissionalRepository.findAllByOrderByNomeAsc();
        DateTimeFormatter fmt = DateTimeFormatter.ISO_LOCAL_DATE;

        List<ProfissionalEscala> escalas = profissionais.stream().map(prof -> {
            Map<String, Turno> plantoesPorDia = new LinkedHashMap<>();
            // Inicializa todos os dias da semana como null
            for (int i = 0; i < 7; i++) {
                plantoesPorDia.put(inicio.plusDays(i).format(fmt), null);
            }
            int horasAlocadas = 0;
            Map<String, Long> plantaoIdPorDia = new LinkedHashMap<>();
            for (int i = 0; i < 7; i++) {
                plantaoIdPorDia.put(inicio.plusDays(i).format(fmt), null);
            }

            for (Plantao p : plantoes) {
                if (p.getProfissional().getId().equals(prof.getId())) {
                    plantoesPorDia.put(p.getData().format(fmt), p.getTurno());
                    plantaoIdPorDia.put(p.getData().format(fmt), p.getId());
                    horasAlocadas += p.getTurno().getHoras();
                }
            }
            return ProfissionalEscala.builder()
                    .id(prof.getId())
                    .nome(prof.getNome())
                    .registro(prof.getRegistro())
                    .categoria(prof.getCategoria())
                    .cargaHorariaSemanal(prof.getCargaHorariaSemanal())
                    .horasAlocadas(horasAlocadas)
                    .limiteAtingido(horasAlocadas >= prof.getCargaHorariaSemanal())
                    .plantoesPorDia(plantoesPorDia)
                    .plantaoIdPorDia(plantaoIdPorDia)
                    .build();
        }).collect(Collectors.toList());

        return EscalaSemanalResponse.builder()
                .semanaInicio(inicio)
                .semanaFim(fim)
                .profissionais(escalas)
                .build();
    }

    // Regra 1: conflito de turno no mesmo dia
    public void validarConflitoDeTurno(Long profissionalId, LocalDate data, Turno turno) {
        if (plantaoRepository.existsByProfissionalIdAndDataAndTurno(profissionalId, data, turno)) {
            throw new RegraDeNegocioException(
                    "Profissional já possui plantão no turno " + turno + " no dia " + data
            );
        }
        if (plantaoRepository.existsByProfissionalIdAndData(profissionalId, data)) {
            throw new RegraDeNegocioException(
                    "Profissional já possui um plantão no dia " + data + ". Não é permitido dois plantões no mesmo dia."
            );
        }
    }

    // Regra 2: limite de carga horária semanal
    public void validarCargaHoraria(Profissional profissional, LocalDate data, Turno turno) {
        LocalDate inicio = data.with(DayOfWeek.MONDAY);
        LocalDate fim = inicio.plusDays(6);
        int horasJaAlocadas = plantaoRepository.somarHorasSemana(
                profissional.getId(), inicio, fim
        );
        int horasNovoPlantao = turno.getHoras();
        if (horasJaAlocadas + horasNovoPlantao > profissional.getCargaHorariaSemanal()) {
            throw new RegraDeNegocioException(
                    "Profissional atingiria " + (horasJaAlocadas + horasNovoPlantao) +
                            "h na semana, ultrapassando a carga contratada de " +
                            profissional.getCargaHorariaSemanal() + "h"
            );
        }
    }

    private PlantaoResponse toResponse(Plantao p) {
        return PlantaoResponse.builder()
                .id(p.getId())
                .profissionalId(p.getProfissional().getId())
                .profissionalNome(p.getProfissional().getNome())
                .data(p.getData())
                .turno(p.getTurno())
                .horasTurno(p.getTurno().getHoras())
                .build();
    }
}
