package com.br.eduardo.Foco_Nos_Estudos_Spring_boot.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.br.eduardo.Foco_Nos_Estudos_Spring_boot.database.model.MateriaEntity;
import com.br.eduardo.Foco_Nos_Estudos_Spring_boot.database.model.TarefaEntity;
import com.br.eduardo.Foco_Nos_Estudos_Spring_boot.database.repository.IMateriaRepository;
import com.br.eduardo.Foco_Nos_Estudos_Spring_boot.database.repository.ITarefaRepository;
import com.br.eduardo.Foco_Nos_Estudos_Spring_boot.dto.request.TarefaRequest;
import com.br.eduardo.Foco_Nos_Estudos_Spring_boot.dto.response.TarefaResponse;
import com.br.eduardo.Foco_Nos_Estudos_Spring_boot.enums.PrioridadeTarefa;
import com.br.eduardo.Foco_Nos_Estudos_Spring_boot.enums.StatusTarefa;

@ExtendWith(MockitoExtension.class)
class TarefaServiceTest {

    private static final Long USUARIO_ID = 7L;
    private static final Long MATERIA_ID = 5L;
    private static final Long TAREFA_ID = 10L;
    private static final LocalDate PRAZO = LocalDate.of(2026, 1, 14);
    private static final LocalTime FIM_DO_DIA = LocalTime.of(23, 59, 59, 999_000_000);
    private static final Clock CLOCK = Clock.fixed(
            Instant.parse("2026-01-15T12:00:00Z"),
            ZoneOffset.UTC);

    @Mock
    private ITarefaRepository tarefaRepository;

    @Mock
    private IMateriaRepository materiaRepository;

    private TarefaService tarefaService;

    @BeforeEach
    void setUp() {
        tarefaService = new TarefaService(
                tarefaRepository,
                materiaRepository,
                new ValidadorTarefa(CLOCK),
                CLOCK);
    }

    @Test
    void permiteEditarTarefaAtrasadaSemAlterarODiaDoPrazo() {
        MateriaEntity materia = new MateriaEntity();
        materia.setId(MATERIA_ID);
        materia.setNome("Matemática");

        TarefaEntity atual = new TarefaEntity();
        atual.setId(TAREFA_ID);
        atual.setMateria(materia);
        atual.setTitulo("Revisar capítulo");
        atual.setDataPrazo(PRAZO.atTime(9, 0));
        atual.setStatus(StatusTarefa.PENDENTE);
        atual.setPrioridade(PrioridadeTarefa.MEDIA);

        when(tarefaRepository.findByIdAndMateriaUsuarioId(TAREFA_ID, USUARIO_ID))
                .thenReturn(Optional.of(atual));
        when(materiaRepository.findByIdAndUsuarioId(MATERIA_ID, USUARIO_ID))
                .thenReturn(Optional.of(materia));
        when(tarefaRepository.save(any(TarefaEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TarefaRequest request = new TarefaRequest(
                "Revisar capítulo atualizado",
                null,
                PRAZO,
                StatusTarefa.PENDENTE,
                PrioridadeTarefa.MEDIA,
                MATERIA_ID);

        TarefaResponse resposta = tarefaService.atualizar(USUARIO_ID, TAREFA_ID, request);

        assertEquals(PRAZO.atTime(FIM_DO_DIA), resposta.getDataPrazo());
        assertTrue(resposta.isAtrasada());
    }
}
