package com.gajonuco.pecasbr.service;


import com.gajonuco.pecasbr.dto.AcaoSugerida;
import com.gajonuco.pecasbr.dto.AgenteMensagemResponse;
import com.gajonuco.pecasbr.dto.ResultadoAcao;
import com.gajonuco.pecasbr.dto.TipoAcaoAgente;
import org.junit.jupiter.api.Test;

import java.util.List;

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

    @Test
    void naoDeveConfirmarRemocaoSemResultadoAcao() {
        AcaoSugerida remocao =
                new AcaoSugerida(TipoAcaoAgente.REMOVER_CARRINHO, 1, null, "Preta", "G");
        AgenteService agenteService = new AgenteService((sessionId, mensagem) -> {
            acaoSugeridaHolder.definir(remocao);
            return "Pronto, removi o item!";
        }, acaoSugeridaHolder);

        AgenteMensagemResponse resposta =
                agenteService.responder("sessao-a", "tire a calça", null);

        assertThat(resposta.resposta()).isNull();
        assertThat(resposta.acaoSugerida()).isEqualTo(remocao);
    }

    @Test
    void deveEnviarFalhaDaRemocaoAoAgenteNoFormatoDoPrompt() {
        StringBuilder recebido = new StringBuilder();
        AgenteService agenteService = new AgenteService((sessionId, mensagem) -> {
            recebido.append(mensagem);
            return "Esse item não está no seu carrinho.";
        }, acaoSugeridaHolder);

        agenteService.responder("sessao-a", null, List.of(
                new ResultadoAcao(TipoAcaoAgente.ADICIONAR_CARRINHO, true, "Calça G adicionada"),
                new ResultadoAcao(TipoAcaoAgente.REMOVER_CARRINHO, false,
                        "Esse produto não está no carrinho")));

        assertThat(recebido.toString()).contains(
                "[Confirmação do sistema]",
                "Detalhe: Calça G adicionada",
                "Operação: REMOVER_CARRINHO",
                "Sucesso: false",
                "Detalhe: Esse produto não está no carrinho");
    }

    @Test
    void deveDevolverTodasAsAcoesNaOrdem() {
        AcaoSugerida tamanhoGg =
                new AcaoSugerida(TipoAcaoAgente.ADICIONAR_CARRINHO, 1, 1, "Preta", "GG");
        AgenteService agenteService = new AgenteService((sessionId, mensagem) -> {
            acaoSugeridaHolder.definir(acao);
            acaoSugeridaHolder.definir(tamanhoGg);
            return "Vou adicionar.";
        }, acaoSugeridaHolder);

        AgenteMensagemResponse resposta =
                agenteService.responder("sessao-a", "um G e um GG", null);

        assertThat(resposta.acoesSugeridas()).containsExactly(acao, tamanhoGg);
        assertThat(resposta.acaoSugerida()).isEqualTo(acao);
    }
}
