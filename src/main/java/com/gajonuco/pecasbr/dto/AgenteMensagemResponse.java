package com.gajonuco.pecasbr.dto;

import java.util.List;

/** {@code acaoSugerida} repete a primeira ação para a versão anterior da loja. */
public record AgenteMensagemResponse(
        String resposta,
        AcaoSugerida acaoSugerida,
        List<AcaoSugerida> acoesSugeridas
) {

    public AgenteMensagemResponse(String resposta, AcaoSugerida acaoSugerida) {
        this(resposta, acaoSugerida, acaoSugerida == null ? List.of() : List.of(acaoSugerida));
    }
}
