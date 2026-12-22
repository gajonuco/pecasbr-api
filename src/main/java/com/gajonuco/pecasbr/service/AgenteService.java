
package com.gajonuco.pecasbr.service;

import com.gajonuco.pecasbr.dto.AcaoSugerida;
import com.gajonuco.pecasbr.dto.AgenteMensagemResponse;
import com.gajonuco.pecasbr.dto.ResultadoAcao;
import org.springframework.stereotype.Service;

@Service
public class AgenteService {

    private final GeminiAssistant geminiAssistant;
    private final AcaoSugeridaHolder acaoSugeridaHolder;

    public AgenteService(
            GeminiAssistant geminiAssistant,
            AcaoSugeridaHolder acaoSugeridaHolder
    ) {
        this.geminiAssistant = geminiAssistant;
        this.acaoSugeridaHolder = acaoSugeridaHolder;
    }

    public AgenteMensagemResponse responder(
            String sessionId,
            String mensagem,
            ResultadoAcao resultadoAcao
    ) {
        String textoParaOAgente = resultadoAcao != null
                ? montarTextoDeConfirmacao(resultadoAcao)
                : mensagem;

        String resposta;
        AcaoSugerida acao;

        // Consomê no finally: se o modelo falhar depois de uma ferramenta registrar
        // a ação, ela não pode ficar no ThreadLocal para a próxima requisição.
        try {
            resposta = geminiAssistant.chat(sessionId, textoParaOAgente);
        } finally {
            acao = acaoSugeridaHolder.consumir();
        }

        if (acao != null) {
            return new AgenteMensagemResponse(null, acao);
        }

        return new AgenteMensagemResponse(resposta, null);
    }

    private String montarTextoDeConfirmacao(ResultadoAcao resultadoAcao) {
        // O prefixo e os campos são os que o prompt do GeminiAssistant ensina a ler.
        return """
                [Confirmação do sistema]
                Operação: %s
                Sucesso: %s
                Detalhe: %s
                """.formatted(
                resultadoAcao.tipo(),
                resultadoAcao.sucesso(),
                resultadoAcao.detalhe());
    }
}
