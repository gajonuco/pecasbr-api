package com.gajonuco.pecasbr.service;


import com.gajonuco.pecasbr.dto.AcaoSugerida;
import com.gajonuco.pecasbr.dto.AgenteMensagemResponse;
import com.gajonuco.pecasbr.dto.TipoAcaoAgente;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;


 class AgenteServiceTest {

    private final AcaoSugeridaHolder acaoSugeridaHolder = new AcaoSugeridaHolder();
    private final AcaoSugerida acao =
            new AcaoSugerida(TipoAcaoAgente.ADICIONAR_CARRINHO, 1, 1, "Preta", "G");

    @Test
    void deveDevolverAcaoRegistradaNaPropriaRequisicao() {
        AgenteService agenteService = new AgenteService((sessionId, mensagem) -> {
            acaoSugeridaHolder.definir(acao);
            return "Vou adicionar.";
        }, acaoSugeridaHolder);

        AgenteMensagemResponse resposta =
                agenteService.responder("sessao-a", "quero a calça", null);

        assertThat(resposta.acaoSugerida()).isEqualTo(acao);
        assertThat(resposta.resposta()).isNull();
    }

    @Test
    void deveDescartarAcaoPendenteQuandoModeloFalha() {
        AgenteService agenteService = new AgenteService((sessionId, mensagem) -> {
            if ("sessao-a".equals(sessionId)) {
                acaoSugeridaHolder.definir(acao);
                throw new IllegalStateException("falha simulada");
            }
            return "Olá!";
        }, acaoSugeridaHolder);

        assertThatThrownBy(() -> agenteService.responder("sessao-a", "quero a calça", null))
                .hasMessage("falha simulada");

        AgenteMensagemResponse resposta = agenteService.responder("sessao-b", "oi", null);

        assertThat(resposta.acaoSugerida()).isNull();
        assertThat(resposta.resposta()).isEqualTo("Olá!");
    }
}