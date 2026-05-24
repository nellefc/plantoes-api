package com.plantoes.plantoes_api.controller;

import com.plantoes.plantoes_api.dto.DTOs.*;
import com.plantoes.plantoes_api.model.Categoria;
import com.plantoes.plantoes_api.service.ProfissionalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/profissionais")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ProfissionalController {

    private final ProfissionalService profissionalService;

    // POST /api/profissionais
    @PostMapping
    public ResponseEntity<ProfissionalResponse> criar(
            @Valid @RequestBody ProfissionalRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(profissionalService.criar(request));
    }

    // GET /api/profissionais?categoria=MEDICO
    @GetMapping
    public ResponseEntity<List<ProfissionalResponse>> listar(
            @RequestParam(required = false) Categoria categoria) {
        return ResponseEntity.ok(profissionalService.listar(categoria));
    }

    // GET /api/profissionais/1
    @GetMapping("/{id}")
    public ResponseEntity<ProfissionalResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(profissionalService.buscarPorId(id));
    }

    // PUT /api/profissionais/1
    @PutMapping("/{id}")
    public ResponseEntity<ProfissionalResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody ProfissionalRequest request) {
        return ResponseEntity.ok(profissionalService.atualizar(id, request));
    }

    // DELETE /api/profissionais/1
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        profissionalService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}