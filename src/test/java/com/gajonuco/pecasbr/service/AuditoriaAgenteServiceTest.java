package com.gajonuco.pecasbr.service;

import com.gajonuco.pecasbr.dao.AuditoriaAgenteDAO;
import com.gajonuco.pecasbr.dto.AgenteMensagemRequest;
import com.gajonuco.pecasbr.dto.AgenteMensagemResponse;
import com.gajonuco.pecasbr.model.AuditoriaAgente;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuditoriaAgenteServiceTest {

    @Mock
    private AuditoriaAgenteDAO dao;

    private AuditoriaAgenteService auditoria;

    private final AgenteMensagemRequest request =
            new AgenteMensagemRequest("sessao-1", "meu CPF é 123.456.789-09", null);

    @BeforeEach
    void preparar() {
        auditoria = new AuditoriaAgenteService(dao, 90, "modelo-de-teste");
    }

    @Test
    void deveGravarAInteracaoComDadosMascarados() {
        auditoria.registrar(request, "cliente@exemplo.com",
                new AgenteMensagemResponse("Certo!", null), null, 15);

        ArgumentCaptor<AuditoriaAgente> gravado = ArgumentCaptor.forClass(AuditoriaAgente.class);
        verify(dao).save(gravado.capture());
        assertEquals("meu CPF é [CPF]", gravado.getValue().getMensagem());
        assertEquals("cliente@exemplo.com", gravado.getValue().getCliente());
        assertEquals("Certo!", gravado.getValue().getResposta());
    }

    @Test
    void falhaAoGravarNaoDeveInterromperOAtendimento() {
        when(dao.save(any())).thenThrow(new IllegalStateException("banco fora"));

        assertDoesNotThrow(() -> auditoria.registrar(request, null, null, new RuntimeException(), 1));
    }

    @Test
    void deveApagarRegistrosComMaisDeNoventaDias() {
        auditoria.apagarExpirados();

        ArgumentCaptor<LocalDateTime> limite = ArgumentCaptor.forClass(LocalDateTime.class);
        verify(dao).apagarAnterioresA(limite.capture());
        assertTrue(limite.getValue().isBefore(LocalDateTime.now().minusDays(89)));
        assertTrue(limite.getValue().isAfter(LocalDateTime.now().minusDays(91)));
    }
}
