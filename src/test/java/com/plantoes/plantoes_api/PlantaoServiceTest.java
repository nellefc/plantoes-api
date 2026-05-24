package com.plantoes.plantoes_api;

import com.plantoes.plantoes_api.exception.RegraDeNegocioException;
import com.plantoes.plantoes_api.model.*;
import com.plantoes.plantoes_api.repository.PlantaoRepository;
import com.plantoes.plantoes_api.repository.ProfissionalRepository;
import com.plantoes.plantoes_api.service.PlantaoService;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PlantaoServiceTest {

    @Mock
    private PlantaoRepository plantaoRepository;

    @Mock
    private ProfissionalRepository profissionalRepository;

    @InjectMocks
    private PlantaoService plantaoService;

    private Profissional profissional;

    @BeforeEach
    public void setUp() {
        // Profissional com 20h semanais contratadas
        profissional = Profissional.builder()
                .id(1L)
                .nome("Dr. João")
                .registro("CRM-12345")
                .categoria(Categoria.MEDICO)
                .cargaHorariaSemanal(20)
                .build();
    }

    // =====================================================================
    // Regra 1: conflito de turno no mesmo dia
    // =====================================================================

    @Test
    @DisplayName("Deve lançar exceção quando profissional já tem plantão no mesmo dia e turno")
    public void deveRejeitarPlantaoDuplicadoNoDiaTurno() {
        LocalDate data = LocalDate.of(2024, 6, 10);
        Turno turno = Turno.MANHA;

        // Simula que já existe plantão nesse dia/turno
        when(plantaoRepository.existsByProfissionalIdAndDataAndTurno(1L, data, turno))
                .thenReturn(true);

        // Espera que a exceção seja lançada
        assertThatThrownBy(() ->
                plantaoService.validarConflitoDeTurno(1L, data, turno)
        )
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("já possui plantão no turno MANHA");
    }

    @Test
    @DisplayName("Deve permitir plantão quando não há conflito de turno")
    public void devePermitirPlantaoSemConflito() {
        LocalDate data = LocalDate.of(2024, 6, 10);
        Turno turno = Turno.TARDE;

        // Simula que NÃO existe plantão nesse dia/turno
        when(plantaoRepository.existsByProfissionalIdAndDataAndTurno(1L, data, turno))
                .thenReturn(false);

        // Não deve lançar nenhuma exceção
        assertThatNoException().isThrownBy(() ->
                plantaoService.validarConflitoDeTurno(1L, data, turno)
        );
    }

    // =====================================================================
    // Regra 2: limite de carga horária semanal
    // =====================================================================

    @Test
    @DisplayName("Deve lançar exceção quando plantão ultrapassa carga horária semanal")
    public void deveRejeitarPlantaoQueUltrapassaCargaHoraria() {
        LocalDate data = LocalDate.of(2024, 6, 10);
        Turno turno = Turno.NOITE; // 12h

        // Já tem 18h alocadas, + 12h noturno = 30h > 20h contratadas
        when(plantaoRepository.somarHorasSemana(eq(1L), any(), any()))
                .thenReturn(18);

        assertThatThrownBy(() ->
                plantaoService.validarCargaHoraria(profissional, data, turno)
        )
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("ultrapassando a carga contratada de 20h");
    }

    @Test
    @DisplayName("Deve permitir plantão dentro da carga horária semanal")
    public void devePermitirPlantaoDentroDaCargaHoraria() {
        LocalDate data = LocalDate.of(2024, 6, 10);
        Turno turno = Turno.MANHA; // 6h

        // 12h alocadas + 6h manhã = 18h <= 20h contratadas ✓
        when(plantaoRepository.somarHorasSemana(eq(1L), any(), any()))
                .thenReturn(12);

        assertThatNoException().isThrownBy(() ->
                plantaoService.validarCargaHoraria(profissional, data, turno)
        );
    }

    @Test
    @DisplayName("Deve permitir plantão exatamente no limite da carga horária")
    public void devePermitirPlantaoExatamenteNoLimite() {
        LocalDate data = LocalDate.of(2024, 6, 10);
        Turno turno = Turno.MANHA; // 6h

        // 14h + 6h = 20h exato = limite ✓
        when(plantaoRepository.somarHorasSemana(eq(1L), any(), any()))
                .thenReturn(14);

        assertThatNoException().isThrownBy(() ->
                plantaoService.validarCargaHoraria(profissional, data, turno)
        );
    }
}