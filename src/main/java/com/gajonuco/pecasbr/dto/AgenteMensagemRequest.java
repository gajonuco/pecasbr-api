package com.gajonuco.pecasbr.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

/** {@code resultadoAcao} continua aceito para a versão anterior da loja. */
@MensagemOuResultadoAcaoPresente
public record AgenteMensagemRequest(

        @NotBlank(message = "O sessionId não pode estar vazio")
        String sessionId,

        @Size(max = 2000, message = "A mensagem deve ter no máximo 2000 caracteres")
        String mensagem,

        ResultadoAcao resultadoAcao,

        @Size(max = 20, message = "Envie no máximo 20 resultados por requisição")
        List<ResultadoAcao> resultadosAcao

) {

    public AgenteMensagemRequest(String sessionId, String mensagem, ResultadoAcao resultadoAcao) {
        this(sessionId, mensagem, resultadoAcao, null);
    }

    /** Resultados enviados, seja no campo de lista ou no campo único. */
    public List<ResultadoAcao> resultados() {
        if (resultadosAcao != null && !resultadosAcao.isEmpty()) {
            return resultadosAcao;
        }
        return resultadoAcao == null ? List.of() : List.of(resultadoAcao);
    }
}
