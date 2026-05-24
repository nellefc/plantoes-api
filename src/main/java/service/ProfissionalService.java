package com.plantoes.plantoes_api.service;

import com.plantoes.plantoes_api.dto.DTOs.*;
import com.plantoes.plantoes_api.exception.RegraDeNegocioException;
import com.plantoes.plantoes_api.model.Categoria;
import com.plantoes.plantoes_api.model.Profissional;
import com.plantoes.plantoes_api.repository.PlantaoRepository;
import com.plantoes.plantoes_api.repository.ProfissionalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class ProfissionalService {

    private final ProfissionalRepository profissionalRepository;
    private final PlantaoRepository plantaoRepository;

    public ProfissionalResponse criar(ProfissionalRequest request) {
        if (profissionalRepository.existsByRegistro(request.getRegistro())) {
            throw new RegraDeNegocioException(
                    "Já existe um profissional com o registro " + request.getRegistro()
            );
        }
        Profissional profissional = Profissional.builder()
                .nome(request.getNome())
                .registro(request.getRegistro())
                .categoria(request.getCategoria())
                .cargaHorariaSemanal(request.getCargaHorariaSemanal())
                .build();
        return toResponse(profissionalRepository.save(profissional), 0);
    }

    public List<ProfissionalResponse> listar(Categoria categoria) {
        List<Profissional> lista = (categoria != null)
                ? profissionalRepository.findByCategoriaOrderByNomeAsc(categoria)
                : profissionalRepository.findAllByOrderByNomeAsc();

        LocalDate inicio = LocalDate.now().with(DayOfWeek.MONDAY);
        LocalDate fim = inicio.plusDays(6);

        return lista.stream()
                .map(p -> {
                    int horas = plantaoRepository.somarHorasSemana(p.getId(), inicio, fim);
                    return toResponse(p, horas);
                })
                .toList();
    }

    public ProfissionalResponse buscarPorId(Long id) {
        Profissional p = profissionalRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Profissional não encontrado: " + id));
        LocalDate inicio = LocalDate.now().with(DayOfWeek.MONDAY);
        LocalDate fim = inicio.plusDays(6);
        int horas = plantaoRepository.somarHorasSemana(id, inicio, fim);
        return toResponse(p, horas);
    }

    public ProfissionalResponse atualizar(Long id, ProfissionalRequest request) {
        Profissional profissional = profissionalRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Profissional não encontrado: " + id));
        if (!profissional.getRegistro().equals(request.getRegistro())
                && profissionalRepository.existsByRegistro(request.getRegistro())) {
            throw new RegraDeNegocioException(
                    "Já existe um profissional com o registro " + request.getRegistro()
            );
        }
        profissional.setNome(request.getNome());
        profissional.setRegistro(request.getRegistro());
        profissional.setCategoria(request.getCategoria());
        profissional.setCargaHorariaSemanal(request.getCargaHorariaSemanal());
        return toResponse(profissionalRepository.save(profissional), 0);
    }

    public void excluir(Long id) {
        if (!profissionalRepository.existsById(id)) {
            throw new NoSuchElementException("Profissional não encontrado: " + id);
        }
        profissionalRepository.deleteById(id);
    }

    // Converte entidade para DTO de resposta
    private ProfissionalResponse toResponse(Profissional p, int horasAlocadas) {
        return ProfissionalResponse.builder()
                .id(p.getId())
                .nome(p.getNome())
                .registro(p.getRegistro())
                .categoria(p.getCategoria())
                .cargaHorariaSemanal(p.getCargaHorariaSemanal())
                .horasAlocadasSemana(horasAlocadas)
                .limiteAtingido(horasAlocadas >= p.getCargaHorariaSemanal())
                .build();
    }
}
