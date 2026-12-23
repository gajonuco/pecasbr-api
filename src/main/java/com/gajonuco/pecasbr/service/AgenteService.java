
package com.gajonuco.pecasbr.service;

import com.gajonuco.pecasbr.dto.AcaoSugerida;
import com.gajonuco.pecasbr.dto.AgenteMensagemResponse;
import com.gajonuco.pecasbr.dto.ResultadoAcao;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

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
            List<ResultadoAcao> resultados
    ) {
        String textoParaOAgente = resultados != null && !resultados.isEmpty()
                ? montarTextoDeConfirmacao(resultados)
                : mensagem;

        String resposta;
        List<AcaoSugerida> acoes;

        // Consome no finally: se o modelo falhar depois de uma ferramenta registrar
        // a ação, ela não pode ficar no ThreadLocal para a próxima requisição.
        try {
            resposta = geminiAssistant.chat(sessionId, textoParaOAgente);
        } finally {
            acoes = acaoSugeridaHolder.consumir();
        }

        if (!acoes.isEmpty()) {
            return new AgenteMensagemResponse(null, acoes.get(0), acoes);
        }

        return new AgenteMensagemResponse(resposta, null);
    }

    private String montarTextoDeConfirmacao(List<ResultadoAcao> resultados) {
        // O prefixo e os campos são os que o prompt do GeminiAssistant ensina a ler.
        return "[Confirmação do sistema]\n" + resultados.stream()
                .map(resultado -> """
                        Operação: %s
                        Sucesso: %s
                        Detalhe: %s
                        """.formatted(resultado.tipo(), resultado.sucesso(), resultado.detalhe()))
                .collect(Collectors.joining("\n"));
    }
}
