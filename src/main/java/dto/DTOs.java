package com.plantoes.plantoes_api.dto;

import com.plantoes.plantoes_api.model.Categoria;
import com.plantoes.plantoes_api.model.Turno;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class DTOs {

    // ---- Profissional Request (o que chega na API) ----
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProfissionalRequest {
        @NotBlank(message = "Nome é obrigatório")
        private String nome;

        @NotBlank(message = "CRM/COREN é obrigatório")
        private String registro;

        @NotNull(message = "Categoria é obrigatória")
        private Categoria categoria;

        @NotNull(message = "Carga horária é obrigatória")
        @Min(value = 1, message = "Carga horária deve ser maior que zero")
        private Integer cargaHorariaSemanal;
    }

    // ---- Profissional Response (o que a API devolve) ----
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ProfissionalResponse {
        private Long id;
        private String nome;
        private String registro;
        private Categoria categoria;
        private Integer cargaHorariaSemanal;
        private Integer horasAlocadasSemana;
        private boolean limiteAtingido;
    }

    // ---- Plantão Request ----
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PlantaoRequest {
        @NotNull(message = "Profissional é obrigatório")
        private Long profissionalId;

        @NotNull(message = "Data é obrigatória")
        private LocalDate data;

        @NotNull(message = "Turno é obrigatório")
        private Turno turno;
    }

    // ---- Plantão Response ----
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PlantaoResponse {
        private Long id;
        private Long profissionalId;
        private String profissionalNome;
        private LocalDate data;
        private Turno turno;
        private Integer horasTurno;
    }

    // ---- Escala Semanal Response ----
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class EscalaSemanalResponse {
        private LocalDate semanaInicio;
        private LocalDate semanaFim;
        private List<ProfissionalEscala> profissionais;
    }

    // ---- Profissional na grade semanal ----
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ProfissionalEscala {
        private Long id;
        private String nome;
        private String registro;
        private Categoria categoria;
        private Integer cargaHorariaSemanal;
        private Integer horasAlocadas;
        private boolean limiteAtingido;
        // Chave: "2024-06-10", Valor: turno alocado ou null
        private Map<String, Long> plantaoIdPorDia;   // id do plantão por dia
        private Map<String, Turno> plantoesPorDia;   // turno por dia
    }
}