package com.plantoes.plantoes_api.controller;

import com.plantoes.plantoes_api.dto.DTOs.*;
import com.plantoes.plantoes_api.service.PlantaoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/plantoes")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PlantaoController {

    private final PlantaoService plantaoService;

    // POST /api/plantoes
    @PostMapping
    public ResponseEntity<PlantaoResponse> criar(
            @Valid @RequestBody PlantaoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(plantaoService.criar(request));
    }

    // DELETE /api/plantoes/1
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        plantaoService.excluir(id);
        return ResponseEntity.noContent().build();
    }

    // DELETE /api/plantoes?profissionalId=1&data=2026-05-25
    @DeleteMapping("/por-data")
    public ResponseEntity<Void> excluirPorData(
            @RequestParam Long profissionalId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        plantaoService.excluirPorData(profissionalId, data);
        return ResponseEntity.noContent().build();
    }

    // GET /api/plantoes/escala?dataInicio=2024-06-10
    @GetMapping("/escala")
    public ResponseEntity<EscalaSemanalResponse> escalaSemanal(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio) {
        return ResponseEntity.ok(plantaoService.listarEscalaSemanal(dataInicio));
    }
}
